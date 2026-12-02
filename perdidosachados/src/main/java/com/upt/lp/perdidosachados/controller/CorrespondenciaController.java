package com.upt.lp.perdidosachados.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import com.upt.lp.perdidosachados.dto.CorrespondenciaDTO;
import com.upt.lp.perdidosachados.dto.ObjetoDTO;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.mapper.ObjetoMapper;
import com.upt.lp.perdidosachados.service.CorrespondenciaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/**
 * pedidos http relativos a correspondencia
 */
@RestController
@RequestMapping("/api/correspondencias")
public class CorrespondenciaController {
	
	private final CorrespondenciaService correspondenciaService;
	
	/**
	 * cria correspondencia controller
	 *
	 * @param correspondenciaService servico de correspondencia
	 */
	public CorrespondenciaController(CorrespondenciaService correspondenciaService) {
		this.correspondenciaService = correspondenciaService;
	}
	
	/**
	 * verificar correspondencia entre objeto perdido e achado
	 *
	 * @param dto dados recebidos para a operacao
	 * @return lista dos registos que correspondem a operacao
	 */
	@Operation(
		    summary = "Verificar correspondência entre objeto perdido e achado",
		    description = "O utilizador preenche o formulário com marca, cor, tipo e edifício (todos obrigatórios). Devolve os objetos encontrados, em armazém, que coincidem com os dados indicados. Se não houver nenhum, devolve uma lista vazia."
		)
		@ApiResponses({
		    @ApiResponse(
		        responseCode = "200",
		        description = "Pesquisa efetuada com sucesso (a lista pode estar vazia)",
		        content = @Content(
		            mediaType = "application/json",
		            array = @ArraySchema(
		                schema = @Schema(implementation = ObjetoDTO.class)
		            )
		        )
		    ),
		    @ApiResponse(
		        responseCode = "400",
		        description = "Falta algum campo obrigatório do formulário",
		        content = @Content(
		            mediaType = "application/json",
		            schema = @Schema(type = "object")
		        )
		    ),
		    @ApiResponse(
		        responseCode = "404",
		        description = "Edifício não encontrado",
		        content = @Content(
		            mediaType = "application/json",
		            schema = @Schema(type = "object")
		        )
		    )
		})
	
	@PostMapping
	public List<ObjetoDTO> verificarCorrespondencia(
			@RequestBody CorrespondenciaDTO dto) {
		List<Objeto> objetos = correspondenciaService.verificarCorrespondencia(dto);
		List<ObjetoDTO> lista = new ArrayList<>();
		
		for (Objeto o : objetos) {
			lista.add(ObjetoMapper.toDTO(o));
		}
		
		return lista;
	}
}
