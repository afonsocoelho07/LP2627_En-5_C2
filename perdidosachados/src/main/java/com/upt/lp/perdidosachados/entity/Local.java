package com.upt.lp.perdidosachados.entity;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

/**
 * representa local
 */
@Entity
@Table(name = "locais")
public class Local {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome_edificio")
    private String nomeEdificio;

    @Column(name = "descricao_local")
    private String descricaoLocal;
    
    @Column(name = "hora_inicio")
    private String horaInicio;

    @Column(name = "hora_fim")
    private String horaFim;

    @OneToMany(mappedBy = "local", cascade = CascadeType.ALL)
    private List<Armazem> armazens = new ArrayList<>();

    /**
     * cria local
     */
    public Local() {
    }

    /**
     * cria local
     *
     * @param nomeEdificio nome edificio
     * @param descricaoLocal descricao local
     * @param horaInicio hora inicio
     * @param horaFim hora fim
     */
    public Local(String nomeEdificio, String descricaoLocal, String horaInicio, String horaFim) {
        this.nomeEdificio = nomeEdificio;
        this.descricaoLocal = descricaoLocal;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    /**
     * devolve identificador do registo
     *
     * @return identificador do registo
     */
    public Long getId() { 
    	return id; }
    /**
     * devolve nome edificio
     *
     * @return nome edificio
     */
    public String getNomeEdificio() { 
    	return nomeEdificio; }
    /**
     * define nome edificio
     *
     * @param nomeEdificio nome edificio
     */
    public void setNomeEdificio(String nomeEdificio) { 
    	this.nomeEdificio = nomeEdificio; }
    /**
     * devolve descricao local
     *
     * @return descricao local
     */
    public String getDescricaoLocal() { 
    	return descricaoLocal; }
    /**
     * define descricao local
     *
     * @param descricaoLocal descricao local
     */
    public void setDescricaoLocal(String descricaoLocal) { 
    	this.descricaoLocal = descricaoLocal; }
    
    /**
     * devolve hora inicio
     *
     * @return hora inicio
     */
    public String getHoraInicio() { 
    	return horaInicio; }
    
    /**
     * define hora inicio
     *
     * @param horaInicio hora inicio
     */
    public void setHoraInicio(String horaInicio) { 
    	this.horaInicio = horaInicio; }
    //
    /**
     * devolve hora fim
     *
     * @return hora fim
     */
    public String getHoraFim() { 
    	return horaFim; }
    //
    /**
     * define hora fim
     *
     * @param horaFim hora fim
     */
    public void setHoraFim(String horaFim) { 
    	this.horaFim = horaFim; }
    //
    /**
     * devolve armazens
     *
     * @return lista dos registos que correspondem a operacao
     */
    public List<Armazem> getArmazens() { 
    	return armazens; }
    /**
     * adiciona armazem
     *
     * @param armazem armazem
     */
    public void addArmazem(Armazem armazem) {
        armazens.add(armazem);
        armazem.setLocal(this);
    }

    @Override
    public String toString() {
        return "Local: " + id + " | Edificio: " + nomeEdificio + " | Horário: " + horaInicio + " às " + horaFim;
    }
}