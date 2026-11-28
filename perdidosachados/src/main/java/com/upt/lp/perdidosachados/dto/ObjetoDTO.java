package com.upt.lp.perdidosachados.dto;

import java.time.LocalDateTime;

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