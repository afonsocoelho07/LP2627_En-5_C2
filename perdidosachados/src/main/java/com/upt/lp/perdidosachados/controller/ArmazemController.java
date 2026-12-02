package com.upt.lp.perdidosachados.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.upt.lp.perdidosachados.dto.ArmazemDTO;
import com.upt.lp.perdidosachados.entity.Armazem;
import com.upt.lp.perdidosachados.mapper.ArmazemMapper;
import com.upt.lp.perdidosachados.service.ArmazemService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


/**
 * pedidos http relativos a armazem
 */
@RestController
@RequestMapping("/api/armazens")
public class ArmazemController {

    private final ArmazemService armazemService;

    /**
     * cria armazem controller
     *
     * @param armazemService servico de armazem
     */
    public ArmazemController(ArmazemService armazemService) {
        this.armazemService = armazemService;
    }

    /**
     * criar um armazem
     *
     * @param dto dados recebidos para a operacao
     * @return resultado da operacao em armazem dto
     */
    @Operation(
        summary = "Criar um armazém",
        description = "Cria um novo armazém associado a um local."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Armazém criado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ArmazemDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Local não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArmazemDTO criarArmazem(@RequestBody ArmazemDTO dto) {
        Armazem armazem = armazemService.criarArmazem(dto);
        return ArmazemMapper.toDTO(armazem);
    }

    /**
     * listar armazens
     *
     * @return lista dos registos que correspondem a operacao
     */
    @Operation(
        summary = "Listar armazéns",
        description = "Devolve a lista de todos os armazéns existentes."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Lista de armazéns obtida com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(
                    schema = @Schema(implementation = ArmazemDTO.class)
                )
            )
        )
    })
    @GetMapping
    public List<ArmazemDTO> listarArmazens() {
        List<Armazem> armazens = armazemService.listarArmazens();
        List<ArmazemDTO> lista = new ArrayList<>();

        for (Armazem a : armazens) {
            lista.add(ArmazemMapper.toDTO(a));
        }

        return lista;
    }

    /**
     * consultar um armazem
     *
     * @param id identificador do registo
     * @return armazem
     */
    @Operation(
        summary = "Consultar um armazém",
        description = "Devolve os dados de um armazém através do seu identificador."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Armazém encontrado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ArmazemDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Armazém não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @GetMapping("/{id}")
    public ArmazemDTO getArmazem(@PathVariable Long id) {
        Armazem armazem = armazemService.getArmazem(id);
        return ArmazemMapper.toDTO(armazem);
    }

    /**
     * atualizar um armazem
     *
     * @param id identificador do registo
     * @param dto dados recebidos para a operacao
     * @return resultado da operacao em armazem dto
     */
    @Operation(
        summary = "Atualizar um armazém",
        description = "Atualiza o nome e o local de um armazém existente."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Armazém atualizado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ArmazemDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Armazém ou local não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PutMapping("/{id}")
    public ArmazemDTO atualizarArmazem(
            @PathVariable Long id,
            @RequestBody ArmazemDTO dto) {
        Armazem armazem = armazemService.atualizarArmazem(id, dto);
        return ArmazemMapper.toDTO(armazem);
    }

    /**
     * eliminar um armazem
     *
     * @param id identificador do registo
     */
    @Operation(
        summary = "Eliminar um armazém",
        description = "Elimina um armazém e as respetivas prateleiras "
                + "em cascata, desde que nenhuma contenha objetos."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Armazém eliminado com sucesso"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Armazém não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Uma ou mais prateleiras contêm objetos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarArmazem(@PathVariable Long id) {

        armazemService.eliminarArmazem(id);
    }
}






