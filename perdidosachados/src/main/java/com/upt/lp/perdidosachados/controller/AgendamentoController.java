package com.upt.lp.perdidosachados.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.upt.lp.perdidosachados.service.AgendamentoService;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    public AgendamentoController(AgendamentoService agendamentoService) {
        this.agendamentoService = agendamentoService;
    }

    @PostMapping("/com-cacifo")
    @ResponseStatus(HttpStatus.CREATED)
    public AgendamentoCriado confirmarComCacifo(@RequestBody AgendarComCacifoPedido pedido) {
        Long id = agendamentoService.confirmarComCacifo(
                pedido.localId(),
                pedido.cacifoId(),
                pedido.reclamacaoId(),
                pedido.utilizadorId(),
                pedido.dataHora());

        return new AgendamentoCriado(id);
    }

    public record AgendarComCacifoPedido(
            Long localId,
            Long cacifoId,
            Long reclamacaoId,
            Long utilizadorId,
            LocalDateTime dataHora) {
    }

    public record AgendamentoCriado(Long id) {
    }
}