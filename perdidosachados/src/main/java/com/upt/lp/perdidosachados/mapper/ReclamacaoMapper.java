package com.upt.lp.perdidosachados.mapper;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.upt.lp.perdidosachados.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachados.entity.Reclamacao;

@Component
public class ReclamacaoMapper {

    public ReclamacaoDTO toDTO(Reclamacao reclamacao) {
        if (reclamacao == null) {
            return null;
        }

        ReclamacaoDTO dto = new ReclamacaoDTO();
        dto.setId(reclamacao.getId());
        dto.setDataReclamacao(reclamacao.getDataReclamacao());
        dto.setDetalhes(reclamacao.getDetalhes());
        dto.setEstado(reclamacao.getEstado());
        dto.setMotivoRejeicao(reclamacao.getMotivoRejeicao());

        if (reclamacao.getUtilizador() != null) {
            dto.setUtilizadorId(reclamacao.getUtilizador().getId());
        }

        if (reclamacao.getObjeto() != null) {
            dto.setObjetoId(reclamacao.getObjeto().getId());
        }

        return dto;
    }

    
    public Reclamacao toEntity(ReclamacaoDTO dto) {
        if (dto == null) {
            return null;
        }

        LocalDateTime data = dto.getDataReclamacao() != null ? dto.getDataReclamacao() : LocalDateTime.now();
        String estado = (dto.getEstado() != null && !dto.getEstado().isBlank()) ? dto.getEstado() : "PENDENTE";

        Reclamacao reclamacao = new Reclamacao(data, dto.getDetalhes(), estado);
        reclamacao.setMotivoRejeicao(dto.getMotivoRejeicao());
        return reclamacao;
    }
}