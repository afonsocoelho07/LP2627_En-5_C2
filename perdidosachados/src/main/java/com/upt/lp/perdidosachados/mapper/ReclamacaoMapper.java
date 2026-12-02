package com.upt.lp.perdidosachados.mapper;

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

        dto.setTipoLevantamento(reclamacao.getTipoLevantamento());
        if (reclamacao.getLocalLevantamento() != null) {
            dto.setLocalLevantamentoId(reclamacao.getLocalLevantamento().getId());
        }
        if (reclamacao.getPontoLockyEscolhido() != null) {
            dto.setPontoLockyId(reclamacao.getPontoLockyEscolhido().getId());
        }
        return dto;
    }

    
    public Reclamacao toEntity(ReclamacaoDTO dto) {
        if (dto == null) {
            return null;
        }

        // os valores por defeito sao definidos no service ao criar
        Reclamacao reclamacao = new Reclamacao(
                dto.getDataReclamacao(), dto.getDetalhes(), dto.getEstado());
        reclamacao.setMotivoRejeicao(dto.getMotivoRejeicao());
        return reclamacao;
    }
}