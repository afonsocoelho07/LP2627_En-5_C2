package com.upt.lp.perdidosachados.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.perdidosachados.dto.AgendamentoDTO;
import com.upt.lp.perdidosachados.service.AgendamentoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/agendamentos")
@Tag(name = "Agendamentos", description = "Gestao de agendamentos de recolha de objetos perdidos e achados")
public class AgendamentoController {

    @Autowired
    private AgendamentoService agendamentoService;

    @Operation(summary = "Criar um novo agendamento", description = "Agenda a recolha de um objeto por um utilizador numa data e hora especifica.")
    @PostMapping
    public ResponseEntity<?> criarAgendamento(
            @RequestParam Long objetoId,
            @RequestParam Long utilizadorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataHora) {
        try {
            AgendamentoDTO criado = agendamentoService.criarAgendamento(objetoId, utilizadorId, dataHora);
            return ResponseEntity.status(HttpStatus.CREATED).body(criado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }

    @Operation(summary = "Listar todos os agendamentos", description = "Devolve a lista completa de agendamentos registados.")
    @GetMapping
    public ResponseEntity<List<AgendamentoDTO>> listarTodos() {
        return ResponseEntity.ok(agendamentoService.listarTodos());
    }

    @Operation(summary = "Obter agendamento por ID", description = "Procura e devolve os detalhes de um agendamento especifico.")
    @GetMapping("/{id}")
    public ResponseEntity<?> procurarPorId(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(agendamentoService.procurarPorId(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }

    @Operation(summary = "Listar agendamentos por utilizador", description = "Devolve todos os agendamentos associados a um utilizador.")
    @GetMapping("/utilizador/{utilizadorId}")
    public ResponseEntity<?> listarPorUtilizador(@PathVariable Long utilizadorId) {
        try {
            return ResponseEntity.ok(agendamentoService.listarPorUtilizador(utilizadorId));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }

    @Operation(summary = "Obter agendamento por objeto", description = "Devolve o agendamento ativo associado a um objeto especifico.")
    @GetMapping("/objeto/{objetoId}")
    public ResponseEntity<?> procurarPorObjeto(@PathVariable Long objetoId) {
        try {
            return ResponseEntity.ok(agendamentoService.procurarPorObjeto(objetoId));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }

    @Operation(summary = "Filtrar agendamentos por intervalo de datas", description = "Devolve os agendamentos marcados entre duas datas/horas.")
    @GetMapping("/intervalo")
    public ResponseEntity<?> listarPorIntervalo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        try {
            return ResponseEntity.ok(agendamentoService.listarPorIntervaloDatas(inicio, fim));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", e.getMessage()));
        }
    }

    @Operation(summary = "Listar agendamentos futuros", description = "Devolve os agendamentos marcados a partir da data e hora atual, ordenados por data.")
    @GetMapping("/futuros")
    public ResponseEntity<List<AgendamentoDTO>> listarFuturos() {
        return ResponseEntity.ok(agendamentoService.listarFuturos());
    }

    @Operation(summary = "Reagendar data e hora", description = "Atualiza a data e hora de um agendamento existente.")
    @PutMapping("/{id}")
    public ResponseEntity<?> reagendar(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime novaDataHora) {
        try {
            AgendamentoDTO atualizado = agendamentoService.reagendar(id, novaDataHora);
            return ResponseEntity.ok(atualizado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }

    @Operation(summary = "Concluir levantamento do objeto", description = "O funcionario do local confirma o levantamento, marca o objeto como Concluído e liberta a prateleira.")
    @PutMapping("/{id}/concluir")
    public ResponseEntity<?> concluirLevantamento(
            @PathVariable Long id,
            @RequestParam("funcionarioId") Long funcionarioId) {
        try {
            String mensagem = agendamentoService.concluirLevantamento(id, funcionarioId);
            return ResponseEntity.ok(Map.of("mensagem", mensagem));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("erro", e.getReason()));
        }
    }

    @Operation(summary = "Cancelar agendamento", description = "Cancela e remove um agendamento, repondo o estado Em Armazém ou Aguardando Armazém.")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelarAgendamento(@PathVariable Long id) {
        try {
            agendamentoService.cancelarAgendamento(id);
            return ResponseEntity.ok(Map.of("mensagem", "Agendamento cancelado com sucesso."));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", e.getMessage()));
        }
    }

    @PostMapping("/expirados")
    @Operation(summary = "Processar agendamentos expirados")
    public ResponseEntity<Integer> verificarExpirados() {
        return ResponseEntity.ok(agendamentoService.verificarAgendamentosExpirados());
    }
}