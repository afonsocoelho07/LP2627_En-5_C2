package com.upt.lp.perdidosachados.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Aciona periodicamente a verificação de prazos de levantamento Locky.
 */
@Component
public class RetornoLockyAgendado {

    private final LocalService localService;

    /**
     * cria retorno locky agendado
     *
     * @param localService servico de local
     */
    public RetornoLockyAgendado(LocalService localService) {
        this.localService = localService;
    }

    /**
     * Executa a verificação no horário configurado em {@code locky.retorno.cron}.
     */
    @Scheduled(cron = "${locky.retorno.cron}", zone = "Europe/Lisbon")
    public void verificarPrazos() {
        localService.processarRetornosExpirados();
    }
}