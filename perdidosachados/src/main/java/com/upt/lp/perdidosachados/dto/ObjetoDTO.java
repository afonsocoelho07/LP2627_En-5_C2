package com.upt.lp.perdidosachados.dto;

import java.time.LocalDateTime;

/**
 * representa os dados do objeto enviados e recebidos pela api
 *
 * @param id identificador do objeto
 * @param dataHoraPerda data e hora da perda do objeto
 * @param marca marca do objeto
 * @param tipo tipo do objeto
 * @param cor cor do objeto
 * @param estado estado atual do objeto
 * @param utilizadorId identificador do utilizador
 * @param prateleiraId identificador da prateleira
 * @param objetoAssociadoId identificador do objeto associado
 * @param localRecolhaId identificador do local de recolha
 */
public record ObjetoDTO(
    Long id, 
    LocalDateTime dataHoraPerda,
    String marca,
    String tipo,
    String cor,
    String estado,
    Long utilizadorId,
    Long prateleiraId,
    Long objetoAssociadoId,
    Long localRecolhaId
) {}