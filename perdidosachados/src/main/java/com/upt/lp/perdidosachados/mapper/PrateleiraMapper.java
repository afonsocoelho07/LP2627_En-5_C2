package com.upt.lp.perdidosachados.mapper;

import com.upt.lp.perdidosachados.dto.PrateleiraDTO;
import com.upt.lp.perdidosachados.entity.Prateleira;

public class PrateleiraMapper {

	public static PrateleiraDTO toDTO(Prateleira prateleira) {
		
		return new PrateleiraDTO(
				prateleira.getId(),
				prateleira.getCodigoPrateleira(),
				prateleira.getLotacaoPrateleira(),
				
				prateleira.getArmazem() == null
				? null : prateleira.getArmazem().getId()
				);
	}
	
	public static Prateleira toEntity(PrateleiraDTO dto) {
		
		Prateleira p = new Prateleira();
		
		p.setCodigoPrateleira(dto.codigoPrateleira());
		p.setLotacaoPrateleira(dto.lotacaoPrateleira());
		
		return p;
	}
}
