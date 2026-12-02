package com.upt.lp.perdidosachados.dto;

import java.time.LocalDateTime;

public class ReclamacaoDTO {

    private Long id;
    private LocalDateTime dataReclamacao;
    private String detalhes;
    private String estado;
    private String motivoRejeicao;
    private Long utilizadorId;
    private Long objetoId;
    private String tipoLevantamento;
    private Long localLevantamentoId;
    private Long pontoLockyId;

    public ReclamacaoDTO() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataReclamacao() {
        return dataReclamacao;
    }

    public void setDataReclamacao(LocalDateTime dataReclamacao) {
        this.dataReclamacao = dataReclamacao;
    }

    public String getDetalhes() {
        return detalhes;
    }

    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMotivoRejeicao() {
        return motivoRejeicao;
    }

    public void setMotivoRejeicao(String motivoRejeicao) {
        this.motivoRejeicao = motivoRejeicao;
    }

    public Long getUtilizadorId() {
        return utilizadorId;
    }

    
    public void setUtilizadorId(Long utilizadorId) {
        this.utilizadorId = utilizadorId;
    }

    public Long getObjetoId() {
        return objetoId;
    }

    public void setObjetoId(Long objetoId) {
        this.objetoId = objetoId;
    }

    public String getTipoLevantamento() { return tipoLevantamento; }
    public void setTipoLevantamento(String tipoLevantamento) { this.tipoLevantamento = tipoLevantamento; }
    public Long getLocalLevantamentoId() { return localLevantamentoId; }
    public void setLocalLevantamentoId(Long localLevantamentoId) { this.localLevantamentoId = localLevantamentoId; }
    public Long getPontoLockyId() { return pontoLockyId; }
    public void setPontoLockyId(Long pontoLockyId) { this.pontoLockyId = pontoLockyId; }
}