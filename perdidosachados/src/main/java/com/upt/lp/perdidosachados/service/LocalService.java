package com.upt.lp.perdidosachados.service;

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
    private final LockyRepository lockyRepository;
    private final ReclamacaoRepository reclamacaoRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    @Value("${locky.prazo-levantamento-horas}")
    private long prazoLevantamentoHoras;

    public LocalService(
            LocalRepository localRepository,
            LockyRepository lockyRepository,
            ReclamacaoRepository reclamacaoRepository,
            UtilizadorRepository utilizadorRepository,
            ApplicationEventPublisher eventPublisher,
            TransactionTemplate transactionTemplate) {
        this.localRepository = localRepository;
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
    public void reservarCacifo(
            Long localId, Long cacifoId, Long reclamacaoId, Long utilizadorId) {

        Reclamacao reclamacao = reclamacaoRepository.findById(reclamacaoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reclamação não encontrada"));

        if (utilizadorId == null || reclamacao.getUtilizador() == null
                || !utilizadorId.equals(reclamacao.getUtilizador().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "A reclamação não pertence ao utilizador");
        }

        Locky cacifo = lockyRepository.procurarParaReserva(cacifoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cacifo não encontrado"));

        if (!cacifo.getPontoLocky().getLocal().getId().equals(localId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cacifo não encontrado neste local");
        }

        if (reclamacao.getObjeto() == null || !cacifo.reservar(reclamacao)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A reclamação não permite a reserva ou o cacifo já não está livre");
        }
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

        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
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
        List<Locky> expirados = lockyRepository
                .findByEstadoAndPrazoLevantamentoLessThanEqual(
                        EstadoLocky.OCUPADO, agora);

        int retornados = 0;
        for (Locky cacifo : expirados) {
            Objeto objeto = cacifo.libertarPorPrazoExpirado(agora);
            if (objeto != null) {
                objeto.setEstado("Retornado ao Armazém");
                retornados++;
            }
        }

        return retornados;
    }
}