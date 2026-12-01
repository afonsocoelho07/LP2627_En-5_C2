package com.upt.lp.perdidosachados.controller;

import com.upt.lp.perdidosachados.dto.ObjetoDTO;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.mapper.ObjetoMapper;
import com.upt.lp.perdidosachados.service.ObjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.headers.Header;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.ArrayList;
import java.net.URI;

/**
 * disponibiliza os endpoints da api relacionados com os objetos
 */
@RestController
@RequestMapping("/api/objetos")
public class ObjetoController {

    /** servico responsavel pelas regras de negocio dos objetos */
    private final ObjetoService objetoService;

    /**
     * construtor do controller dos objetos
     *
     * @param objetoService servico dos objetos
     */
    public ObjetoController(ObjetoService objetoService) {
        this.objetoService = objetoService;
    }

    /**
     * devolve todos os objetos registados
     *
     * @return lista de objetos em formato dto
     */
    @Operation(
        summary = "Listar todos os objetos",
        description = "Devolve todos os objetos registados no sistema."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Lista de objetos obtida com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(
                    schema = @Schema(implementation = ObjetoDTO.class)
                )
            )
        )
    })
    @GetMapping
    public List<ObjetoDTO> getAll() {

        // obtem todos os objetos
        List<Objeto> objetos = objetoService.getAllObjetos();

        // cria uma lista de dto
        List<ObjetoDTO> lista = new ArrayList<>();

        // converte cada objeto num dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }

    /**
     * consulta um objeto pelo identificador
     *
     * @param id identificador do objeto
     * @return objeto em formato dto
     */
    @Operation(
        summary = "Consultar um objeto pelo ID",
        description = "Devolve os dados de um objeto através do seu identificador."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Objeto encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Objeto não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @GetMapping("/{id}")
    public ObjetoDTO getById(@PathVariable("id") Long id) {

        // procura o objeto pelo identificador
        Objeto objeto = objetoService.getObjeto(id);

        // devolve o objeto convertido num dto
        return ObjetoMapper.toDTO(objeto);
    }

    /**
     * regista um novo objeto perdido
     *
     * @param dto dados do objeto perdido
     * @return resposta com o objeto criado
     */
    @Operation(
        summary = "Registar um objeto perdido",
        description = "Regista um objeto perdido associado a um utilizador existente, permitindo indicar opcionalmente o local da perda."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Objeto registado com sucesso",
            headers = @Header(
                name = "Location",
                description = "URI do objeto criado",
                schema = @Schema(type = "string")
            ),
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos ou obrigatórios em falta",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Utilizador ou local não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PostMapping
    public ResponseEntity<ObjetoDTO> create(@RequestBody ObjetoDTO dto) {

        // regista o objeto atraves do service
        Objeto objeto = objetoService.createObjeto(dto);

        // cria o endereco do novo objeto
        URI location = URI.create("/api/objetos/" + objeto.getId());

        // devolve a resposta de criacao
        return ResponseEntity.created(location)
            .body(ObjetoMapper.toDTO(objeto));
    }

    /**
     * atualiza os dados de um objeto
     *
     * @param id identificador do objeto
     * @param dto novos dados do objeto
     * @return objeto atualizado em formato dto
     */
    @Operation(
        summary = "Atualizar um objeto",
        description = "Atualiza a data, marca, tipo e cor de um objeto existente."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Objeto atualizado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos ou obrigatórios em falta",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Objeto não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PutMapping("/{id}")
    public ObjetoDTO update(@PathVariable("id") Long id,
                            @RequestBody ObjetoDTO dto) {

        // atualiza os dados do objeto
        Objeto objeto = objetoService.updateObjeto(id, dto);

        return ObjetoMapper.toDTO(objeto);
    }

    /**
     * procura objetos pela marca
     *
     * @param marca marca a procurar
     * @return lista de objetos em formato dto
     */
    @Operation(
        summary = "Pesquisar objetos por marca",
        description = "Devolve os objetos com a marca indicada, ignorando maiúsculas e minúsculas."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pesquisa realizada com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(
                    schema = @Schema(implementation = ObjetoDTO.class)
                )
            )
        )
    })
    @GetMapping("/marca/{marca}")
    public List<ObjetoDTO> getByMarca(@PathVariable("marca") String marca) {

        // procura os objetos pela marca
        List<Objeto> objetos = objetoService.getObjetosByMarca(marca);
        List<ObjetoDTO> lista = new ArrayList<>();

        // converte os objetos encontrados em dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }

    /**
     * procura objetos pelo tipo
     *
     * @param tipo tipo a procurar
     * @return lista de objetos em formato dto
     */
    @Operation(
        summary = "Pesquisar objetos por tipo",
        description = "Devolve os objetos do tipo indicado."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pesquisa realizada com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(
                    schema = @Schema(implementation = ObjetoDTO.class)
                )
            )
        )
    })
    @GetMapping("/tipo/{tipo}")
    public List<ObjetoDTO> getByTipo(@PathVariable("tipo") String tipo) {

        // procura os objetos pelo tipo
        List<Objeto> objetos = objetoService.getObjetosByTipo(tipo);
        List<ObjetoDTO> lista = new ArrayList<>();

        // converte os objetos encontrados em dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }

    /**
     * procura objetos pela cor
     *
     * @param cor cor a procurar
     * @return lista de objetos em formato dto
     */
    @Operation(
        summary = "Pesquisar objetos por cor",
        description = "Devolve os objetos com a cor indicada."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pesquisa realizada com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(
                    schema = @Schema(implementation = ObjetoDTO.class)
                )
            )
        )
    })
    @GetMapping("/cor/{cor}")
    public List<ObjetoDTO> getByCor(@PathVariable("cor") String cor) {

        // procura os objetos pela cor
        List<Objeto> objetos = objetoService.getObjetosByCor(cor);
        List<ObjetoDTO> lista = new ArrayList<>();

        // converte os objetos encontrados em dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }

    /**
     * procura objetos pelo estado
     *
     * @param estado estado a procurar
     * @return lista de objetos em formato dto
     */
    @Operation(
        summary = "Pesquisar objetos por estado",
        description = "Devolve todos os objetos que se encontram no estado indicado."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pesquisa realizada com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(
                    schema = @Schema(implementation = ObjetoDTO.class)
                )
            )
        )
    })
    @GetMapping("/estado/{estado}")
    public List<ObjetoDTO> getByEstado(@PathVariable("estado") String estado) {

        // procura os objetos pelo estado
        List<Objeto> objetos = objetoService.getObjetosByEstado(estado);
        List<ObjetoDTO> lista = new ArrayList<>();

        // converte os objetos encontrados em dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }

    /**
     * associa um objeto perdido a um objeto encontrado
     *
     * @param id1 identificador do objeto perdido
     * @param id2 identificador do objeto encontrado
     * @param funcionarioId identificador do funcionario
     * @return objeto associado em formato dto
     */
    @Operation(
        summary = "Associar dois objetos",
        description = "Associa um objeto perdido a um objeto encontrado, transfere a localização e a prateleira e atualiza os estados dos objetos."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Objetos associados com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Associação ao próprio objeto ou parâmetros inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Funcionário sem permissão para realizar a associação",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Objeto ou funcionário não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Objetos já associados, estados incompatíveis ou funcionário sem local de trabalho",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PostMapping("/{id1}/associacoes/{id2}")
    public ObjetoDTO associar(
            @PathVariable("id1") Long id1,
            @PathVariable("id2") Long id2,
            @RequestParam("funcionarioId") Long funcionarioId) {

        // realiza a associacao atraves do service
        Objeto objeto = objetoService.associarObjetos(
            id1, id2, funcionarioId
        );

        return ObjetoMapper.toDTO(objeto);
    }

    /**
     * remove a associacao entre dois objetos
     *
     * @param id identificador do objeto perdido
     * @param funcionarioId identificador do funcionario
     * @return objeto atualizado em formato dto
     */
    @Operation(
        summary = "Desassociar objetos",
        description = "Funcionário remove a associação a partir do objeto perdido, repõe os estados e devolve a prateleira e o local de recolha ao objeto encontrado."
            + "\nFuncionário tem de pertencer ao local onde o objeto está guardado."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Objetos desassociados com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Utilizador sem permissão: não é funcionário ou o objeto pertence a outro local",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Objeto ou funcionário não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Estado do objeto não permite o arquivo (só processos concluídos) ou funcionário sem local de trabalho",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @DeleteMapping("/{id}/associacoes")
    public ObjetoDTO desassociar(
            @PathVariable("id") Long id,
            @RequestParam("funcionarioId") Long funcionarioId) {

        // remove a associacao atraves do service
        Objeto objeto = objetoService.desassociarObjetos(id, funcionarioId);

        return ObjetoMapper.toDTO(objeto);
    }

    /**
     * arquiva um objeto cujo processo foi concluido
     *
     * @param id identificador do objeto
     * @param funcionarioId identificador do funcionario
     * @return objeto arquivado em formato dto
     */
    @Operation(
        summary = "Arquivar um objeto",
        description = "O funcionário arquiva o processo de um objeto cuja devolução foi concluída, alterando o estado para Arquivado e mantendo o registo na base de dados. O funcionário tem de pertencer ao local onde o objeto está guardado."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Objeto arquivado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Utilizador sem permissão: não é funcionário ou o objeto pertence a outro local",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Objeto ou funcionario não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Estado do objeto não permite o arquivo (só processos concluídos) ou funcionário sem local de trabalho",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PutMapping("/{id}/arquivo")
    public ObjetoDTO arquivar(
            @PathVariable("id") Long id,
            @RequestParam("funcionarioId") Long funcionarioId) {

        // arquiva o objeto atraves do service
        Objeto objeto = objetoService.arquivarObjeto(id, funcionarioId);

        return ObjetoMapper.toDTO(objeto);
    }

    /**
     * regista um objeto encontrado por um funcionario
     *
     * @param dto dados do objeto encontrado
     * @return resposta com o objeto criado
     */
    @Operation(
        summary = "Registar um objeto encontrado",
        description = "Regista um objeto encontrado por um funcionário e atribui automaticamente uma prateleira disponível no seu local de trabalho."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "Objeto encontrado registado com sucesso",
            headers = @Header(
                name = "Location",
                description = "URI do objeto criado",
                schema = @Schema(type = "string")
            ),
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Dados inválidos ou obrigatórios em falta",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "O utilizador não é um funcionário",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Funcionário não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "Armazém cheio ou funcionário sem local de trabalho",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PostMapping("/encontrados")
    public ResponseEntity<ObjetoDTO> registarEncontrado(
            @RequestBody ObjetoDTO dto) {

        // regista o objeto encontrado
        Objeto objeto = objetoService.registarObjetoEncontrado(dto);

        // cria o endereco do objeto registado
        URI location = URI.create("/api/objetos/" + objeto.getId());

        // devolve a resposta de criacao
        return ResponseEntity.created(location)
            .body(ObjetoMapper.toDTO(objeto));
    }

    /**
     * procura objetos atraves de uma palavra
     *
     * @param palavra palavra a procurar
     * @return lista de objetos em formato dto
     */
    @Operation(
        summary = "Pesquisar objetos por palavra-chave",
        description = "Pesquisa objetos cuja marca ou tipo contém a palavra indicada."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Pesquisa realizada com sucesso",
            content = @Content(
                mediaType = "application/json",
                array = @ArraySchema(
                    schema = @Schema(implementation = ObjetoDTO.class)
                )
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Palavra-chave vazia ou não indicada",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @GetMapping("/pesquisa")
    public List<ObjetoDTO> pesquisarPalavraChave(
            @RequestParam("palavra") String palavra) {

        // procura os objetos atraves da palavra indicada
        List<Objeto> objetos =
            objetoService.pesquisarPalavraChave(palavra);

        List<ObjetoDTO> lista = new ArrayList<>();

        // converte os objetos encontrados em dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }

    /**
     * verifica os objetos que ultrapassaram o prazo de armazenamento
     *
     * @return numero de objetos expirados
     */
    @Operation(
        summary = "Verificar objetos expirados",
        description = "Identifica objetos em armazém que ultrapassaram os 30 dias completos, liberta as respetivas prateleiras e altera o seu estado para Expirado (No Armazém)."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Verificação realizada com sucesso. Devolve o número de objetos expirados.",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(
                    type = "integer",
                    format = "int32"
                )
            )
        )
    })
    @PostMapping("/expiracoes")
    public int verificarExpirados() {

        // executa a verificacao dos objetos expirados
        return objetoService.verificarObjetosExpirados();
    }

    /**
     * altera o estado de um objeto para doado ou eliminado
     *
     * @param id identificador do objeto
     * @param funcionarioId identificador do funcionario
     * @return objeto atualizado em formato dto
     */
    @Operation(
        summary = "Doar ou eliminar um objeto",
        description = "Altera o estado de um objeto em armazém ou expirado para Doado/Eliminado, mantendo o seu histórico."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Objeto doado ou eliminado com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ObjetoDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Identificador do funcionário em falta ou parâmetros inválidos",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "403",
            description = "O utilizador não é um funcionário",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Objeto ou funcionário não encontrado",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        ),
        @ApiResponse(
            responseCode = "409",
            description = "O estado do objeto não permite a doação ou eliminação",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "object")
            )
        )
    })
    @PutMapping("/{id}/destino-final")
    public ObjetoDTO doarOuEliminar(
            @PathVariable("id") Long id,
            @RequestParam("funcionarioId") Long funcionarioId) {

        // executa a doacao ou eliminacao do objeto
        Objeto objeto = objetoService.doarOuEliminarObjeto(
            id, funcionarioId
        );

        return ObjetoMapper.toDTO(objeto);
    }

    /**
     * calcula a percentagem de objetos concluidos ou arquivados
     *
     * @return percentagem calculada
     */
    @Operation(
        summary = "Calcular estatísticas de entregas",
        description = "Calcula a percentagem de objetos devolvidos ou arquivados relativamente ao total de objetos registados."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Percentagem calculada com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(type = "number", format = "double")
            )
        )
    })
    @GetMapping("/estatisticas/entregas")
    public double calcularEstatisticaEntregas() {

        // devolve a percentagem calculada pelo service
        return objetoService.calcularEstatisticaEntregas();
    }

    /**
     * devolve todos os objetos disponiveis
     *
     * @return lista de objetos disponiveis em formato dto
     */
    @Operation(
        summary = "Listar objetos disponíveis",
        description = "Devolve os objetos em armazém ou a aguardar armazém."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Lista de objetos disponíveis obtida com sucesso"
    )
    @GetMapping("/disponiveis")
    public List<ObjetoDTO> getDisponiveis() {

        // obtem os objetos disponiveis
        List<Objeto> objetos = objetoService.getObjetosDisponiveis();
        List<ObjetoDTO> lista = new ArrayList<>();

        // converte os objetos em dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }

    /**
     * devolve os objetos de um determinado utilizador
     *
     * @param utilizadorId identificador do utilizador
     * @return lista de objetos do utilizador em formato dto
     */
    @Operation(
        summary = "Listar objetos de um utilizador",
        description = "Devolve os objetos registados como perdidos por determinado utilizador."
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Objetos encontrados com sucesso"
        ),
        @ApiResponse(
            responseCode = "404", 
            description = "Utilizador não encontrado"
        )
    })
    @GetMapping("/utilizador/{utilizadorId}")
    public List<ObjetoDTO> getByUtilizador(
            @PathVariable("utilizadorId") Long utilizadorId) {

        // obtem os objetos do utilizador
        List<Objeto> objetos =
            objetoService.getObjetosByUtilizador(utilizadorId);

        List<ObjetoDTO> lista = new ArrayList<>();

        // converte os objetos em dto
        for (Objeto objeto : objetos) {
            lista.add(ObjetoMapper.toDTO(objeto));
        }

        return lista;
    }
}