package com.upt.lp.perdidosachados.dto;

import java.time.LocalDateTime;

public class AgendamentoDTO {

    private Long id;
    private LocalDateTime dataHora;
    private Long objetoId;
    private String objetoDescricao;
    private String localRecolha;
    private Long utilizadorId;
    private String utilizadorNome;

    public AgendamentoDTO() {
    }

    public AgendamentoDTO(Long id, LocalDateTime dataHora, Long objetoId, String objetoDescricao,
                          String localRecolha, Long utilizadorId, String utilizadorNome) {
        this.id = id;
        this.dataHora = dataHora;
        this.objetoId = objetoId;
        this.objetoDescricao = objetoDescricao;
        this.localRecolha = localRecolha;
        this.utilizadorId = utilizadorId;
        this.utilizadorNome = utilizadorNome;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public Long getObjetoId() {
        return objetoId;
    }

    public void setObjetoId(Long objetoId) {
        this.objetoId = objetoId;
    }

    public String getObjetoDescricao() {
        return objetoDescricao;
    }

    public void setObjetoDescricao(String objetoDescricao) {
        this.objetoDescricao = objetoDescricao;
    }

    public String getLocalRecolha() {
        return localRecolha;
    }

    public void setLocalRecolha(String localRecolha) {
        this.localRecolha = localRecolha;
    }

    public Long getUtilizadorId() {
        return utilizadorId;
    }

    public void setUtilizadorId(Long utilizadorId) {
        this.utilizadorId = utilizadorId;
    }

    public String getUtilizadorNome() {
        return utilizadorNome;
    }

    public void setUtilizadorNome(String utilizadorNome) {
        this.utilizadorNome = utilizadorNome;
    }
}