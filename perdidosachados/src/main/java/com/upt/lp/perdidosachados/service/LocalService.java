package com.upt.lp.perdidosachados.service;

import com.upt.lp.perdidosachados.entity.PontoLocky;
import com.upt.lp.perdidosachados.entity.Armazem;
import com.upt.lp.perdidosachados.entity.Prateleira;
import com.upt.lp.perdidosachados.repository.PontoLockyRepository;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.AgendamentoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.hibernate.exception.ConstraintViolationException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;

import com.upt.lp.perdidosachados.service.NotificacaoLocky.CodigoGerado;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.entity.Locky;
import com.upt.lp.perdidosachados.entity.Locky.EstadoLocky;
import com.upt.lp.perdidosachados.entity.Reclamacao;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.repository.LocalRepository;
import com.upt.lp.perdidosachados.repository.LockyRepository;
import com.upt.lp.perdidosachados.repository.ReclamacaoRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;

/**
 * Gere locais e aplica as regras de reserva, depósito, abertura e retorno dos cacifos.
 */
@Service
public class LocalService {

    private final LocalRepository localRepository;
    private final PontoLockyRepository pontoLockyRepository;
    private final ObjetoRepository objetoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final LockyRepository lockyRepository;
    private final ReclamacaoRepository reclamacaoRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    @Value("${locky.prazo-levantamento-horas}")
    private long prazoLevantamentoHoras;

    /**
     * cria local service
     *
     * @param localRepository repositorio de local
     * @param pontoLockyRepository repositorio de ponto locky
     * @param objetoRepository repositorio de objeto
     * @param agendamentoRepository repositorio de agendamento
     * @param lockyRepository repositorio de locky
     * @param reclamacaoRepository repositorio de reclamacao
     * @param utilizadorRepository repositorio de utilizador
     * @param eventPublisher event publisher
     * @param transactionTemplate transaction template
     */
    public LocalService(
            LocalRepository localRepository,
            PontoLockyRepository pontoLockyRepository,
            ObjetoRepository objetoRepository,
            AgendamentoRepository agendamentoRepository,
            LockyRepository lockyRepository,
            ReclamacaoRepository reclamacaoRepository,
            UtilizadorRepository utilizadorRepository,
            ApplicationEventPublisher eventPublisher,
            TransactionTemplate transactionTemplate) {
        this.localRepository = localRepository;
        this.pontoLockyRepository = pontoLockyRepository;
        this.objetoRepository = objetoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.lockyRepository = lockyRepository;
        this.reclamacaoRepository = reclamacaoRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.eventPublisher = eventPublisher;
        this.transactionTemplate = transactionTemplate;
    }

    /**
     * Devolve os locais registados.
     *
     * @return lista de locais guardados
     */
    public List<Local> listarLocais() {
        return localRepository.findAll();
    }

    /**
     * Guarda um novo local.
     *
     * @param nomeEdificio nome do edifício
     * @param descricaoLocal descrição do local
     * @param horaInicio hora de abertura
     * @param horaFim hora de fecho
     * @return local guardado com o identificador atribuído
     */
    public Local criarLocal(
            String nomeEdificio,
            String descricaoLocal,
            String horaInicio,
            String horaFim) {

        Local local = new Local(nomeEdificio, descricaoLocal, horaInicio, horaFim);
        return localRepository.save(local);
    }

    /**
     * Consulta os cacifos livres de um local.
     *
     * @param localId identificador do local
     * @return cacifos livres no local indicado
     */
    public List<Locky> listarCacifosDisponiveis(Long localId) {
        return lockyRepository.findByPontoLocky_Local_IdAndEstado(
                localId, EstadoLocky.LIVRE);
    }

    /**
     * Valida a reclamação e reserva o cacifo escolhido na mesma transação.
     *
     * @param localId identificador do local escolhido
     * @param cacifoId identificador do cacifo a reservar
     * @param reclamacaoId identificador da reclamação aprovada
     * @param utilizadorId identificador do utente da reclamação
     */
    @Transactional
    public void reservarCacifo(Long localId, Long cacifoId, Long reclamacaoId, Long utilizadorId) {
        Reclamacao reclamacao = carregarReclamacao(reclamacaoId, utilizadorId, true);
        Objeto objeto = validarEscolha(reclamacao, localId);
        Locky cacifo = lockyRepository.procurarParaReserva(cacifoId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Cacifo não encontrado"));
        if (!cacifo.getPontoLocky().getLocal().getId().equals(localId)) {
            throw erro(HttpStatus.NOT_FOUND, "Cacifo não encontrado neste local");
        }
        reservar(reclamacao, objeto, cacifo);
    }

    /**
     * Confirma o depósito, regista o prazo e gera o código de levantamento. Repete até três vezes se houver colisão na restrição do código. A notificação é enviada após a confirmação da transação.
     *
     * @param cacifoId identificador do cacifo reservado
     * @param funcionarioId identificador do funcionário que confirma o depósito
     */
    public void confirmarDeposito(Long cacifoId, Long funcionarioId) {
        for (int tentativa = 1; tentativa <= 3; tentativa++) {
            try {
                transactionTemplate.executeWithoutResult(
                        status -> confirmarDepositoUmaVez(cacifoId, funcionarioId));
                return;
            } catch (DataIntegrityViolationException erro) {
                if (!eColisaoDeCodigo(erro)) {
                    throw erro;
                }
                if (tentativa == 3) {
                    throw new ResponseStatusException(
                            HttpStatus.SERVICE_UNAVAILABLE,
                            "Não foi possível gerar um código de levantamento único", erro);
                }
            }
        }
    }

    private boolean eColisaoDeCodigo(Throwable erro) {
        for (Throwable causa = erro; causa != null; causa = causa.getCause()) {
            if (causa instanceof ConstraintViolationException violacao) {
                String nome = violacao.getConstraintName();
                if (nome != null && (nome.equals("uk_locky_codigo_acesso")
                        || nome.endsWith(".uk_locky_codigo_acesso"))) {
                    return true;
                }
            }
        }
        return false;
    }


    private void confirmarDepositoUmaVez(Long cacifoId, Long funcionarioId) {
        Utilizador funcionario = utilizadorRepository.findById(funcionarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Funcionário não encontrado"));

        if (!temPerfil(funcionario, "Funcionario", "Funcionário")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "O utilizador não é um funcionário");
        }

        Local localTrabalho = funcionario.getLocalTrabalho();
        if (localTrabalho == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Funcionário sem local de trabalho");
        }

        Locky cacifo = lockyRepository.procurarParaReserva(cacifoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cacifo não encontrado"));

        if (!localTrabalho.getId().equals(cacifo.getPontoLocky().getLocal().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "O cacifo pertence a outro local");
        }

        Reclamacao reserva = cacifo.getReclamacaoReservada();
        if (reserva == null || reserva.getObjeto() == null
                || !cacifo.depositar(reserva.getObjeto())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "O cacifo não tem uma reserva válida para depósito");
        }

        // O objeto deixa de ocupar a prateleira quando entra no cacifo.
        Objeto objeto = reserva.getObjeto();
        objeto.setPrateleira(null);
        objeto.setLocalRecolha(localTrabalho);
        objeto.setUtilizador(reserva.getUtilizador());
        objeto.setEstado("Em Cacifo");
        cacifo.definirPrazoLevantamento(
                LocalDateTime.now().plusHours(prazoLevantamentoHoras));
        Utilizador destinatario = reserva.getUtilizador();
        if (destinatario == null || destinatario.getEmail() == null
                || destinatario.getEmail().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "O utente não tem e-mail para receber o código");
        }

        String codigo = cacifo.emitirCodigoAcesso();
        lockyRepository.flush();
        eventPublisher.publishEvent(new CodigoGerado(destinatario.getEmail(), codigo));
    }
    
    /**
     * Valida o código e o prazo. Uma tentativa com código incorreto pode atualizar o contador de falhas.
     *
     * @param cacifoId identificador do cacifo
     * @param codigo código fornecido pelo utente
     * @return verdadeiro se a abertura foi autorizada
     */
    @Transactional
    public boolean abrirCacifo(Long cacifoId, String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Indica o código de levantamento");
        }

        Locky cacifo = lockyRepository.procurarParaReserva(cacifoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cacifo não encontrado"));

        return cacifo.abrirComCodigo(codigo);
    }
    
    /**
     * Regista o retorno dos objetos com prazo expirado e liberta os cacifos na mesma transação.
     *
     * @return número de objetos cujo retorno foi registado
     */
    @Transactional
    public int processarRetornosExpirados() {
        LocalDateTime agora = LocalDateTime.now();
        List<Locky> expirados = lockyRepository.findByEstadoAndPrazoLevantamentoLessThanEqual(
                EstadoLocky.OCUPADO, agora);
        int retornados = 0;
        for (Locky cacifo : expirados) {
            if (cacifo.getObjeto() == null || cacifo.isPortaAberta()) continue;
            Local local = cacifo.getPontoLocky().getLocal();
            Prateleira prateleira = procurarPrateleiraDisponivel(local, cacifo.getObjeto());
            if (prateleira == null) continue;
            Objeto objeto = cacifo.libertarPorPrazoExpirado(agora);
            if (objeto != null) {
                objeto.setPrateleira(prateleira);
                objeto.setLocalRecolha(local);
                objeto.setEstado("Em Armazém");
                objetoRepository.save(objeto);
                retornados++;
            }
        }
        return retornados;
    }

    /** ADMIN: cria um ponto e os seus cacifos, como na C1.
     * @param administradorId identificador de administrador
     * @param descricao descricao
     * @param localId identificador de local
     * @param nome nome
     * @param quantidade numero de cacifos a criar
     * @return resultado da operacao em ponto resumo
     */
    @Transactional
    public PontoResumo adicionarPontoLocky(String nome, String descricao, Long localId,
            int quantidade, Long administradorId) {
        validarAdministrador(administradorId);
        if (quantidade < 1 || quantidade > 100) {
            throw erro(HttpStatus.BAD_REQUEST, "Indique entre 1 e 100 cacifos");
        }
        if (nome == null || nome.isBlank() || nome.length() > 100 ||
                (descricao != null && descricao.length() > 255)) {
            throw erro(HttpStatus.BAD_REQUEST, "Nome ou descrição inválidos");
        }
        Local local = carregarLocal(localId);
        PontoLocky ponto = new PontoLocky(nome, descricao, local);
        for (int i = 1; i <= quantidade; i++) {
            ponto.addCacifo(new Locky(String.format("L%02d", i), ponto));
        }
        return paraPonto(pontoLockyRepository.saveAndFlush(ponto));
    }

    /** ADMIN: acrescenta um cacifo a um ponto existente.
     * @param administradorId identificador de administrador
     * @param codigo codigo de acesso ao cacifo
     * @param pontoId identificador de ponto
     * @return resultado da operacao em cacifo detalhe
     */
    @Transactional
    public CacifoDetalhe adicionarCacifoAoPonto(Long pontoId, String codigo, Long administradorId) {
        validarAdministrador(administradorId);
        if (codigo == null || codigo.isBlank() || codigo.trim().length() > 20) {
            throw erro(HttpStatus.BAD_REQUEST, "Código de cacifo inválido");
        }
        PontoLocky ponto = pontoLockyRepository.procurarParaAlteracao(pontoId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Ponto Locky inexistente"));
        Locky cacifo = new Locky(codigo, ponto);
        try {
            ponto.addCacifo(cacifo);
        } catch (IllegalArgumentException e) {
            throw erro(HttpStatus.CONFLICT, e.getMessage());
        }
        return paraCacifo(lockyRepository.saveAndFlush(cacifo));
    }

    /** Lista pontos com disponibilidade, sem códigos secretos.
     * @return lista dos registos que correspondem a operacao
     */
    @Transactional(readOnly = true)
    public List<PontoResumo> listarPontosLocky() {
        return pontoLockyRepository.findAllByOrderByLocal_NomeEdificioAscNomeAsc()
                .stream().map(this::paraPonto).toList();
    }

    /** ADMIN: lista os cacifos do ponto.
     * @param administradorId identificador de administrador
     * @param pontoId identificador de ponto
     * @return lista dos registos que correspondem a operacao
     */
    @Transactional(readOnly = true)
    public List<CacifoDetalhe> listarCacifosPonto(Long pontoId, Long administradorId) {
        validarAdministrador(administradorId);
        if (!pontoLockyRepository.existsById(pontoId)) {
            throw erro(HttpStatus.NOT_FOUND, "Ponto Locky inexistente");
        }
        return lockyRepository.findByPontoLocky_IdOrderByCodigoCacifoAsc(pontoId)
                .stream().map(this::paraCacifo).toList();
    }

    /** FUNCIONARIO: consulta as reservas do seu edifício.
     * @param funcionarioId identificador de funcionario
     * @return lista dos registos que correspondem a operacao
     */
    @Transactional(readOnly = true)
    public List<CacifoDetalhe> listarLockysPorPreparar(Long funcionarioId) {
        Utilizador funcionario = carregarFuncionario(funcionarioId);
        return lockyRepository.findByPontoLocky_Local_IdAndEstado(
                funcionario.getLocalTrabalho().getId(), EstadoLocky.RESERVADO)
                .stream().map(this::paraCacifo).toList();
    }

    /** CLIENTE: escolhe a modalidade presencial depois da aprovação.
     * @param localId identificador de local
     * @param reclamacaoId identificador de reclamacao
     * @param utilizadorId identificador de utilizador
     * @return resultado da operacao em levantamento resumo
     */
    @Transactional
    public LevantamentoResumo escolherLevantamentoPresencial(Long reclamacaoId,
            Long utilizadorId, Long localId) {
        Reclamacao reclamacao = carregarReclamacao(reclamacaoId, utilizadorId, true);
        Local local = carregarLocal(localId);
        Objeto objeto = validarEscolha(reclamacao, localId);
        reclamacao.escolherPresencial(local);
        // O pedido aprovado permite levantar o objeto; não aprova nem rejeita reclamações.
        objeto.setUtilizador(reclamacao.getUtilizador());
        objeto.setEstado("Autorizado para Levantamento");
        return paraLevantamento(reclamacao, null);
    }

    /** CLIENTE: escolhe o ponto e recebe o primeiro cacifo livre.
     * @param pontoId identificador de ponto
     * @param reclamacaoId identificador de reclamacao
     * @param utilizadorId identificador de utilizador
     * @return resultado da operacao em levantamento resumo
     */
    @Transactional
    public LevantamentoResumo escolherLevantamentoLocky(Long reclamacaoId,
            Long utilizadorId, Long pontoId) {
        Reclamacao reclamacao = carregarReclamacao(reclamacaoId, utilizadorId, true);
        PontoLocky ponto = pontoLockyRepository.procurarParaAlteracao(pontoId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Ponto Locky inexistente"));
        Objeto objeto = validarEscolha(reclamacao, ponto.getLocal().getId());
        List<Locky> livres = lockyRepository.findByPontoLocky_IdAndEstadoOrderByCodigoCacifoAsc(
                pontoId, EstadoLocky.LIVRE);
        if (livres.isEmpty()) throw erro(HttpStatus.CONFLICT, "Não existem cacifos livres");
        Locky cacifo = livres.get(0);
        reservar(reclamacao, objeto, cacifo);
        return paraLevantamento(reclamacao, cacifo);
    }

    /** CLIENTE: consulta a modalidade e o estado, sem devolver o código de acesso.
     * @param reclamacaoId identificador de reclamacao
     * @param utilizadorId identificador de utilizador
     * @return resultado da operacao em levantamento resumo
     */
    @Transactional(readOnly = true)
    public LevantamentoResumo consultarMeuLevantamento(Long reclamacaoId, Long utilizadorId) {
        Reclamacao reclamacao = carregarReclamacao(reclamacaoId, utilizadorId, false);
        Locky cacifo = lockyRepository.findByReclamacaoReservadaId(reclamacaoId).orElse(null);
        return paraLevantamento(reclamacao, cacifo);
    }

    /** Consulta locais, funcionários, armazéns, prateleiras e ocupação.
     * @return lista dos registos que correspondem a operacao
     */
    @Transactional(readOnly = true)
    public List<LocalDetalhe> listarLocaisComDetalhes() {
        return localRepository.findAll().stream().map(local -> {
            List<ArmazemDetalhe> armazens = local.getArmazens().stream().map(a ->
                    new ArmazemDetalhe(a.getId(), a.getNomeArmazem(), a.getPrateleiras().stream()
                            .map(p -> new PrateleiraDetalhe(p.getId(), p.getCodigoPrateleira(),
                                    p.getLotacaoPrateleira(), objetoRepository.contarObjetosPrateleira(p.getId())))
                            .toList())).toList();
            List<FuncionarioResumo> funcionarios = utilizadorRepository.findByLocalTrabalhoId(local.getId())
                    .stream().filter(u -> temPerfil(u, "Funcionario", "Funcionário"))
                    .map(u -> new FuncionarioResumo(u.getId(), u.getNomeUtilizador(), u.getContacto())).toList();
            return new LocalDetalhe(local.getId(), local.getNomeEdificio(), local.getDescricaoLocal(),
                    local.getHoraInicio(), local.getHoraFim(), funcionarios, armazens);
        }).toList();
    }

    /** ADMIN: repõe as tentativas se o prazo ainda for válido.
     * @param administradorId identificador de administrador
     * @param cacifoId identificador de cacifo
     */
    @Transactional
    public void desbloquearCacifo(Long cacifoId, Long administradorId) {
        validarAdministrador(administradorId);
        Locky cacifo = lockyRepository.procurarParaReserva(cacifoId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Cacifo não encontrado"));
        if (cacifo.getPrazoLevantamento() == null ||
                !LocalDateTime.now().isBefore(cacifo.getPrazoLevantamento())) {
            throw erro(HttpStatus.CONFLICT, "O prazo de levantamento terminou");
        }
        if (!cacifo.desbloquearTentativas()) {
            throw erro(HttpStatus.CONFLICT, "O cacifo não pode ser desbloqueado");
        }
    }

    /** Confirma a recolha autorizada e liberta o cacifo.
     * @param cacifoId identificador de cacifo
     * @param utilizadorId identificador de utilizador
     */
    @Transactional
    public void confirmarRecolha(Long cacifoId, Long utilizadorId) {
        Locky cacifo = lockyRepository.procurarParaReserva(cacifoId)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Cacifo não encontrado"));
        Reclamacao reclamacao = cacifo.getReclamacaoReservada();
        if (reclamacao == null) throw erro(HttpStatus.CONFLICT, "Cacifo sem reserva");
        validarTitular(reclamacao, utilizadorId);
        if (!cacifo.isPortaAberta() || cacifo.getEstado() != EstadoLocky.OCUPADO || cacifo.getObjeto() == null) {
            throw erro(HttpStatus.CONFLICT, "A recolha ainda não foi autorizada");
        }
        Objeto objeto = cacifo.libertarAposConfirmacao();
        objeto.setEstado("Concluído");
        objeto.setPrateleira(null);
        objeto.setLocalRecolha(cacifo.getPontoLocky().getLocal());
        objeto.setUtilizador(reclamacao.getUtilizador());
        objetoRepository.save(objeto);
    }

    // Auxiliares usados pelos métodos da C1 adaptados ao serviço REST.
    private ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }

    private boolean temPerfil(Utilizador utilizador, String... perfis) {
        if (utilizador == null) return false;
        for (String perfil : perfis) {
            if (perfil.equalsIgnoreCase(utilizador.getTipoUtilizador())) return true;
        }
        return false;
    }

    private void validarAdministrador(Long id) {
        Utilizador admin = utilizadorRepository.findById(id)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Administrador não encontrado"));
        if (!temPerfil(admin, "Admin", "Administrador")) {
            throw erro(HttpStatus.FORBIDDEN, "Apenas o administrador pode executar esta operação");
        }
    }

    private Utilizador carregarFuncionario(Long id) {
        Utilizador funcionario = utilizadorRepository.findById(id)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Funcionário não encontrado"));
        if (!temPerfil(funcionario, "Funcionario", "Funcionário")) {
            throw erro(HttpStatus.FORBIDDEN, "O utilizador não é funcionário");
        }
        if (funcionario.getLocalTrabalho() == null) {
            throw erro(HttpStatus.CONFLICT, "Funcionário sem local de trabalho");
        }
        return funcionario;
    }

    private Local carregarLocal(Long id) {
        if (id == null) throw erro(HttpStatus.BAD_REQUEST, "Local obrigatório");
        return localRepository.findById(id)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Local não encontrado"));
    }

    private Reclamacao carregarReclamacao(Long id, Long utilizadorId, boolean bloquear) {
        Reclamacao reclamacao = (bloquear ? reclamacaoRepository.procurarParaLevantamento(id)
                : reclamacaoRepository.findById(id))
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Reclamação não encontrada"));
        validarTitular(reclamacao, utilizadorId);
        return reclamacao;
    }

    private void validarTitular(Reclamacao reclamacao, Long utilizadorId) {
        if (utilizadorId == null || reclamacao.getUtilizador() == null ||
                !utilizadorId.equals(reclamacao.getUtilizador().getId())) {
            throw erro(HttpStatus.FORBIDDEN, "A reclamação não pertence ao utilizador");
        }
    }

    private Objeto validarEscolha(Reclamacao reclamacao, Long localId) {
        if (!"Aprovada".equalsIgnoreCase(reclamacao.getEstado())) {
            throw erro(HttpStatus.CONFLICT, "A reclamação ainda não foi aprovada");
        }
        if (reclamacao.getTipoLevantamento() != null) {
            throw erro(HttpStatus.CONFLICT, "Já foi escolhida uma modalidade");
        }
        if (reclamacao.getObjeto() == null) throw erro(HttpStatus.CONFLICT, "Reclamação sem objeto");
        Objeto objeto = objetoRepository.procurarParaLevantamento(reclamacao.getObjeto().getId())
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Objeto não encontrado"));
        if (objeto.getLocalRecolha() == null || !objeto.getLocalRecolha().getId().equals(localId)) {
            throw erro(HttpStatus.CONFLICT, "O objeto está guardado noutro edifício");
        }
        if (agendamentoRepository.existsByObjetoId(objeto.getId()) ||
                lockyRepository.existsByReclamacaoReservada_Objeto_Id(objeto.getId())) {
            throw erro(HttpStatus.CONFLICT, "O objeto já tem um levantamento ativo");
        }
        String estado = objeto.getEstado();
        if (estado == null || List.of("Concluído", "Entregue", "Arquivado", "Arquivado (Correspondido)",
                "Doado/Eliminado", "Expirado (No Armazém)", "Em Cacifo").stream().anyMatch(estado::equalsIgnoreCase)) {
            throw erro(HttpStatus.CONFLICT, "O estado do objeto não permite o levantamento");
        }
        return objeto;
    }

    private void reservar(Reclamacao reclamacao, Objeto objeto, Locky cacifo) {
        if (!cacifo.reservar(reclamacao)) {
            throw erro(HttpStatus.CONFLICT, "O cacifo não está livre");
        }
        reclamacao.escolherLocky(cacifo.getPontoLocky());
        objeto.setUtilizador(reclamacao.getUtilizador());
        objeto.setEstado("Autorizado para Levantamento");
    }

    private Prateleira procurarPrateleiraDisponivel(Local local, Objeto objeto) {
        // Mantém a prateleira original de registos anteriores, quando ainda é válida.
        Prateleira original = objeto.getPrateleira();
        if (original != null && original.getArmazem() != null &&
                original.getArmazem().getLocal() != null &&
                local.getId().equals(original.getArmazem().getLocal().getId()) &&
                objetoRepository.contarObjetosPrateleira(original.getId()) <= original.getLotacaoPrateleira()) {
            return original;
        }
        Prateleira melhor = null;
        long menor = Long.MAX_VALUE;
        for (Armazem armazem : local.getArmazens()) {
            for (Prateleira prateleira : armazem.getPrateleiras()) {
                long ocupacao = objetoRepository.contarObjetosPrateleira(prateleira.getId());
                if (ocupacao < prateleira.getLotacaoPrateleira() && ocupacao < menor) {
                    melhor = prateleira;
                    menor = ocupacao;
                }
            }
        }
        return melhor;
    }

    private PontoResumo paraPonto(PontoLocky ponto) {
        long livres = ponto.getCacifos().stream().filter(Locky::estaLivre).count();
        return new PontoResumo(ponto.getId(), ponto.getNome(), ponto.getDescricao(),
                ponto.getLocal().getId(), ponto.getLocal().getNomeEdificio(), ponto.getCacifos().size(), livres);
    }

    private CacifoDetalhe paraCacifo(Locky cacifo) {
        Reclamacao r = cacifo.getReclamacaoReservada();
        Objeto o = r == null ? cacifo.getObjeto() : r.getObjeto();
        return new CacifoDetalhe(cacifo.getId(), cacifo.getCodigoCacifo(), cacifo.getEstado(),
                cacifo.getPontoLocky().getId(), cacifo.getPontoLocky().getNome(),
                r == null ? null : r.getId(), o == null ? null : o.getId(),
                cacifo.getPrazoLevantamento(), cacifo.isPortaAberta());
    }

    private LevantamentoResumo paraLevantamento(Reclamacao r, Locky cacifo) {
        Local local = r.getLocalLevantamento();
        PontoLocky ponto = r.getPontoLockyEscolhido();
        // Compatibilidade com reservas feitas antes de os campos de modalidade existirem.
        String modalidade = r.getTipoLevantamento();
        if (cacifo != null && modalidade == null) {
            modalidade = "LOCKY";
            ponto = cacifo.getPontoLocky();
            local = ponto.getLocal();
        }
        Objeto o = r.getObjeto();
        return new LevantamentoResumo(r.getId(), modalidade,
                local == null ? null : local.getId(), local == null ? null : local.getNomeEdificio(),
                ponto == null ? null : ponto.getId(), ponto == null ? null : ponto.getNome(),
                o == null ? null : o.getEstado(), cacifo == null ? null : paraCacifo(cacifo));
    }

    /**
     * representa ponto resumo
     *
     * @param id identificador do registo
     * @param nome nome
     * @param descricao descricao
     * @param localId identificador de local
     * @param nomeLocal nome local
     * @param totalCacifos total cacifos
     * @param cacifosLivres cacifos livres
     */
    public record PontoResumo(Long id, String nome, String descricao, Long localId,
            String nomeLocal, int totalCacifos, long cacifosLivres) { }
    /**
     * representa cacifo detalhe
     *
     * @param id identificador do registo
     * @param codigoCacifo codigo cacifo
     * @param estado estado
     * @param pontoId identificador de ponto
     * @param nomePonto nome ponto
     * @param reclamacaoId identificador de reclamacao
     * @param objetoId identificador de objeto
     * @param prazoLevantamento prazo levantamento
     * @param portaAberta porta aberta
     */
    public record CacifoDetalhe(Long id, String codigoCacifo, EstadoLocky estado, Long pontoId,
            String nomePonto, Long reclamacaoId, Long objetoId, LocalDateTime prazoLevantamento,
            boolean portaAberta) { }
    /**
     * representa levantamento resumo
     *
     * @param reclamacaoId identificador de reclamacao
     * @param tipoLevantamento tipo levantamento
     * @param localId identificador de local
     * @param nomeLocal nome local
     * @param pontoLockyId identificador de ponto locky
     * @param nomePonto nome ponto
     * @param estadoObjeto estado objeto
     * @param cacifo cacifo
     */
    public record LevantamentoResumo(Long reclamacaoId, String tipoLevantamento, Long localId,
            String nomeLocal, Long pontoLockyId, String nomePonto, String estadoObjeto,
            CacifoDetalhe cacifo) { }
    /**
     * representa prateleira detalhe
     *
     * @param id identificador do registo
     * @param codigoPrateleira codigo prateleira
     * @param lotacao capacidade da prateleira
     * @param ocupacao numero de objetos na prateleira
     */
    public record PrateleiraDetalhe(Long id, String codigoPrateleira, int lotacao, long ocupacao) { }
    /**
     * representa armazem detalhe
     *
     * @param id identificador do registo
     * @param nomeArmazem nome armazem
     * @param prateleiras prateleiras
     */
    public record ArmazemDetalhe(Long id, String nomeArmazem, List<PrateleiraDetalhe> prateleiras) { }
    /**
     * representa funcionario resumo
     *
     * @param id identificador do registo
     * @param nome nome
     * @param contacto contacto
     */
    public record FuncionarioResumo(Long id, String nome, int contacto) { }
    /**
     * representa local detalhe
     *
     * @param id identificador do registo
     * @param nomeEdificio nome edificio
     * @param descricaoLocal descricao local
     * @param horaInicio hora inicio
     * @param horaFim hora fim
     * @param funcionarios funcionarios
     * @param armazens armazens
     */
    public record LocalDetalhe(Long id, String nomeEdificio, String descricaoLocal, String horaInicio,
            String horaFim, List<FuncionarioResumo> funcionarios, List<ArmazemDetalhe> armazens) { }
}