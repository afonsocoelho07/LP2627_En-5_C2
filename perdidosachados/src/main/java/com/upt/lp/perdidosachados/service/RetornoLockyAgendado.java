package com.upt.lp.perdidosachados.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RetornoLockyAgendado {

    private final LocalService localService;

    public RetornoLockyAgendado(LocalService localService) {
        this.localService = localService;
    }

    @Scheduled(cron = "${locky.retorno.cron}", zone = "Europe/Lisbon")
    public void verificarPrazos() {
        localService.processarRetornosExpirados();
    }
}