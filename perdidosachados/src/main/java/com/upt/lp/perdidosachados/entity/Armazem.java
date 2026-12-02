package com.upt.lp.perdidosachados.entity;

import java.util.ArrayList;
import java.util.List;

/**
 * representa armazem
 */
@jakarta.persistence.Entity
@jakarta.persistence.Table(name = "Armazem")
public class Armazem {

	@jakarta.persistence.Id
	@jakarta.persistence.GeneratedValue(
			strategy = jakarta.persistence.GenerationType.IDENTITY)
	private Long id;
	
	@jakarta.persistence.Column(name ="nome_armazem")
	private String nomeArmazem;
	
	@jakarta.persistence.ManyToOne
	@jakarta.persistence.JoinColumn(name = "local_id")
	private Local local;
	
	@jakarta.persistence.OneToMany(mappedBy= "armazem", cascade =
			jakarta.persistence.CascadeType.ALL)
	private List <Prateleira> prateleiras = new ArrayList<>();
	
	/**
	 * cria armazem
	 */
	public Armazem() {}
	
	/**
	 * cria armazem
	 *
	 * @param nomeArmazem nome armazem
	 */
	public Armazem(String nomeArmazem) {
		this.nomeArmazem = nomeArmazem;
	}

	/**
	 * devolve nome armazem
	 *
	 * @return nome armazem
	 */
	public String getNomeArmazem() {
		return nomeArmazem;
	}

	/**
	 * define nome armazem
	 *
	 * @param nomeArmazem nome armazem
	 */
	public void setNomeArmazem(String nomeArmazem) {
		this.nomeArmazem = nomeArmazem;
	}

	/**
	 * devolve local
	 *
	 * @return local
	 */
	public Local getLocal() {
		return local;
	}

	/**
	 * define local
	 *
	 * @param local local
	 */
	public void setLocal(Local local) {
		this.local = local;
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
	 * devolve prateleiras
	 *
	 * @return lista dos registos que correspondem a operacao
	 */
	public List<Prateleira> getPrateleiras() {
		return prateleiras;
	}
	
	/**
	 * adiciona prateleira
	 *
	 * @param prateleira prateleira
	 */
	public void addPrateleira(Prateleira prateleira) {
		prateleiras.add(prateleira);
		prateleira.setArmazem(this);
	}
	
	@Override
	public String toString() {
		return "Armazem: " + id + "; Nome: " + nomeArmazem;
	}
}
