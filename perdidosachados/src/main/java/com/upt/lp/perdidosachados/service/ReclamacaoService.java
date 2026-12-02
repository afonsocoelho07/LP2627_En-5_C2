package com.upt.lp.perdidosachados.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.upt.lp.perdidosachados.repository.LockyRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.entity.Reclamacao;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.ReclamacaoRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;

/**
 * regras de negocio de reclamacao
 */
@Service
public class ReclamacaoService {

    private final ReclamacaoRepository reclamacaoRepository;
    private final LockyRepository lockyRepository;
    private final ObjetoRepository objetoRepository;
    private final UtilizadorRepository utilizadorRepository;

    /**
     * cria reclamacao service
     *
     * @param reclamacaoRepository repositorio de reclamacao
     * @param lockyRepository repositorio de locky
     * @param objetoRepository repositorio de objeto
     * @param utilizadorRepository repositorio de utilizador
     */
    public ReclamacaoService(
            ReclamacaoRepository reclamacaoRepository,
            LockyRepository lockyRepository,
            ObjetoRepository objetoRepository,
            UtilizadorRepository utilizadorRepository) {
        this.reclamacaoRepository = reclamacaoRepository;
        this.lockyRepository = lockyRepository;
        this.objetoRepository = objetoRepository;
        this.utilizadorRepository = utilizadorRepository;
    }

    /**
     * listar todas
     *
     * @return lista dos registos que correspondem a operacao
     */
    public List<Reclamacao> listarTodas() {
        return reclamacaoRepository.findAll();
    }

    /**
     * buscar por id
     *
     * @param id identificador do registo
     * @return registo encontrado ou resultado vazio
     */
    public Optional<Reclamacao> buscarPorId(Long id) {
        return reclamacaoRepository.findById(id);
    }

    /**
     * criar reclamacao
     *
     * @param reclamacao reclamacao
     * @param objetoId identificador de objeto
     * @param utilizadorId identificador de utilizador
     * @return resultado da operacao em reclamacao
     */
    @Transactional
    public Reclamacao criarReclamacao(Reclamacao reclamacao, Long objetoId, Long utilizadorId) {
        if (reclamacao == null) {
            throw new IllegalArgumentException("A reclamação não pode ser nula.");
        }

        if (objetoId != null) {
            Objeto objeto = objetoRepository.findById(objetoId)
                    .orElseThrow(() -> new IllegalArgumentException("Objeto não encontrado com id: " + objetoId));
            reclamacao.setObjeto(objeto);
        }

        if (utilizadorId != null) {
            Utilizador utilizador = utilizadorRepository.findById(utilizadorId)
                    .orElseThrow(() -> new IllegalArgumentException("Utilizador não encontrado com id: " + utilizadorId));
            reclamacao.setUtilizador(utilizador);
        }

        LocalDateTime data = reclamacao.getDataReclamacao() != null
                ? reclamacao.getDataReclamacao()
                : LocalDateTime.now();
        String estado = (reclamacao.getEstado() != null && !reclamacao.getEstado().isBlank())
                ? reclamacao.getEstado()
                : "PENDENTE";

        validarMotivoRejeicao(estado, reclamacao.getMotivoRejeicao());

        Reclamacao novaReclamacao = new Reclamacao(data, reclamacao.getDetalhes(), estado);
        novaReclamacao.setMotivoRejeicao(reclamacao.getMotivoRejeicao());
        novaReclamacao.setObjeto(reclamacao.getObjeto());
        novaReclamacao.setUtilizador(reclamacao.getUtilizador());

        return reclamacaoRepository.save(novaReclamacao);
    }

    /**
     * atualizar reclamacao
     *
     * @param id identificador do registo
     * @param dadosAtualizados novos dados do registo
     * @return resultado da operacao em reclamacao
     */
    @Transactional
    public Reclamacao atualizarReclamacao(Long id, Reclamacao dadosAtualizados) {
        Reclamacao existente = reclamacaoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reclamação não encontrada com id: " + id));

        LocalDateTime novaData = dadosAtualizados.getDataReclamacao() != null
                ? dadosAtualizados.getDataReclamacao()
                : existente.getDataReclamacao();

        String novosDetalhes = (dadosAtualizados.getDetalhes() != null && !dadosAtualizados.getDetalhes().isBlank())
                ? dadosAtualizados.getDetalhes()
                : existente.getDetalhes();

        String novoEstado = (dadosAtualizados.getEstado() != null && !dadosAtualizados.getEstado().isBlank())
                ? dadosAtualizados.getEstado()
                : existente.getEstado();

        
        String motivo = dadosAtualizados.getMotivoRejeicao() != null
                ? dadosAtualizados.getMotivoRejeicao() : existente.getMotivoRejeicao();
        validarMotivoRejeicao(novoEstado, motivo);

        // atualiza o registo existente sem alterar o identificador
        existente.setDataReclamacao(novaData);
        existente.setDetalhes(novosDetalhes);
        existente.setEstado(novoEstado);
        existente.setMotivoRejeicao(motivo);
        if (dadosAtualizados.getObjeto() != null) {
            existente.setObjeto(dadosAtualizados.getObjeto());
        }
        if (dadosAtualizados.getUtilizador() != null) {
            existente.setUtilizador(dadosAtualizados.getUtilizador());
        }

        return reclamacaoRepository.save(existente);
    }

    /**
     * eliminar reclamacao
     *
     * @param id identificador do registo
     */
    @Transactional
    public void eliminarReclamacao(Long id) {
        if (!reclamacaoRepository.existsById(id)) {
            throw new IllegalArgumentException("Reclamação não encontrada com id: " + id);
        }
        if (lockyRepository.existsByReclamacaoReservadaId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A reclamação tem um cacifo associado");
        }
        reclamacaoRepository.deleteById(id);
    }
    /**
     * verifica se uma reclamacao rejeitada tem um motivo
     */
    private void validarMotivoRejeicao(String estado, String motivo) {
        if ("Rejeitada".equalsIgnoreCase(estado) &&
            (motivo == null || motivo.isBlank())) {
            throw new IllegalArgumentException("O motivo da rejeição é obrigatório.");
        }
    }

    /** Lista reclamações ativas, de acordo com a C1.
     * @return lista dos registos que correspondem a operacao
     */
    public List<Reclamacao> listarPendentes() {
        return reclamacaoRepository.findReclamacoesAtivas();
    }

    /** Lista reclamações ativas do edifício do funcionário.
     * @param funcionarioId identificador de funcionario
     * @return lista dos registos que correspondem a operacao
     */
    public List<Reclamacao> listarReclamacoesPendentes(Long funcionarioId) {
        Utilizador funcionario = utilizadorRepository.findById(funcionarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado"));
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador()) &&
                !"Funcionário".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O utilizador não é funcionário");
        }
        if (funcionario.getLocalTrabalho() == null) return List.of();
        return reclamacaoRepository.findReclamacoesAtivasPorLocal(funcionario.getLocalTrabalho().getId());
    }
}