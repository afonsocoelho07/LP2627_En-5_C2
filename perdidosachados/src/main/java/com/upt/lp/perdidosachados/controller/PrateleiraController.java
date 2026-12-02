package com.upt.lp.perdidosachados.controller;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.upt.lp.perdidosachados.dto.PrateleiraDTO;
import com.upt.lp.perdidosachados.entity.Prateleira;
import com.upt.lp.perdidosachados.mapper.PrateleiraMapper;
import com.upt.lp.perdidosachados.service.PrateleiraService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

/**
 * pedidos http relativos a prateleira
 */
@RestController
@RequestMapping("/api/prateleiras")
public class PrateleiraController {

	private final PrateleiraService prateleiraService;
	
	/**
	 * cria prateleira controller
	 *
	 * @param prateleiraService servico de prateleira
	 */
	public PrateleiraController(PrateleiraService prateleiraService) {
		this.prateleiraService = prateleiraService;
	}
	
	/**
	 * criar uma prateleira
	 *
	 * @param dto dados recebidos para a operacao
	 * @return resposta http com o resultado da operacao
	 */
	@Operation(
			summary = "Criar uma prateleira",
			description = "Cria uma prateleira num armazém existente. O pedido tem de indicar o código, a lotação (superior a zero) e o id do armazém em armazemId."
	)

    @ApiResponses({
      @ApiResponse(
        responseCode = "201",
        description = "Prateleira criada com sucesso",
        headers = @Header(
            name = "Location",
            description = "URI da prateleira criada",
            schema = @Schema(type = "string")
        ),
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(implementation = PrateleiraDTO.class)
        )
      ),
      @ApiResponse(
        responseCode = "400",
        description = "Falta um campo obrigatório ou a lotação não é superior a zero",
        content = @Content(
            mediaType = "application/json",
            schema = @Schema(type = "object")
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
	@PostMapping
	public ResponseEntity<PrateleiraDTO> criar(
								@RequestBody PrateleiraDTO dto) {
		Prateleira prateleira = prateleiraService.criarPrateleira(dto);
		
		URI location = URI.create("/api/prateleiras/" + prateleira.getId());
		
		return ResponseEntity.created(location).body(PrateleiraMapper.toDTO(prateleira));
	}
	
	/**
	 * listar todas as prateleiras
	 *
	 * @return lista dos registos que correspondem a operacao
	 */
	@Operation(
		    summary = "Listar todas as prateleiras",
		    description = "Devolve todas as prateleiras registadas, com o código, a lotação e o id do armazém a que pertencem."
		)
		@ApiResponses({
		    @ApiResponse(
		        responseCode = "200",
		        description = "Lista de prateleiras (pode estar vazia)",
		        content = @Content(
		            mediaType = "application/json",
		            array = @ArraySchema(
		                schema = @Schema(implementation = PrateleiraDTO.class)
		            )
		        )
		    )
    })
	@GetMapping
	public List<PrateleiraDTO> listar() {
		List<Prateleira> prateleiras = prateleiraService.listarPrateleiras();
		List<PrateleiraDTO> lista = new ArrayList<>();
		
		for (Prateleira p : prateleiras) {
			lista.add(PrateleiraMapper.toDTO(p));
		}
		
		return lista;
	}
	
	/**
	 * consultar uma prateleira por id
	 *
	 * @param id identificador do registo
	 * @return identificador de by
	 */
	@Operation(
		    summary = "Consultar uma prateleira por id",
		    description = "Devolve os dados de uma prateleira a partir do seu identificador."
		)
		@ApiResponses({
		    @ApiResponse(
		        responseCode = "200",
		        description = "Prateleira encontrada",
		        content = @Content(
		            mediaType = "application/json",
		            schema = @Schema(implementation = PrateleiraDTO.class)
		        )
		    ),
		    @ApiResponse(
		        responseCode = "404",
		        description = "Prateleira não encontrada",
		        content = @Content(
		            mediaType = "application/json",
		            schema = @Schema(type = "object")
		        )
		    )
	})
	@GetMapping("/{id}")
	public PrateleiraDTO getById(@PathVariable("id") Long id) {
		Prateleira p = prateleiraService.getPrateleira(id);
		
		return PrateleiraMapper.toDTO(p);
	}
	
    /**
     * eliminar uma prateleira
     *
     * @param id identificador do registo
     * @param funcionarioId identificador de funcionario
     * @return resposta http com o resultado da operacao
     */
    @Operation(
            summary = "Eliminar uma prateleira",
            description = "O funcionário elimina uma prateleira vazia do seu local de trabalho. Se a prateleira tiver objetos associados, a eliminação é recusada."
        )
        @ApiResponses({
            @ApiResponse(
                responseCode = "204",
                description = "Prateleira eliminada com sucesso"
            ),
            @ApiResponse(
                responseCode = "403",
                description = "Utilizador sem permissão: não é funcionário ou a prateleira pertence a outro local",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(type = "object")
                )
            ),
            @ApiResponse(
                responseCode = "404",
                description = "Prateleira ou funcionário não encontrado",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(type = "object")
                )
            ),
            @ApiResponse(
                responseCode = "409",
                description = "A prateleira não está vazia ou o funcionário não tem local de trabalho",
                content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(type = "object")
                )
            )
        })
        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminar(
                @PathVariable("id") Long id,
                @RequestParam("funcionarioId") Long funcionarioId) {

            prateleiraService.eliminarPrateleira(id, funcionarioId);

            return ResponseEntity.noContent().build();
        }
}

