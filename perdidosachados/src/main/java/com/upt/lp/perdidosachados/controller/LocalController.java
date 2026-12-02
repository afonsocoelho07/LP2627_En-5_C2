package com.upt.lp.perdidosachados.controller;

import com.upt.lp.perdidosachados.service.LocalService.PontoResumo;
import com.upt.lp.perdidosachados.service.LocalService.CacifoDetalhe;
import com.upt.lp.perdidosachados.service.LocalService.LocalDetalhe;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.service.LocalService;


/**
 * Expõe operações REST de locais e do fluxo de levantamento em cacifos.
 */
@RestController
@RequestMapping("/api/locais")
public class LocalController {

    private final LocalService localService;

    /**
     * cria local controller
     *
     * @param localService servico de local
     */
    public LocalController(LocalService localService) {
        this.localService = localService;
    }

    /**
     * Lista os locais registados.
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping
    @Operation(summary = "Listar locais")
    public List<LocalResumo> listarLocais() {
        return localService.listarLocais().stream()
                .map(this::paraResumo)
                .toList();
    }

    /**
     * Cria um local com os dados do pedido.
     * @param pedido dados enviados no pedido
     * @return resultado da operacao em local resumo
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar local")
    public LocalResumo criarLocal(@RequestBody CriarLocalPedido pedido) {
        Local local = localService.criarLocal(
                pedido.nomeEdificio(),
                pedido.descricaoLocal(),
                pedido.horaInicio(),
                pedido.horaFim());

        return paraResumo(local);
    }

    private LocalResumo paraResumo(Local local) {
        return new LocalResumo(
                local.getId(),
                local.getNomeEdificio(),
                local.getDescricaoLocal(),
                local.getHoraInicio(),
                local.getHoraFim());
    }
    
    /**
     * Lista os cacifos livres de um local e devolve os respetivos identificadores.
     * @param id identificador do registo
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping("/{id}/cacifos-disponiveis")
    @Operation(summary = "Listar cacifos disponíveis")
    public List<CacifoResumo> listarCacifosDisponiveis(@PathVariable("id") Long id) {
        return localService.listarCacifosDisponiveis(id).stream()
                .map(cacifo -> new CacifoResumo(
                        cacifo.getId(),
                        cacifo.getCodigoCacifo()))
                .toList();
    }
    
    /**
     * Reserva um cacifo para a reclamação indicada.
     * @param cacifoId identificador de cacifo
     * @param localId identificador de local
     * @param reclamacaoId identificador de reclamacao
     * @param utilizadorId identificador de utilizador
     */
    @PostMapping("/{localId}/cacifos/{cacifoId}/reserva")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Reservar cacifo específico")
    public void reservarCacifo(
            @PathVariable("localId") Long localId,
            @PathVariable("cacifoId") Long cacifoId,
            @RequestParam("reclamacaoId") Long reclamacaoId,
            @RequestParam("utilizadorId") Long utilizadorId) {
        localService.reservarCacifo(localId, cacifoId, reclamacaoId, utilizadorId);
    }
    
    /**
     * Confirma o depósito através de um funcionário do local.
     * @param cacifoId identificador de cacifo
     * @param funcionarioId identificador de funcionario
     */
    @PostMapping("/cacifos/{cacifoId}/deposito")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Confirmar depósito e enviar código por email")
    public void confirmarDeposito(
            @PathVariable("cacifoId") Long cacifoId,
            @RequestParam("funcionarioId") Long funcionarioId) {
        localService.confirmarDeposito(cacifoId, funcionarioId);
    }

    /**
     * Autoriza a abertura mediante um código de levantamento válido e dentro do prazo.
     * @param cacifoId identificador de cacifo
     * @param pedido dados enviados no pedido
     */
    @PostMapping("/cacifos/{cacifoId}/abertura")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Abrir cacifo com código")
    public void abrirCacifo(
            @PathVariable("cacifoId") Long cacifoId,
            @RequestBody AbrirCacifoPedido pedido) {

        if (!localService.abrirCacifo(cacifoId, pedido.codigo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Abertura recusada");
        }
    }

    /**
     * representa abrir cacifo pedido
     *
     * @param codigo codigo de acesso ao cacifo
     */
    public record AbrirCacifoPedido(String codigo) {
    }
    
    /**
     * representa cacifo resumo
     *
     * @param id identificador do registo
     * @param codigoCacifo codigo cacifo
     */
    public record CacifoResumo(Long id, String codigoCacifo) {
    }

    /**
     * representa criar local pedido
     *
     * @param nomeEdificio nome edificio
     * @param descricaoLocal descricao local
     * @param horaInicio hora inicio
     * @param horaFim hora fim
     */
    public record CriarLocalPedido(
            String nomeEdificio,
            String descricaoLocal,
            String horaInicio,
            String horaFim) {
    }

    /**
     * representa local resumo
     *
     * @param id identificador do registo
     * @param nomeEdificio nome edificio
     * @param descricaoLocal descricao local
     * @param horaInicio hora inicio
     * @param horaFim hora fim
     */
    public record LocalResumo(
            Long id,
            String nomeEdificio,
            String descricaoLocal,
            String horaInicio,
            String horaFim) {
    }

    /**
     * criar ponto locky com cacifos
     *
     * @param administradorId identificador de administrador
     * @param pedido dados enviados no pedido
     * @return resultado da operacao em ponto resumo
     */
    @PostMapping("/pontos-locky")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar ponto Locky com cacifos")
    public PontoResumo adicionarPontoLocky(@RequestParam("administradorId") Long administradorId,
            @RequestBody CriarPontoPedido pedido) {
        return localService.adicionarPontoLocky(pedido.nome(), pedido.descricao(),
                pedido.localId(), pedido.quantidade(), administradorId);
    }

    /**
     * listar pontos locky
     *
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping("/pontos-locky")
    @Operation(summary = "Listar pontos Locky")
    public List<PontoResumo> listarPontosLocky() {
        return localService.listarPontosLocky();
    }

    /**
     * adicionar cacifo a um ponto locky
     *
     * @param pontoId identificador de ponto
     * @param administradorId identificador de administrador
     * @param pedido dados enviados no pedido
     * @return resultado da operacao em cacifo detalhe
     */
    @PostMapping("/pontos-locky/{pontoId}/cacifos")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Adicionar cacifo a um ponto Locky")
    public CacifoDetalhe adicionarCacifoAoPonto(@PathVariable("pontoId") Long pontoId,
            @RequestParam("administradorId") Long administradorId, @RequestBody CriarCacifoPedido pedido) {
        return localService.adicionarCacifoAoPonto(pontoId, pedido.codigoCacifo(), administradorId);
    }

    /**
     * listar cacifos de um ponto
     *
     * @param pontoId identificador de ponto
     * @param administradorId identificador de administrador
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping("/pontos-locky/{pontoId}/cacifos")
    @Operation(summary = "Listar cacifos de um ponto")
    public List<CacifoDetalhe> listarCacifosPonto(@PathVariable("pontoId") Long pontoId,
            @RequestParam("administradorId") Long administradorId) {
        return localService.listarCacifosPonto(pontoId, administradorId);
    }

    /**
     * listar cacifos reservados do local do funcionario
     *
     * @param funcionarioId identificador de funcionario
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping("/cacifos/por-preparar")
    @Operation(summary = "Listar cacifos reservados do local do funcionário")
    public List<CacifoDetalhe> listarLockysPorPreparar(@RequestParam("funcionarioId") Long funcionarioId) {
        return localService.listarLockysPorPreparar(funcionarioId);
    }

    /**
     * listar locais funcionarios armazens e prateleiras
     *
     * @return lista dos registos que correspondem a operacao
     */
    @GetMapping("/detalhes")
    @Operation(summary = "Listar locais, funcionários, armazéns e prateleiras")
    public List<LocalDetalhe> listarLocaisComDetalhes() {
        return localService.listarLocaisComDetalhes();
    }

    /**
     * desbloquear cacifo
     *
     * @param cacifoId identificador de cacifo
     * @param administradorId identificador de administrador
     */
    @PostMapping("/cacifos/{cacifoId}/desbloqueio")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desbloquear cacifo")
    public void desbloquearCacifo(@PathVariable("cacifoId") Long cacifoId,
            @RequestParam("administradorId") Long administradorId) {
        localService.desbloquearCacifo(cacifoId, administradorId);
    }

    /**
     * confirmar recolha do objeto
     *
     * @param cacifoId identificador de cacifo
     * @param utilizadorId identificador de utilizador
     */
    @PostMapping("/cacifos/{cacifoId}/recolha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Confirmar recolha do objeto")
    public void confirmarRecolha(@PathVariable("cacifoId") Long cacifoId,
            @RequestParam("utilizadorId") Long utilizadorId) {
        localService.confirmarRecolha(cacifoId, utilizadorId);
    }

    /**
     * representa criar ponto pedido
     *
     * @param nome nome
     * @param descricao descricao
     * @param localId identificador de local
     * @param quantidade numero de cacifos a criar
     */
    public record CriarPontoPedido(String nome, String descricao, Long localId, int quantidade) { }
    /**
     * representa criar cacifo pedido
     *
     * @param codigoCacifo codigo cacifo
     */
    public record CriarCacifoPedido(String codigoCacifo) { }
}