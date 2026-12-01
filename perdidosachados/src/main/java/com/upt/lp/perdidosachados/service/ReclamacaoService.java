package com.upt.lp.perdidosachados.service;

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

@Service
public class ReclamacaoService {

    private final ReclamacaoRepository reclamacaoRepository;
    private final ObjetoRepository objetoRepository;
    private final UtilizadorRepository utilizadorRepository;

    public ReclamacaoService(
            ReclamacaoRepository reclamacaoRepository,
            ObjetoRepository objetoRepository,
            UtilizadorRepository utilizadorRepository) {
        this.reclamacaoRepository = reclamacaoRepository;
        this.objetoRepository = objetoRepository;
        this.utilizadorRepository = utilizadorRepository;
    }

    public List<Reclamacao> listarTodas() {
        return reclamacaoRepository.findAll();
    }

    public Optional<Reclamacao> buscarPorId(Long id) {
        return reclamacaoRepository.findById(id);
    }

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

        Reclamacao novaReclamacao = new Reclamacao(data, reclamacao.getDetalhes(), estado);
        novaReclamacao.setMotivoRejeicao(reclamacao.getMotivoRejeicao());
        novaReclamacao.setObjeto(reclamacao.getObjeto());
        novaReclamacao.setUtilizador(reclamacao.getUtilizador());

        return reclamacaoRepository.save(novaReclamacao);
    }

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

        
        Reclamacao atualizada = new Reclamacao(novaData, novosDetalhes, novoEstado);
        atualizada.setObjeto(dadosAtualizados.getObjeto() != null ? dadosAtualizados.getObjeto() : existente.getObjeto());
        atualizada.setUtilizador(dadosAtualizados.getUtilizador() != null ? dadosAtualizados.getUtilizador() : existente.getUtilizador());
        atualizada.setMotivoRejeicao(
                dadosAtualizados.getMotivoRejeicao() != null ? dadosAtualizados.getMotivoRejeicao() : existente.getMotivoRejeicao());

        reclamacaoRepository.deleteById(id);
        return reclamacaoRepository.save(atualizada);
    }

    @Transactional
    public void eliminarReclamacao(Long id) {
        if (!reclamacaoRepository.existsById(id)) {
            throw new IllegalArgumentException("Reclamação não encontrada com id: " + id);
        }
        reclamacaoRepository.deleteById(id);
    }
}