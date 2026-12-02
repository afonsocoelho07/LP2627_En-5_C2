package com.upt.lp.perdidosachados.entity;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

/** Representa uma estacao com varios cacifos no mesmo edificio. */
@Entity
@Table(name = "ponto_locky")
public class PontoLocky {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    private String nome;

    @Column(name = "descricao", length = 255)
    private String descricao;

    // Muitos pontos podem pertencer ao mesmo Local.
    @ManyToOne(optional = false)
    @JoinColumn(name = "local_id", nullable = false)
    private Local local;

    // Um ponto possui varios cacifos, ordenados pelo seu codigo.
    @OneToMany(mappedBy = "pontoLocky", cascade = {
            CascadeType.PERSIST, CascadeType.MERGE})
    @OrderBy("codigoCacifo ASC")
    private List<Locky> cacifos = new ArrayList<>();

    /**
     * cria ponto locky
     */
    public PontoLocky() { }

    /**
     * cria ponto locky
     *
     * @param nome nome
     * @param descricao descricao
     * @param local local
     */
    public PontoLocky(String nome, String descricao, Local local) {
        if (nome == null || nome.isBlank() || local == null) {
            throw new IllegalArgumentException("Nome e local sao obrigatorios.");
        }
        this.nome = nome.trim();
        this.descricao = descricao;
        this.local = local;
    }

    /**
     * devolve identificador do registo
     *
     * @return identificador do registo
     */
    public Long getId() { return id; }
    /**
     * devolve nome
     *
     * @return nome
     */
    public String getNome() { return nome; }
    /**
     * devolve descricao
     *
     * @return descricao
     */
    public String getDescricao() { return descricao; }
    /**
     * devolve local
     *
     * @return local
     */
    public Local getLocal() { return local; }
    /**
     * define local
     *
     * @param local local
     */
    public void setLocal(Local local) { this.local = local; }
    /**
     * devolve cacifos
     *
     * @return lista dos registos que correspondem a operacao
     */
    public List<Locky> getCacifos() { return cacifos; }

    /** Mantem os dois lados da relacao sincronizados.
     * @param cacifo cacifo
     */
    public void addCacifo(Locky cacifo) {
        if (cacifo == null || cacifo.getCodigoCacifo() == null) {
            throw new IllegalArgumentException("Cacifo invalido.");
        }
        for (Locky existente : cacifos) {
            if (existente.getCodigoCacifo().equalsIgnoreCase(cacifo.getCodigoCacifo())) {
                throw new IllegalArgumentException("Ja existe um cacifo com esse codigo.");
            }
        }
        cacifos.add(cacifo);
        cacifo.setPontoLocky(this);
    }

    /** Devolve o primeiro cacifo LIVRE ou null, sem o reservar.
     * @return resultado da operacao em locky
     */
    public Locky primeiroCacifoDisponivel() {
        for (Locky cacifo : cacifos) {
            if (cacifo.estaLivre()) {
                return cacifo;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Ponto Locky #" + id + " | " + nome
            + " | Edificio: " + (local != null ? local.getNomeEdificio() : "N/A")
            + " | " + (descricao != null ? descricao : "");
    }
}
