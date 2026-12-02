package com.upt.lp.perdidosachados.dto;

/**
 * dados da api para prateleira
 *
 * @param id identificador do registo
 * @param codigoPrateleira codigo prateleira
 * @param lotacaoPrateleira lotacao prateleira
 * @param armazemId identificador de armazem
 */
public record PrateleiraDTO(
		Long id,
		String codigoPrateleira,
		Integer lotacaoPrateleira,
		Long armazemId
		) {

}
