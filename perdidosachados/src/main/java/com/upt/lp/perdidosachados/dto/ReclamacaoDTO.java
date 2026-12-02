package com.upt.lp.perdidosachados.dto;

import java.time.LocalDateTime;

/**
 * dados da api para reclamacao
 */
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

    /**
     * cria reclamacao dto
     */
    public ReclamacaoDTO() {
    }

    /**
     * devolve identificador do registo
     *
     * @return identificador do registo
     */
    public Long getId() {
        return id;
    }

    /**
     * define identificador do registo
     *
     * @param id identificador do registo
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * devolve data reclamacao
     *
     * @return data reclamacao
     */
    public LocalDateTime getDataReclamacao() {
        return dataReclamacao;
    }

    /**
     * define data reclamacao
     *
     * @param dataReclamacao data reclamacao
     */
    public void setDataReclamacao(LocalDateTime dataReclamacao) {
        this.dataReclamacao = dataReclamacao;
    }

    /**
     * devolve detalhes
     *
     * @return detalhes
     */
    public String getDetalhes() {
        return detalhes;
    }

    /**
     * define detalhes
     *
     * @param detalhes detalhes
     */
    public void setDetalhes(String detalhes) {
        this.detalhes = detalhes;
    }

    /**
     * devolve estado
     *
     * @return estado
     */
    public String getEstado() {
        return estado;
    }

    /**
     * define estado
     *
     * @param estado estado
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * devolve motivo rejeicao
     *
     * @return motivo rejeicao
     */
    public String getMotivoRejeicao() {
        return motivoRejeicao;
    }

    /**
     * define motivo rejeicao
     *
     * @param motivoRejeicao motivo rejeicao
     */
    public void setMotivoRejeicao(String motivoRejeicao) {
        this.motivoRejeicao = motivoRejeicao;
    }

    /**
     * devolve identificador de utilizador
     *
     * @return identificador de utilizador
     */
    public Long getUtilizadorId() {
        return utilizadorId;
    }

    
    /**
     * define identificador de utilizador
     *
     * @param utilizadorId identificador de utilizador
     */
    public void setUtilizadorId(Long utilizadorId) {
        this.utilizadorId = utilizadorId;
    }

    /**
     * devolve identificador de objeto
     *
     * @return identificador de objeto
     */
    public Long getObjetoId() {
        return objetoId;
    }

    /**
     * define identificador de objeto
     *
     * @param objetoId identificador de objeto
     */
    public void setObjetoId(Long objetoId) {
        this.objetoId = objetoId;
    }

    /**
     * devolve tipo levantamento
     *
     * @return tipo levantamento
     */
    public String getTipoLevantamento() { return tipoLevantamento; }
    /**
     * define tipo levantamento
     *
     * @param tipoLevantamento tipo levantamento
     */
    public void setTipoLevantamento(String tipoLevantamento) { this.tipoLevantamento = tipoLevantamento; }
    /**
     * devolve identificador de local levantamento
     *
     * @return identificador de local levantamento
     */
    public Long getLocalLevantamentoId() { return localLevantamentoId; }
    /**
     * define identificador de local levantamento
     *
     * @param localLevantamentoId identificador de local levantamento
     */
    public void setLocalLevantamentoId(Long localLevantamentoId) { this.localLevantamentoId = localLevantamentoId; }
    /**
     * devolve identificador de ponto locky
     *
     * @return identificador de ponto locky
     */
    public Long getPontoLockyId() { return pontoLockyId; }
    /**
     * define identificador de ponto locky
     *
     * @param pontoLockyId identificador de ponto locky
     */
    public void setPontoLockyId(Long pontoLockyId) { this.pontoLockyId = pontoLockyId; }
}