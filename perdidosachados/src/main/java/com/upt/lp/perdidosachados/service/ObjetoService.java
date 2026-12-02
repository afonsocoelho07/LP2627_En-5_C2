package com.upt.lp.perdidosachados.service;

import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;
import com.upt.lp.perdidosachados.dto.ObjetoDTO;
import com.upt.lp.perdidosachados.mapper.ObjetoMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.entity.Armazem;
import com.upt.lp.perdidosachados.entity.Prateleira;
import java.util.List;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import com.upt.lp.perdidosachados.repository.LocalRepository;

/**
 * gere as funcionalidades e regras de negocio dos objetos
 */
@Service
public class ObjetoService {

    /** repositorio dos objetos */
    private final ObjetoRepository objetoRepository;

    /** repositorio dos utilizadores */
    private final UtilizadorRepository utilizadorRepository;

    /** repositorio dos locais */
    private final LocalRepository localRepository;

    /**
     * construtor do servico dos objetos
     *
     * @param objetoRepository repositorio dos objetos
     * @param utilizadorRepository repositorio dos utilizadores
     * @param localRepository repositorio dos locais
     */
    public ObjetoService(ObjetoRepository objetoRepository,
            UtilizadorRepository utilizadorRepository,
            LocalRepository localRepository) {

        this.objetoRepository = objetoRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.localRepository = localRepository;
    }

    /**
     * devolve todos os objetos registados
     *
     * @return lista de objetos
     */
    public List<Objeto> getAllObjetos() {
        return objetoRepository.findAll();
    }

    /**
     * procura um objeto pelo identificador
     *
     * @param id identificador do objeto
     * @return objeto encontrado
     * @throws ResponseStatusException se o objeto nao existir
     */
    public Objeto getObjeto(Long id) {
        return objetoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Objeto não encontrado"
            ));
    }

    /**
     * regista um novo objeto perdido
     *
     * @param dto dados do objeto
     * @return objeto registado
     */
    public Objeto createObjeto(ObjetoDTO dto) {

        // valida os dados do objeto
        validarObjeto(dto);

        // verifica se foi indicado um utilizador
        if (dto.utilizadorId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O utilizador é obrigatório"
            );
        }

        // procura o utilizador na base de dados
        Utilizador utilizador = utilizadorRepository
            .findById(dto.utilizadorId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilizador não encontrado"
            ));

        // converte o dto numa entidade
        Objeto objeto = ObjetoMapper.toEntity(dto);

        // associa o utilizador e define o estado inicial
        objeto.setUtilizador(utilizador);
        objeto.setEstado("Perdido");

        // verifica se foi indicado um local
        if (dto.localRecolhaId() != null) {

            Local local = localRepository
                .findById(dto.localRecolhaId())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Local não encontrado"
                ));

            // associa o local ao objeto
            objeto.setLocalRecolha(local);
        }

        // guarda o objeto na base de dados
        return objetoRepository.save(objeto);
    }

    /**
     * atualiza os dados de um objeto existente
     *
     * @param id identificador do objeto
     * @param dto novos dados do objeto
     * @return objeto atualizado
     */
    public Objeto updateObjeto(Long id, ObjetoDTO dto) {

        // valida os novos dados
        validarObjeto(dto);

        // procura o objeto
        Objeto objeto = getObjeto(id);

        // atualiza os dados principais
        objeto.setData(dto.dataHoraPerda());
        objeto.setMarca(dto.marca());
        objeto.setTipo(dto.tipo());
        objeto.setCor(dto.cor());

        // guarda as alteracoes
        return objetoRepository.save(objeto);
    }

    /**
     * procura objetos pela marca
     *
     * @param marca marca a procurar
     * @return lista de objetos encontrados
     */
    public List<Objeto> getObjetosByMarca(String marca) {
        return objetoRepository.findByMarcaIgnoreCase(marca);
    }

    /**
     * procura objetos pelo tipo
     *
     * @param tipo tipo a procurar
     * @return lista de objetos encontrados
     */
    public List<Objeto> getObjetosByTipo(String tipo) {
        return objetoRepository.findByTipoIgnoreCase(tipo);
    }

    /**
     * procura objetos pela cor
     *
     * @param cor cor a procurar
     * @return lista de objetos encontrados
     */
    public List<Objeto> getObjetosByCor(String cor) {
        return objetoRepository.findByCorIgnoreCase(cor);
    }

    /**
     * procura objetos pelo estado
     *
     * @param estado estado a procurar
     * @return lista de objetos encontrados
     */
    public List<Objeto> getObjetosByEstado(String estado) {
        return objetoRepository.findByEstadoIgnoreCase(estado);
    }

    /**
     * associa um objeto perdido a um objeto encontrado
     *
     * @param id1 identificador do objeto perdido
     * @param id2 identificador do objeto encontrado
     * @param funcionarioId identificador do funcionario
     * @return objeto perdido atualizado
     */
    @Transactional
    public Objeto associarObjetos(Long id1, Long id2, Long funcionarioId) {

        // impede a associacao de um objeto a si proprio
        if (id1.equals(id2)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Não é possível associar um objeto a si próprio"
            );
        }

        // procura os dois objetos
        Objeto perdido = getObjeto(id1);
        Objeto achado = getObjeto(id2);

        // procura o funcionario
        Utilizador funcionario = utilizadorRepository
            .findById(funcionarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        // verifica se o utilizador e funcionario
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        // verifica se o funcionario tem local de trabalho
        if (funcionario.getLocalTrabalho() == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Funcionário sem local de trabalho"
            );
        }

        // verifica se algum objeto ja esta associado
        if (perdido.getObjetoAssociado() != null ||
            achado.getObjetoAssociado() != null) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Um dos objetos já está associado"
            );
        }

        // verifica se os estados permitem a associacao
        if (!"Perdido".equals(perdido.getEstado()) ||
            !"Em Armazém".equals(achado.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Os estados dos objetos não permitem a associação"
            );
        }

        // verifica se o objeto pertence ao local do funcionario
        if (achado.getLocalRecolha() == null ||
            !funcionario.getLocalTrabalho().getId()
                .equals(achado.getLocalRecolha().getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O objeto pertence a outro local"
            );
        }

        // associa os objetos nos dois sentidos
        perdido.setObjetoAssociado(achado);
        achado.setObjetoAssociado(perdido);

        // transfere o local e a prateleira
        perdido.setLocalRecolha(achado.getLocalRecolha());
        perdido.setPrateleira(achado.getPrateleira());

        // remove o local e a prateleira do objeto encontrado
        achado.setLocalRecolha(null);
        achado.setPrateleira(null);

        // atualiza os estados dos objetos
        perdido.setEstado("Autorizado para Levantamento");
        achado.setEstado("Arquivado (Correspondido)");

        return perdido;
    }

    /**
     * remove a associacao entre dois objetos
     *
     * @param id identificador do objeto perdido
     * @param funcionarioId identificador do funcionario
     * @return objeto perdido atualizado
     */
    @Transactional
    public Objeto desassociarObjetos(Long id, Long funcionarioId) {

        // procura o objeto perdido e o objeto associado
        Objeto perdido = getObjeto(id);
        Objeto achado = perdido.getObjetoAssociado();

        // procura o funcionario
        Utilizador funcionario = utilizadorRepository
            .findById(funcionarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        // verifica se o utilizador e funcionario
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        // verifica se o funcionario tem local de trabalho
        if (funcionario.getLocalTrabalho() == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Funcionário sem local de trabalho"
            );
        }

        // verifica se existe uma associacao
        if (achado == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O objeto não possui nenhuma associação"
            );
        }

        // verifica se a associacao existe nos dois sentidos
        if (achado.getObjetoAssociado() == null ||
            !achado.getObjetoAssociado().getId().equals(id)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A associação não é recíproca"
            );
        }

        // verifica se os estados permitem a desassociacao
        if (!"Autorizado para Levantamento".equals(perdido.getEstado()) ||
            !"Arquivado (Correspondido)".equals(achado.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Os estados dos objetos não permitem a desassociação"
            );
        }

        // verifica se o objeto pertence ao local do funcionario
        if (perdido.getLocalRecolha() == null ||
            !funcionario.getLocalTrabalho().getId()
                .equals(perdido.getLocalRecolha().getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O objeto pertence a outro local"
            );
        }

        // devolve a prateleira e o local ao objeto encontrado
        achado.setPrateleira(perdido.getPrateleira());
        achado.setLocalRecolha(perdido.getLocalRecolha());

        // remove a prateleira e o local do objeto perdido
        perdido.setPrateleira(null);
        perdido.setLocalRecolha(null);

        // remove a associacao nos dois sentidos
        perdido.setObjetoAssociado(null);
        achado.setObjetoAssociado(null);

        // recupera os estados anteriores
        perdido.setEstado("Perdido");
        achado.setEstado("Em Armazém");

        return perdido;
    }

    /**
     * arquiva um objeto cujo processo foi concluido
     *
     * @param id identificador do objeto
     * @param funcionarioId identificador do funcionario
     * @return objeto arquivado
     */
    public Objeto arquivarObjeto(Long id, Long funcionarioId) {

        // procura o objeto
        Objeto objeto = getObjeto(id);

        // procura o funcionario
        Utilizador funcionario = utilizadorRepository
            .findById(funcionarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        // verifica se o utilizador e funcionario
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        // verifica se existe um local de trabalho
        if (funcionario.getLocalTrabalho() == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Funcionário sem local de trabalho"
            );
        }

        // verifica se o processo esta concluido
        if (!"Concluído".equalsIgnoreCase(objeto.getEstado()) &&
            !"Entregue".equalsIgnoreCase(objeto.getEstado())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Só é possível arquivar processos concluídos"
            );
        }

        // verifica se o objeto pertence ao local do funcionario
        if (objeto.getLocalRecolha() == null ||
            !funcionario.getLocalTrabalho().getId()
                .equals(objeto.getLocalRecolha().getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O objeto pertence a outro local"
            );
        }

        // altera o estado para arquivado
        objeto.setEstado("Arquivado");

        // guarda o objeto sem eliminar o seu historico
        return objetoRepository.save(objeto);
    }

    /**
     * regista um objeto encontrado e atribui uma prateleira
     *
     * @param dto dados do objeto encontrado
     * @return objeto registado
     */
    @Transactional
    public Objeto registarObjetoEncontrado(ObjetoDTO dto) {

        // valida os dados do objeto
        validarObjeto(dto);

        // verifica se foi indicado um funcionario
        if (dto.utilizadorId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "É necessário indicar um funcionário"
            );
        }

        // procura o funcionario
        Utilizador funcionario = utilizadorRepository
            .findById(dto.utilizadorId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        // verifica se o utilizador e funcionario
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        // obtem o local de trabalho do funcionario
        Local local = funcionario.getLocalTrabalho();

        // verifica se o local existe
        if (local == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O funcionário não tem local de trabalho atribuído"
            );
        }

        // variaveis para guardar a prateleira com menor ocupacao
        Prateleira melhorPrateleira = null;
        long menorOcupacao = Long.MAX_VALUE;

        // percorre os armazens do local
        for (Armazem a : local.getArmazens()) {

            // percorre as prateleiras de cada armazem
            for (Prateleira p : a.getPrateleiras()) {

                // conta os objetos que ocupam a prateleira
                long atual = objetoRepository
                    .contarObjetosPrateleira(p.getId());

                // verifica se existe espaco e se a ocupacao e menor
                if (atual < p.getLotacaoPrateleira() &&
                    atual < menorOcupacao) {

                    menorOcupacao = atual;
                    melhorPrateleira = p;
                }
            }
        }

        // verifica se foi encontrada uma prateleira disponivel
        if (melhorPrateleira == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O armazém está cheio"
            );
        }

        // cria a entidade com os dados do dto
        Objeto objeto = ObjetoMapper.toEntity(dto);

        // associa o funcionario o local e a prateleira
        objeto.setUtilizador(funcionario);
        objeto.setLocalRecolha(local);
        objeto.setPrateleira(melhorPrateleira);

        // define o estado inicial do objeto encontrado
        objeto.setEstado("Em Armazém");

        // guarda o objeto
        return objetoRepository.save(objeto);
    }

    /**
     * procura objetos atraves de uma palavra
     *
     * @param palavra palavra a procurar
     * @return lista de objetos encontrados
     */
    public List<Objeto> pesquisarPalavraChave(String palavra) {

        // verifica se foi indicada uma palavra valida
        if (palavra == null || palavra.trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "É necessário indicar uma palavra-chave"
            );
        }

        // pesquisa pela palavra sem os espacos nas extremidades
        return objetoRepository.pesquisarPalavraChave(palavra.trim());
    }

    /**
     * verifica os objetos em armazem que ultrapassaram o prazo
     *
     * @return numero de objetos expirados
     */
    @Transactional
    public int verificarObjetosExpirados() {

        // obtem todos os objetos
        List<Objeto> objetos = objetoRepository.findAll();

        // obtem a data e hora atuais
        LocalDateTime hoje = LocalDateTime.now();

        // conta os objetos expirados
        int total = 0;

        // percorre todos os objetos
        for (Objeto objeto : objetos) {

            // verifica se o objeto esta guardado em armazem
            if (objeto.getData() != null &&
                objeto.getPrateleira() != null &&
                "Em Armazém".equals(objeto.getEstado())) {

                // calcula os dias completos desde a data do objeto
                long dias = ChronoUnit.DAYS.between(
                    objeto.getData(), hoje
                );

                // verifica se ultrapassou os trinta dias completos
                if (dias > 30) {

                    // liberta a prateleira
                    objeto.setPrateleira(null);

                    // altera o estado do objeto
                    objeto.setEstado("Expirado (No Armazém)");

                    // guarda as alteracoes
                    objetoRepository.save(objeto);

                    total++;
                }
            }
        }

        // devolve o numero de objetos expirados
        return total;
    }

    /**
     * doa ou elimina um objeto sem apagar o seu registo
     *
     * @param id identificador do objeto
     * @param funcionarioId identificador do funcionario
     * @return objeto atualizado
     */
    @Transactional
    public Objeto doarOuEliminarObjeto(Long id, Long funcionarioId) {

        // procura o objeto
        Objeto objeto = getObjeto(id);

        // procura o funcionario
        Utilizador funcionario = utilizadorRepository
            .findById(funcionarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        // verifica se o utilizador e funcionario
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        // verifica se o estado permite a doacao ou eliminacao
        if (!"Expirado (No Armazém)".equals(objeto.getEstado()) &&
            !"Em Armazém".equals(objeto.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O estado do objeto não permite a doação ou eliminação"
            );
        }

        // altera o estado e remove a prateleira e o local
        objeto.setEstado("Doado/Eliminado");
        objeto.setPrateleira(null);
        objeto.setLocalRecolha(null);

        // guarda o objeto mantendo o seu historico
        return objetoRepository.save(objeto);
    }

    /**
     * calcula a percentagem de objetos concluidos ou arquivados
     *
     * @return percentagem calculada
     */
    public double calcularEstatisticaEntregas() {

        // conta todos os objetos
        long total = objetoRepository.count();

        // conta os objetos com os estados indicados
        long concluidos = objetoRepository.countByEstadoIn(
            List.of(
                "Arquivado",
                "Entregue",
                "Concluído",
                "Arquivado (Correspondido)"
            )
        );

        // evita a divisao por zero
        if (total == 0) {
            return 0.0;
        }

        // calcula a percentagem
        return ((double) concluidos / total) * 100;
    }

    /**
     * valida os dados obrigatorios de um objeto
     *
     * @param dto dados a validar
     * @throws ResponseStatusException se os dados forem invalidos
     */
    private void validarObjeto(ObjetoDTO dto) {

        // verifica se a marca foi preenchida
        if (dto.marca() == null || dto.marca().trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A marca é obrigatória"
            );
        }

        // verifica se o tipo foi preenchido
        if (dto.tipo() == null || dto.tipo().trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O tipo é obrigatório"
            );
        }

        // verifica se a cor foi preenchida
        if (dto.cor() == null || dto.cor().trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A cor é obrigatória"
            );
        }

        // verifica se a data foi preenchida
        if (dto.dataHoraPerda() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A data é obrigatória"
            );
        }

        // impede o registo de datas futuras
        if (dto.dataHoraPerda().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A data não pode ser superior à atual"
            );
        }
    }

    /**
     * devolve os objetos disponiveis
     *
     * @return lista de objetos disponiveis
     */
    public List<Objeto> getObjetosDisponiveis() {

        // procura os objetos com os estados disponiveis
        return objetoRepository.findByEstadoIn(
            List.of("Em Armazém", "Aguardando Armazém")
        );
    }

    /**
     * devolve os objetos de um determinado utilizador
     *
     * @param utilizadorId identificador do utilizador
     * @return lista de objetos do utilizador
     */
    public List<Objeto> getObjetosByUtilizador(Long utilizadorId) {

        // verifica se o utilizador existe
        if (!utilizadorRepository.existsById(utilizadorId)) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilizador não encontrado"
            );
        }

        // procura os objetos do utilizador com os estados indicados
        return objetoRepository.findByUtilizadorIdAndEstadoIn(
            utilizadorId,
            List.of(
                "Perdido",
                "Autorizado para Levantamento",
                "Agendado para Levantamento",
                "Agendado para levantamento.",
                "Agendado",
                "Em Cacifo",
                "Concluído",
                "Entregue"
            )
        );
    }
}