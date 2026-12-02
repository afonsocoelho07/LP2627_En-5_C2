package com.upt.lp.perdidosachados.dto;

/**
 * dados da api para armazem
 *
 * @param id identificador do registo
 * @param nomeArmazem nome armazem
 * @param localId identificador de local
 */
public record ArmazemDTO(
    Long id,
    String nomeArmazem,
    Long localId
) {}