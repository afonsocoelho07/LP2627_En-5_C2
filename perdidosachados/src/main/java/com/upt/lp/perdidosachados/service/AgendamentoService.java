package com.upt.lp.perdidosachados.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.upt.lp.perdidosachados.dto.AgendamentoDTO;
import com.upt.lp.perdidosachados.entity.Agendamento;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.mapper.AgendamentoMapper;
import com.upt.lp.perdidosachados.repository.AgendamentoRepository;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;

@Service
public class AgendamentoService {

    @Autowired
    private AgendamentoRepository agendamentoRepository;

    @Autowired
    private ObjetoRepository objetoRepository;

    @Autowired
    private UtilizadorRepository utilizadorRepository;

    /**
     * Cria um novo agendamento de recolha para um objeto e um utilizador.
     */
    @Transactional
    public AgendamentoDTO criarAgendamento(Long objetoId, Long utilizadorId, LocalDateTime dataHora) {
        if (dataHora == null) {
            throw new IllegalArgumentException("A data e hora do agendamento sao obrigatorias.");
        }
        if (dataHora.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Nao e possivel agendar para uma data/hora no passado.");
        }

        Objeto objeto = objetoRepository.findById(objetoId)
                .orElseThrow(() -> new RuntimeException("Objeto nao encontrado com ID: " + objetoId));

        Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                .orElseThrow(() -> new RuntimeException("Utilizador nao encontrado com ID: " + utilizadorId));

        if (objeto.getEstado() != null && objeto.getEstado().equalsIgnoreCase("Entregue")) {
            throw new IllegalStateException("Nao e possivel agendar: o objeto ja foi entregue.");
        }

        if (agendamentoRepository.existsByObjetoId(objetoId)) {
            throw new IllegalStateException("Este objeto ja possui um agendamento ativo.");
        }

        Agendamento agendamento = new Agendamento(dataHora);
        agendamento.setObjeto(objeto);
        agendamento.setUtilizador(utilizador);

        // Atualiza o estado do objeto para Agendado (regra da C1)
        objeto.setEstado("Agendado");
        objetoRepository.save(objeto);

        Agendamento guardado = agendamentoRepository.save(agendamento);
        return AgendamentoMapper.toDTO(guardado);
    }

    /**
     * Lista todos os agendamentos existentes.
     */
    public List<AgendamentoDTO> listarTodos() {
        return agendamentoRepository.findAll()
                .stream()
                .map(AgendamentoMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Procura um agendamento pelo seu ID.
     */
    public AgendamentoDTO procurarPorId(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento nao encontrado com ID: " + id));
        return AgendamentoMapper.toDTO(agendamento);
    }

    /**
     * Lista todos os agendamentos de um determinado utilizador.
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
     */
    public AgendamentoDTO procurarPorObjeto(Long objetoId) {
        Agendamento agendamento = agendamentoRepository.findByObjetoId(objetoId)
                .orElseThrow(() -> new RuntimeException("Nao existe agendamento para o objeto com ID: " + objetoId));
        return AgendamentoMapper.toDTO(agendamento);
    }

    /**
     * Filtra agendamentos num intervalo de datas (funcionalidade da C1).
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
     */
    public List<AgendamentoDTO> listarFuturos() {
        return agendamentoRepository.findByDataHoraAfterOrderByDataHoraAsc(LocalDateTime.now())
                .stream()
                .map(AgendamentoMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Reagenda (atualiza a data e hora) de um agendamento existente.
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
        if (objeto != null && objeto.getEstado() != null && objeto.getEstado().equalsIgnoreCase("Entregue")) {
            throw new IllegalStateException("Nao e possivel reagendar: o objeto ja foi entregue.");
        }

        agendamento.setDataHora(novaDataHora);
        Agendamento atualizado = agendamentoRepository.save(agendamento);
        return AgendamentoMapper.toDTO(atualizado);
    }

    /**
     * Conclui o levantamento do objeto agendado:
     * marca o objeto como Entregue, liberta a prateleira e encerra o agendamento.
     */
    @Transactional
    public String concluirLevantamento(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento nao encontrado com ID: " + id));

        Objeto objeto = agendamento.getObjeto();
        if (objeto != null) {
            objeto.setEstado("Entregue");
            objeto.setPrateleira(null); // Liberta espaco na prateleira (regra C1)
            objetoRepository.save(objeto);
        }

        agendamentoRepository.delete(agendamento);
        return "Levantamento concluido com sucesso. Objeto marcado como Entregue.";
    }

    /**
     * Cancela um agendamento existente e repoem o estado do objeto para Achado.
     */
    @Transactional
    public void cancelarAgendamento(Long id) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Agendamento nao encontrado com ID: " + id));

        Objeto objeto = agendamento.getObjeto();
        if (objeto != null && objeto.getEstado() != null && objeto.getEstado().equalsIgnoreCase("Agendado")) {
            objeto.setEstado("Achado");
            objetoRepository.save(objeto);
        }

        agendamentoRepository.delete(agendamento);
    }
}