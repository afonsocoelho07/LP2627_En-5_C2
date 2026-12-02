package com.upt.lp.perdidosachados.mapper;

import com.upt.lp.perdidosachados.dto.AgendamentoDTO;
import com.upt.lp.perdidosachados.entity.Agendamento;

/**
 * conversao entre entidades e dados da api para agendamento
 */
public class AgendamentoMapper {

    /**
     * cria o conversor sem dados iniciais
     */
    public AgendamentoMapper() {
    }

    /**
     * converte a entidade para os dados da api
     *
     * @param agendamento agendamento
     * @return resultado da operacao em agendamento dto
     */
    public static AgendamentoDTO toDTO(Agendamento agendamento) {
        if (agendamento == null) {
            return null;
        }

        Long objetoId = null;
        String objetoDescricao = null;
        String localRecolha = null;

        if (agendamento.getObjeto() != null) {
            objetoId = agendamento.getObjeto().getId();
            objetoDescricao = agendamento.getObjeto().getTipo() + " - " + agendamento.getObjeto().getMarca();
            if (agendamento.getObjeto().getLocalRecolha() != null) {
                localRecolha = agendamento.getObjeto().getLocalRecolha().getNomeEdificio();
            }
        }

        Long utilizadorId = null;
        String utilizadorNome = null;

        if (agendamento.getUtilizador() != null) {
            utilizadorId = agendamento.getUtilizador().getId();
            utilizadorNome = agendamento.getUtilizador().getNomeUtilizador();
        }

        return new AgendamentoDTO(
                agendamento.getId(),
                agendamento.getDataHora(),
                objetoId,
                objetoDescricao,
                localRecolha,
                utilizadorId,
                utilizadorNome
        );
    }
}