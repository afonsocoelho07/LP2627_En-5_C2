package com.upt.lp.perdidosachados.controller;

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

    public LocalController(LocalService localService) {
        this.localService = localService;
    }

    /**
     * Lista os locais registados.
     */
    @GetMapping
    public List<LocalResumo> listarLocais() {
        return localService.listarLocais().stream()
                .map(this::paraResumo)
                .toList();
    }

    /**
     * Cria um local com os dados do pedido.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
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
     */
    @GetMapping("/{id}/cacifos-disponiveis")
    public List<CacifoResumo> listarCacifosDisponiveis(@PathVariable("id") Long id) {
        return localService.listarCacifosDisponiveis(id).stream()
                .map(cacifo -> new CacifoResumo(
                        cacifo.getId(),
                        cacifo.getCodigoCacifo()))
                .toList();
    }
    
    /**
     * Reserva um cacifo para a reclamação indicada.
     */
    @PostMapping("/{localId}/cacifos/{cacifoId}/reserva")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reservarCacifo(
            @PathVariable("localId") Long localId,
            @PathVariable("cacifoId") Long cacifoId,
            @RequestParam("reclamacaoId") Long reclamacaoId,
            @RequestParam("utilizadorId") Long utilizadorId) {
        localService.reservarCacifo(localId, cacifoId, reclamacaoId, utilizadorId);
    }
    
    /**
     * Confirma o depósito através de um funcionário do local.
     */
    @PostMapping("/cacifos/{cacifoId}/deposito")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmarDeposito(
            @PathVariable("cacifoId") Long cacifoId,
            @RequestParam("funcionarioId") Long funcionarioId) {
        localService.confirmarDeposito(cacifoId, funcionarioId);
    }

    /**
     * Autoriza a abertura mediante um código de levantamento válido e dentro do prazo.
     */
    @PostMapping("/cacifos/{cacifoId}/abertura")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void abrirCacifo(
            @PathVariable("cacifoId") Long cacifoId,
            @RequestBody AbrirCacifoPedido pedido) {

        if (!localService.abrirCacifo(cacifoId, pedido.codigo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Abertura recusada");
        }
    }

    public record AbrirCacifoPedido(String codigo) {
    }
    
    public record CacifoResumo(Long id, String codigoCacifo) {
    }

    public record CriarLocalPedido(
            String nomeEdificio,
            String descricaoLocal,
            String horaInicio,
            String horaFim) {
    }

    public record LocalResumo(
            Long id,
            String nomeEdificio,
            String descricaoLocal,
            String horaInicio,
            String horaFim) {
    }
}