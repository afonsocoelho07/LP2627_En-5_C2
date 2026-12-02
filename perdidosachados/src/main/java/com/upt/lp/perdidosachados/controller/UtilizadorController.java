package com.upt.lp.perdidosachados.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.upt.lp.perdidosachados.dto.UtilizadorDTO;
import com.upt.lp.perdidosachados.service.UtilizadorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * controlador rest que expoe os endpoints da api para gerir os utilizadores
 */
@RestController
@RequestMapping("/api/utilizadores")
@Tag(name = "Utilizadores", description = "Operacoes de gestao de contas de utilizadores")
public class UtilizadorController {

    /** servico com a logica de negocio dos utilizadores */
    private final UtilizadorService utilizadorService;

    /**
     * construtor com injecao do servico de utilizadores
     * @param utilizadorService servico de utilizadores
     */
    public UtilizadorController(UtilizadorService utilizadorService) {
        this.utilizadorService = utilizadorService;
    }

    /**
     * devolve a lista completa de utilizadores registados
     * @return resposta http com a lista de utilizadores em dto
     */
    @GetMapping
    @Operation(summary = "Listar todos os utilizadores", description = "Devolve todos os utilizadores registados no sistema")
    @ApiResponse(responseCode = "200", description = "Lista de utilizadores devolvida com sucesso")
    public ResponseEntity<List<UtilizadorDTO>> listarTodos() {
        return ResponseEntity.ok(utilizadorService.listarTodos());
    }

    /**
     * procura um utilizador especifico pelo seu id
     * @param id o identificador do utilizador
     * @return resposta http com os dados do utilizador encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obter utilizador por ID", description = "Procura e devolve um utilizador especifico atraves do seu identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Utilizador encontrado"),
        @ApiResponse(responseCode = "404", description = "Utilizador nao encontrado")
    })
    public ResponseEntity<UtilizadorDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(utilizadorService.buscarPorId(id));
    }

    /**
     * regista um novo utilizador no sistema
     * @param dto os dados do utilizador enviados no corpo do pedido
     * @return resposta http 201 com o utilizador criado
     */
    @PostMapping
    @Operation(summary = "Criar novo utilizador", description = "Regista uma nova conta de utilizador validando email e contacto unicos")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Utilizador criado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados obrigatorios em falta"),
        @ApiResponse(responseCode = "404", description = "Local de trabalho indicado nao existe"),
        @ApiResponse(responseCode = "409", description = "Email ou contacto ja registado")
    })
    public ResponseEntity<UtilizadorDTO> criar(@RequestBody UtilizadorDTO dto) {
        UtilizadorDTO criado = utilizadorService.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    /**
     * atualiza o local de trabalho associado a um utilizador
     * @param id o identificador do utilizador
     * @param localTrabalhoId o id do novo local de trabalho opcional para remover
     * @return resposta http com o utilizador atualizado
     */
    @PatchMapping("/{id}/local-trabalho")
    @Operation(summary = "Atualizar local de trabalho", description = "Associa ou remove o local de trabalho de um utilizador existente")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Local de trabalho atualizado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Utilizador ou local de trabalho nao encontrado")
    })
    public ResponseEntity<UtilizadorDTO> atualizarLocalTrabalho(
            @PathVariable Long id,
            @RequestParam(required = false) Long localTrabalhoId) {
        return ResponseEntity.ok(utilizadorService.atualizarLocalTrabalho(id, localTrabalhoId));
    }

    /**
     * elimina um utilizador do sistema pelo id
     * @param id o identificador do utilizador a apagar
     * @return resposta http 204 sem conteudo apos eliminar
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar utilizador", description = "Remove permanentemente um utilizador pelo seu identificador")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Utilizador removido com sucesso"),
        @ApiResponse(responseCode = "403", description = "Nao e permitido eliminar administradores"),
        @ApiResponse(responseCode = "404", description = "Utilizador nao encontrado")
    })
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        utilizadorService.remover(id);
        return ResponseEntity.noContent().build();
    }
    /**
     * devolve os utilizadores com o tipo indicado
     * @param tipo tipo
     * @return resposta http com o resultado da operacao
     */
    @GetMapping("/tipo/{tipo}")
    @Operation(summary = "Listar utilizadores por tipo")
    @ApiResponse(responseCode = "200", description = "Lista de utilizadores devolvida com sucesso")
    public ResponseEntity<List<UtilizadorDTO>> listarPorTipo(@PathVariable("tipo") String tipo) {
        return ResponseEntity.ok(utilizadorService.listarPorTipo(tipo));
    }

    /**
     * login por email ou contacto
     *
     * @param pedido dados enviados no pedido
     * @return resposta http com o resultado da operacao
     */
    @PostMapping("/login")
    @Operation(summary = "Login por email ou contacto")
    public ResponseEntity<UtilizadorDTO> fazerLogin(@RequestBody LoginPedido pedido) {
        return ResponseEntity.ok(utilizadorService.fazerLogin(pedido.identificador(), pedido.password()));
    }
    /**
     * representa login pedido
     *
     * @param identificador email ou contacto do utilizador
     * @param password palavra passe do utilizador
     */
    public record LoginPedido(String identificador, String password) { }
}