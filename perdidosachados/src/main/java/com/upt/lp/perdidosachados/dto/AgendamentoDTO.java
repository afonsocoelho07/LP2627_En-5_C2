package com.upt.lp.perdidosachados.dto;

import java.time.LocalDateTime;

/**
 * dados da api para agendamento
 */
public class AgendamentoDTO {

    private Long id;
    private LocalDateTime dataHora;
    private Long objetoId;
    private String objetoDescricao;
    private String localRecolha;
    private Long utilizadorId;
    private String utilizadorNome;

    /**
     * cria agendamento dto
     */
    public AgendamentoDTO() {
    }

    /**
     * cria agendamento dto
     *
     * @param id identificador do registo
     * @param dataHora data e hora do agendamento
     * @param objetoId identificador de objeto
     * @param objetoDescricao objeto descricao
     * @param localRecolha local recolha
     * @param utilizadorId identificador de utilizador
     * @param utilizadorNome utilizador nome
     */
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
     * devolve data e hora do agendamento
     *
     * @return data e hora do agendamento
     */
    public LocalDateTime getDataHora() {
        return dataHora;
    }

    /**
     * define data e hora do agendamento
     *
     * @param dataHora data e hora do agendamento
     */
    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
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
     * devolve objeto descricao
     *
     * @return objeto descricao
     */
    public String getObjetoDescricao() {
        return objetoDescricao;
    }

    /**
     * define objeto descricao
     *
     * @param objetoDescricao objeto descricao
     */
    public void setObjetoDescricao(String objetoDescricao) {
        this.objetoDescricao = objetoDescricao;
    }

    /**
     * devolve local recolha
     *
     * @return local recolha
     */
    public String getLocalRecolha() {
        return localRecolha;
    }

    /**
     * define local recolha
     *
     * @param localRecolha local recolha
     */
    public void setLocalRecolha(String localRecolha) {
        this.localRecolha = localRecolha;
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
     * devolve utilizador nome
     *
     * @return utilizador nome
     */
    public String getUtilizadorNome() {
        return utilizadorNome;
    }

    /**
     * define utilizador nome
     *
     * @param utilizadorNome utilizador nome
     */
    public void setUtilizadorNome(String utilizadorNome) {
        this.utilizadorNome = utilizadorNome;
    }
}