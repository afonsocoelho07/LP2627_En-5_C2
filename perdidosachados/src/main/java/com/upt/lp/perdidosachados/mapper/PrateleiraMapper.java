package com.upt.lp.perdidosachados.mapper;

import com.upt.lp.perdidosachados.dto.PrateleiraDTO;
import com.upt.lp.perdidosachados.entity.Prateleira;

/**
 * conversao entre entidades e dados da api para prateleira
 */
public class PrateleiraMapper {

    /**
     * cria o conversor sem dados iniciais
     */
    public PrateleiraMapper() {
    }

	/**
	 * converte a entidade para os dados da api
	 *
	 * @param prateleira prateleira
	 * @return resultado da operacao em prateleira dto
	 */
	public static PrateleiraDTO toDTO(Prateleira prateleira) {
		
		return new PrateleiraDTO(
				prateleira.getId(),
				prateleira.getCodigoPrateleira(),
				prateleira.getLotacaoPrateleira(),
				
				prateleira.getArmazem() == null
				? null : prateleira.getArmazem().getId()
				);
	}
	
	/**
	 * converte os dados da api numa entidade
	 *
	 * @param dto dados recebidos para a operacao
	 * @return resultado da operacao em prateleira
	 */
	public static Prateleira toEntity(PrateleiraDTO dto) {
		
		Prateleira p = new Prateleira();
		
		p.setCodigoPrateleira(dto.codigoPrateleira());
		p.setLotacaoPrateleira(dto.lotacaoPrateleira());
		
		return p;
	}
}
