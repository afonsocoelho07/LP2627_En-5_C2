package com.upt.lp.perdidosachados.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import jakarta.persistence.OneToOne;

/**
 * representa um objeto no sistema de perdidos e achados
 */
@Entity
@Table(name = "objeto")
public class Objeto {

    /** identificador unico do objeto */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    /** data e hora da perda ou descoberta do objeto */
    @Column(name = "data_hora_perda")
    private LocalDateTime data;

    /** marca do objeto */
    private String marca;

    /** tipo do objeto */
    private String tipo;

    /** cor do objeto */
    private String cor;

    /** estado atual do objeto */
    private String estado;

    /** utilizador associado ao objeto */
    @ManyToOne
    @JoinColumn(name = "utilizador_id")
    private Utilizador utilizador;

    /** prateleira onde o objeto esta guardado */
    @ManyToOne
    @JoinColumn(name = "prateleira_id")
    private Prateleira prateleira;

    /** objeto associado a este objeto */
    @OneToOne
    @JoinColumn(name = "associado_id")
    private Objeto objetoAssociado;

    /** local associado ao objeto */
    @ManyToOne
    @JoinColumn(name = "local_recolha_id")
    private Local localRecolha;

    /**
     * construtor vazio
     */
    public Objeto() {}

    /**
     * construtor com os dados principais do objeto
     *
     * @param data data e hora do objeto
     * @param marca marca do objeto
     * @param tipo tipo do objeto
     * @param cor cor do objeto
     * @param estado estado do objeto
     */
    public Objeto(LocalDateTime data, String marca, String tipo,
                  String cor, String estado) {
        this.data = data;
        this.marca = marca;
        this.tipo = tipo;
        this.cor = cor;
        this.estado = estado;
    }

    /**
     * devolve o identificador do objeto
     *
     * @return identificador do objeto
     */
    public Long getId() {
        return id;
    }

    /**
     * define o identificador do objeto
     *
     * @param id identificador do objeto
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * devolve a data do objeto
     *
     * @return data do objeto
     */
    public LocalDateTime getData() {
        return data;
    }

    /**
     * define a data do objeto
     *
     * @param data data do objeto
     */
    public void setData(LocalDateTime data) {
        this.data = data;
    }

    /**
     * devolve a marca do objeto
     *
     * @return marca do objeto
     */
    public String getMarca() {
        return marca;
    }

    /**
     * define a marca do objeto
     *
     * @param marca marca do objeto
     */
    public void setMarca(String marca) {
        this.marca = marca;
    }

    /**
     * devolve o tipo do objeto
     *
     * @return tipo do objeto
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * define o tipo do objeto
     *
     * @param tipo tipo do objeto
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * devolve a cor do objeto
     *
     * @return cor do objeto
     */
    public String getCor() {
        return cor;
    }

    /**
     * define a cor do objeto
     *
     * @param cor cor do objeto
     */
    public void setCor(String cor) {
        this.cor = cor;
    }

    /**
     * devolve o estado do objeto
     *
     * @return estado do objeto
     */
    public String getEstado() {
        return estado;
    }

    /**
     * define o estado do objeto
     *
     * @param estado estado do objeto
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /**
     * devolve o utilizador associado
     *
     * @return utilizador associado
     */
    public Utilizador getUtilizador() {
        return utilizador;
    }

    /**
     * define o utilizador associado
     *
     * @param utilizador utilizador associado
     */
    public void setUtilizador(Utilizador utilizador) {
        this.utilizador = utilizador;
    }

    /**
     * devolve a prateleira do objeto
     *
     * @return prateleira do objeto
     */
    public Prateleira getPrateleira() {
        return prateleira;
    }

    /**
     * define a prateleira do objeto
     *
     * @param prateleira prateleira do objeto
     */
    public void setPrateleira(Prateleira prateleira) {
        this.prateleira = prateleira;
    }

    /**
     * devolve o objeto associado
     *
     * @return objeto associado
     */
    public Objeto getObjetoAssociado() {
        return objetoAssociado;
    }

    /**
     * define o objeto associado
     *
     * @param objetoAssociado objeto associado
     */
    public void setObjetoAssociado(Objeto objetoAssociado) {
        this.objetoAssociado = objetoAssociado;
    }

    /**
     * devolve o local de recolha
     *
     * @return local de recolha
     */
    public Local getLocalRecolha() {
        return localRecolha;
    }

    /**
     * define o local de recolha
     *
     * @param localRecolha local de recolha
     */
    public void setLocalRecolha(Local localRecolha) {
        this.localRecolha = localRecolha;
    }

    /**
     * apresenta os dados principais do objeto
     *
     * @return dados do objeto em texto
     */
    @Override
    public String toString() {

        // verifica se existe um local associado
        String infoLocal = (localRecolha != null)
            ? " | Entregue em: " + localRecolha.getNomeEdificio()
            : "";

        return "ID: " + id + " | Marca: " + marca + " | Tipo: "
            + tipo + " | Cor: " + cor + " | Estado: "
            + estado + infoLocal;
    }
}