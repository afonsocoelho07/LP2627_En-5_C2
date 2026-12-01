package com.upt.lp.perdidosachados.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;

import com.upt.lp.perdidosachados.entity.Agendamento;
import com.upt.lp.perdidosachados.entity.Reclamacao;
import com.upt.lp.perdidosachados.repository.AgendamentoRepository;
import com.upt.lp.perdidosachados.repository.ReclamacaoRepository;


/**
 * Coordena a criação do agendamento e a reserva do cacifo.
 */
@Service
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final ReclamacaoRepository reclamacaoRepository;
    private final LocalService localService;

    public AgendamentoService(
            AgendamentoRepository agendamentoRepository,
            ReclamacaoRepository reclamacaoRepository,
            LocalService localService) {
        this.agendamentoRepository = agendamentoRepository;
        this.reclamacaoRepository = reclamacaoRepository;
        this.localService = localService;
    }
    
    /**
     * Reserva o cacifo e guarda o agendamento na mesma transação.
     *
     * @param localId identificador do local escolhido
     * @param cacifoId identificador do cacifo escolhido
     * @param reclamacaoId identificador da reclamação aprovada
     * @param utilizadorId identificador do utente da reclamação
     * @param dataHora data e hora futuras da recolha
     * @return identificador do agendamento criado
     */
    @Transactional
    public Long confirmarComCacifo(
            Long localId, Long cacifoId, Long reclamacaoId,
            Long utilizadorId, LocalDateTime dataHora) {

        if (dataHora == null || !dataHora.isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Escolhe uma data e hora futuras");
        }

        Reclamacao reclamacao = reclamacaoRepository.findById(reclamacaoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reclamação não encontrada"));

        localService.reservarCacifo(localId, cacifoId, reclamacaoId, utilizadorId);

        Agendamento agendamento = new Agendamento(dataHora);
        agendamento.setUtilizador(reclamacao.getUtilizador());
        agendamento.setObjeto(reclamacao.getObjeto());

        return agendamentoRepository.save(agendamento).getId();
    }
}