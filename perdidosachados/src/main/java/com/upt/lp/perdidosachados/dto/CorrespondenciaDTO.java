package com.upt.lp.perdidosachados.dto;

/**
 * dados da api para correspondencia
 *
 * @param marca marca
 * @param cor cor
 * @param tipo tipo
 * @param localRecolhaId identificador de local recolha
 */
public record CorrespondenciaDTO(
		String marca,
		String cor,
		String tipo,
		Long localRecolhaId
		) {
}
