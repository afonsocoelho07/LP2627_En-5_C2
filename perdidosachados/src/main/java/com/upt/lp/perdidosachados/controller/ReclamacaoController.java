package com.upt.lp.perdidosachados.controller;

import org.springframework.web.bind.annotation.RequestParam;
import com.upt.lp.perdidosachados.service.LocalService;
import com.upt.lp.perdidosachados.service.LocalService.LevantamentoResumo;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.upt.lp.perdidosachados.dto.ReclamacaoDTO;
import com.upt.lp.perdidosachados.entity.Reclamacao;
import com.upt.lp.perdidosachados.mapper.ReclamacaoMapper;
import com.upt.lp.perdidosachados.service.ReclamacaoService;

/**
 * pedidos http relativos a reclamacao
 */
@RestController
@RequestMapping("/api/reclamacoes")
public class ReclamacaoController {

    private final ReclamacaoService reclamacaoService;
    private final LocalService localService;
    private final ReclamacaoMapper reclamacaoMapper;

    /**
     * cria reclamacao controller
     *
     * @param reclamacaoService servico de reclamacao
     * @param reclamacaoMapper conversor de reclamacao
     * @param localService servico de local
     */
    public ReclamacaoController(ReclamacaoService reclamacaoService, ReclamacaoMapper reclamacaoMapper, LocalService localService) {
        this.reclamacaoService = reclamacaoService;
        this.reclamacaoMapper = reclamacaoMapper;
        this.localService = localService;
    }

    /**
     * listar todas
     *
     * @return resposta http com o resultado da operacao
     */
    @GetMapping
    public ResponseEntity<List<ReclamacaoDTO>> listarTodas() {
        List<ReclamacaoDTO> lista = reclamacaoService.listarTodas()
                .stream()
                .map(reclamacaoMapper::toDTO)
                .toList();
        return ResponseEntity.ok(lista);
    }

    /**
     * buscar por id
     *
     * @param id identificador do registo
     * @return resposta http com o resultado da operacao
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReclamacaoDTO> buscarPorId(@PathVariable Long id) {
        return reclamacaoService.buscarPorId(id)
                .map(reclamacaoMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * criar reclamacao
     *
     * @param dto dados recebidos para a operacao
     * @return resposta http com o resultado da operacao
     */
    @PostMapping
    public ResponseEntity<?> criarReclamacao(@RequestBody ReclamacaoDTO dto) {
        try {
            Reclamacao entidade = reclamacaoMapper.toEntity(dto);
            Reclamacao criada = reclamacaoService.criarReclamacao(entidade, dto.getObjetoId(), dto.getUtilizadorId());
            return ResponseEntity.status(HttpStatus.CREATED).body(reclamacaoMapper.toDTO(criada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * atualizar reclamacao
     *
     * @param id identificador do registo
     * @param dto dados recebidos para a operacao
     * @return resposta http com o resultado da operacao
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarReclamacao(@PathVariable Long id, @RequestBody ReclamacaoDTO dto) {
        try {
            Reclamacao dadosAtualizados = reclamacaoMapper.toEntity(dto);
            Reclamacao atualizada = reclamacaoService.atualizarReclamacao(id, dadosAtualizados);
            return ResponseEntity.ok(reclamacaoMapper.toDTO(atualizada));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * eliminar reclamacao
     *
     * @param id identificador do registo
     * @return resposta http com o resultado da operacao
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarReclamacao(@PathVariable Long id) {
        try {
            reclamacaoService.eliminarReclamacao(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * listar reclamacoes ativas
     *
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping("/pendentes")
    @Operation(summary = "Listar reclamações ativas")
    public List<ReclamacaoDTO> listarPendentes() {
        return reclamacaoService.listarPendentes().stream().map(reclamacaoMapper::toDTO).toList();
    }

    /**
     * listar reclamacoes ativas do local do funcionario
     *
     * @param funcionarioId identificador de funcionario
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping("/funcionario/{funcionarioId}")
    @Operation(summary = "Listar reclamações ativas do local do funcionário")
    public List<ReclamacaoDTO> listarReclamacoesPendentes(@PathVariable("funcionarioId") Long funcionarioId) {
        return reclamacaoService.listarReclamacoesPendentes(funcionarioId).stream()
                .map(reclamacaoMapper::toDTO).toList();
    }

    /**
     * escolher levantamento presencial
     *
     * @param id identificador do registo
     * @param utilizadorId identificador de utilizador
     * @param localId identificador de local
     * @return resultado da operacao em levantamento resumo
     */
    @PostMapping("/{id}/levantamento/presencial")
    @Operation(summary = "Escolher levantamento presencial")
    public LevantamentoResumo escolherLevantamentoPresencial(@PathVariable("id") Long id,
            @RequestParam("utilizadorId") Long utilizadorId, @RequestParam("localId") Long localId) {
        return localService.escolherLevantamentoPresencial(id, utilizadorId, localId);
    }

    /**
     * escolher levantamento locky e reservar um cacifo livre
     *
     * @param id identificador do registo
     * @param utilizadorId identificador de utilizador
     * @param pontoId identificador de ponto
     * @return resultado da operacao em levantamento resumo
     */
    @PostMapping("/{id}/levantamento/locky")
    @Operation(summary = "Escolher levantamento Locky e reservar um cacifo livre")
    public LevantamentoResumo escolherLevantamentoLocky(@PathVariable("id") Long id,
            @RequestParam("utilizadorId") Long utilizadorId, @RequestParam("pontoId") Long pontoId) {
        return localService.escolherLevantamentoLocky(id, utilizadorId, pontoId);
    }

    /**
     * consultar estado do levantamento
     *
     * @param id identificador do registo
     * @param utilizadorId identificador de utilizador
     * @return resultado da operacao em levantamento resumo
     */
    @GetMapping("/{id}/levantamento")
    @Operation(summary = "Consultar estado do levantamento")
    public LevantamentoResumo consultarMeuLevantamento(@PathVariable("id") Long id,
            @RequestParam("utilizadorId") Long utilizadorId) {
        return localService.consultarMeuLevantamento(id, utilizadorId);
    }
}