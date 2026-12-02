package com.upt.lp.perdidosachados.service;

import com.upt.lp.perdidosachados.repository.LockyRepository;
import com.upt.lp.perdidosachados.repository.ReclamacaoRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.upt.lp.perdidosachados.dto.AgendamentoDTO;
import com.upt.lp.perdidosachados.entity.Agendamento;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.mapper.AgendamentoMapper;
import com.upt.lp.perdidosachados.repository.AgendamentoRepository;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;

/**
 * regras de negocio de agendamento
 */
@Service
public class AgendamentoService {

    /**
     * cria o servico de agendamentos
     */
    public AgendamentoService() {
    }

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private ObjetoRepository objetoRepository;

    @Autowired
    private UtilizadorRepository utilizadorRepository;
    @Autowired
    private LockyRepository lockyRepository;
    @Autowired
    private ReclamacaoRepository reclamacaoRepository;

    /**
     * Cria um novo agendamento de recolha para um objeto e um utilizador.
     * @param dataHora data e hora do agendamento
     * @param objetoId identificador de objeto
     * @param utilizadorId identificador de utilizador
     * @return resultado da operacao em agendamento dto
     */
    @Transactional
    public AgendamentoDTO criarAgendamento(Long objetoId, Long utilizadorId, LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new IllegalArgumentException("A data e hora do agendamento sao obrigatorias.");
        }
        if (dataHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Nao e possivel agendar para uma data/hora no passado.");
        }

        Objeto objeto = objetoRepository.procurarParaLevantamento(objetoId)
                .orElseThrow(() -> new RuntimeException("Objeto nao encontrado com ID: " + objetoId));

        Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                .orElseThrow(() -> new RuntimeException("Utilizador nao encontrado com ID: " + utilizadorId));

        if (lockyRepository.existsByReclamacaoReservada_Objeto_Id(objetoId)) {
            throw new IllegalStateException("Este objeto já tem uma reserva Locky ativa.");
        }
        // verifica os estados que permitem o agendamento
        String estado = objeto.getEstado();
        if (!"Encontrado".equalsIgnoreCase(estado) &&
            !"Autorizado para Levantamento".equalsIgnoreCase(estado) &&
            !"Correspondência Proposta".equalsIgnoreCase(estado)) {
            throw new IllegalStateException("O estado do objeto nao permite o agendamento.");
        }

        if (agendamentoRepository.existsByObjetoId(objetoId)) {
            throw new IllegalStateException("Este objeto ja possui um agendamento ativo.");
        }

        if ("Autorizado para Levantamento".equalsIgnoreCase(estado) &&
            objeto.getUtilizador() != null && !utilizadorId.equals(objeto.getUtilizador().getId()) &&
            !reclamacaoRepository.existsByObjetoIdAndUtilizadorIdAndEstadoIgnoreCaseAndTipoLevantamento(
                    objetoId, utilizadorId, "Aprovada", "PRESENCIAL")) {
            throw new IllegalStateException("O objeto está autorizado para outro utilizador.");
        }
        Agendamento agendamento = new Agendamento(dataHora);
        agendamento.setObjeto(objeto);
        agendamento.setUtilizador(utilizador);

        // atualiza o estado do objeto
        objeto.setEstado("Agendado para Levantamento");
        objetoRepository.save(objeto);

        Agendamento guardado = agendamentoRepository.save(agendamento);
        return AgendamentoMapper.toDTO(guardado);
    }

    /**
     * Lista todos os agendamentos existentes.
     * @return lista dos registos que correspondem a operacao
     */
    public List<AgendamentoDTO> listarTodos() {
        return agendamentoRepository.findAll()
                .stream()
                .map(AgendamentoMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Procura um agendamento pelo seu ID.
     * @param id identificador do registo
     * @return resultado da operacao em agendamento dto
     */
    public AgendamentoDTO procurarPorId(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento nao encontrado com ID: " + id));
        return AgendamentoMapper.toDTO(agendamento);
    }

    /**
     * Lista todos os agendamentos de um determinado utilizador.
     * @param utilizadorId identificador de utilizador
     * @return lista dos registos que correspondem a operacao
     */
    public List<AgendamentoDTO> listarPorUtilizador(Long utilizadorId) {
        if (!utilizadorRepository.existsById(utilizadorId)) {
            throw new RuntimeException("Utilizador nao encontrado com ID: " + utilizadorId);
        }
        return agendamentoRepository.findByUtilizadorId(utilizadorId)
                .stream()
                .map(AgendamentoMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtem o agendamento associado a um objeto especifico.
     * @param objetoId identificador de objeto
     * @return resultado da operacao em agendamento dto
     */
    public AgendamentoDTO procurarPorObjeto(Long objetoId) {
        Agendamento agendamento = agendamentoRepository.findByObjetoId(objetoId)
                .orElseThrow(() -> new RuntimeException("Nao existe agendamento para o objeto com ID: " + objetoId));
        return AgendamentoMapper.toDTO(agendamento);
    }

    /**
     * Filtra agendamentos num intervalo de datas (funcionalidade da C1).
     * @param fim fim do intervalo de pesquisa
     * @param inicio inicio do intervalo de pesquisa
     * @return lista dos registos que correspondem a operacao
     */
    public List<AgendamentoDTO> listarPorIntervaloDatas(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new IllegalArgumentException("Intervalo de datas invalido.");
        }
        return agendamentoRepository.findByDataHoraBetween(inicio, fim)
                .stream()
                .map(AgendamentoMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Lista todos os agendamentos futuros a partir do momento atual.
     * @return lista dos registos que correspondem a operacao
     */
    public List<AgendamentoDTO> listarFuturos() {
        return agendamentoRepository.findByDataHoraAfterOrderByDataHoraAsc(LocalDateTime.now())
                .stream()
                .map(AgendamentoMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Reagenda (atualiza a data e hora) de um agendamento existente.
     * @param id identificador do registo
     * @param novaDataHora nova data e hora do agendamento
     * @return resultado da operacao em agendamento dto
     */
    @Transactional
    public AgendamentoDTO reagendar(Long id, LocalDateTime novaDataHora) {
        if (novaDataHora == null) {
            throw new IllegalArgumentException("A nova data e hora sao obrigatorias.");
        }
        if (novaDataHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Nao e possivel reagendar para uma data/hora no passado.");
        }

        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento nao encontrado com ID: " + id));

        Objeto objeto = agendamento.getObjeto();
        if (objeto == null || !estaAgendado(objeto.getEstado())) {
            throw new IllegalStateException("O estado do objeto nao permite o reagendamento.");
        }

        agendamento.setDataHora(novaDataHora);
        Agendamento atualizado = agendamentoRepository.save(agendamento);
        return AgendamentoMapper.toDTO(atualizado);
    }

    /**
     * conclui o levantamento do objeto agendado
     * @param id identificador do agendamento
     * @param funcionarioId identificador do funcionario
     * @return mensagem de confirmacao
     */
    @Transactional
    public String concluirLevantamento(Long id, Long funcionarioId) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Agendamento nao encontrado"));

        Utilizador funcionario = utilizadorRepository.findById(funcionarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Funcionario nao encontrado"));

        // verifica se o utilizador e funcionario
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador()) &&
            !"Funcionário".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "O utilizador nao e um funcionario");
        }

        Objeto objeto = agendamento.getObjeto();
        if (objeto == null || !estaAgendado(objeto.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "O objeto nao tem um estado de agendamento valido");
        }

        // verifica o local de trabalho do funcionario
        if (funcionario.getLocalTrabalho() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Funcionario sem local de trabalho");
        }

        if (objeto.getLocalRecolha() == null ||
            !funcionario.getLocalTrabalho().getId().equals(objeto.getLocalRecolha().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "O objeto pertence a outro local");
        }

        // conclui o levantamento e liberta a prateleira
        objeto.setEstado("Concluído");
        objeto.setPrateleira(null);
        objetoRepository.save(objeto);
        agendamentoRepository.delete(agendamento);

        return "Levantamento concluido com sucesso. Objeto marcado como Concluído.";
    }

    /**
     * cancela um agendamento e repoe o estado de armazenamento
     * @param id identificador do registo
     */
    @Transactional
    public void cancelarAgendamento(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento nao encontrado com ID: " + id));

        Objeto objeto = agendamento.getObjeto();
        if (objeto != null && estaAgendado(objeto.getEstado())) {
            // verifica se o objeto tem prateleira atribuida
            if (objeto.getPrateleira() != null) {
                objeto.setEstado("Em Armazém");
            } else {
                objeto.setEstado("Aguardando Armazém");
            }
            objetoRepository.save(objeto);
        }

        agendamentoRepository.delete(agendamento);
    }
    /**
     * verifica os estados atuais e anteriores dos objetos agendados
     */
    private boolean estaAgendado(String estado) {
        return "Agendado".equalsIgnoreCase(estado) ||
               "Agendado para Levantamento".equalsIgnoreCase(estado) ||
               "Agendado para levantamento.".equalsIgnoreCase(estado);
    }

    /** Processa agendamentos cuja data de recolha passou há mais de um dia.
     * @return numero de registos processados
     */
    @Transactional
    public int verificarAgendamentosExpirados() {
        List<Agendamento> expirados = agendamentoRepository.findByDataHoraBefore(LocalDateTime.now().minusDays(1));
        int total = 0;
        for (Agendamento agendamento : expirados) {
            Objeto objeto = agendamento.getObjeto();
            if (objeto != null && estaAgendado(objeto.getEstado())) {
                objeto.setEstado(objeto.getPrateleira() == null ? "Aguardando Armazém" : "Em Armazém");
                objetoRepository.save(objeto);
                agendamentoRepository.delete(agendamento);
                total++;
            }
        }
        return total;
    }
}