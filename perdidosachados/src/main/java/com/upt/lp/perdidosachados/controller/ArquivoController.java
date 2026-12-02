package com.upt.lp.perdidosachados.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.upt.lp.perdidosachados.dto.ObjetoDTO;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.mapper.ObjetoMapper;
import com.upt.lp.perdidosachados.service.ArquivoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/**
 * pedidos http relativos a arquivo
 */
@RestController
@RequestMapping("/api/arquivo")
public class ArquivoController {
	
	private final ArquivoService arquivoService;
	
	/**
	 * cria arquivo controller
	 *
	 * @param arquivoService servico de arquivo
	 */
	public ArquivoController(ArquivoService arquivoService) {
		this.arquivoService = arquivoService;
	}
	
	/**
	 * consultar o historico de arquivo
	 *
	 * @param utilizadorId identificador de utilizador
	 * @return lista dos registos que correspondem a operacao
	 */
	@Operation(
		    summary = "Consultar o histórico de arquivo",
		    description = "O administrador consulta, em modo de leitura, os processos arquivados. Devolve os objetos com o estado Arquivado."
		)
		@ApiResponses({
		    @ApiResponse(
		        responseCode = "200",
		        description = "Histórico obtido com sucesso",
		        content = @Content(
		            mediaType = "application/json",
		            array = @ArraySchema(
		                schema = @Schema(implementation = ObjetoDTO.class)
		            )
		        )
		    ),
		    @ApiResponse(
		        responseCode = "403",
		        description = "O utilizador não é administrador",
		        content = @Content(
		            mediaType = "application/json",
		            schema = @Schema(type = "object")
		        )
		    ),
		    @ApiResponse(
		        responseCode = "404",
		        description = "Utilizador não encontrado",
		        content = @Content(
		            mediaType = "application/json",
		            schema = @Schema(type = "object")
		        )
		    )
		})
		@GetMapping
		public List<ObjetoDTO> consultarHistorico(
				@RequestParam("utilizadorId") Long utilizadorId) {
		List<Objeto> objetos = arquivoService.consultarHistorico(utilizadorId);
		List<ObjetoDTO> lista = new ArrayList<>();
		
		for (Objeto o : objetos) {
			lista.add(ObjetoMapper.toDTO(o));
		}
		
		return lista;
	}
}
