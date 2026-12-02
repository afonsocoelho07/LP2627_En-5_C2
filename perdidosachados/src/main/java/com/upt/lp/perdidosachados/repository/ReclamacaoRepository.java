package com.upt.lp.perdidosachados.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Reclamacao;

public interface ReclamacaoRepository extends JpaRepository<Reclamacao, Long> {

    List<Reclamacao> findByUtilizadorId(Long id);
    List<Reclamacao> findByObjetoId(Long id);
    boolean existsByObjetoIdAndUtilizadorIdAndEstadoIgnoreCaseAndTipoLevantamento(
            Long objetoId, Long utilizadorId, String estado, String tipoLevantamento);

    @Query("select r from Reclamacao r where lower(r.estado) in ('pendente','aprovada') and r.objeto.estado <> 'Arquivado'")
    List<Reclamacao> findReclamacoesAtivas();

    @Query("select r from Reclamacao r where lower(r.estado) in ('pendente','aprovada') and r.objeto.estado <> 'Arquivado' and r.objeto.localRecolha.id = :localId")
    List<Reclamacao> findReclamacoesAtivasPorLocal(@Param("localId") Long localId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reclamacao r where r.id = :id")
    Optional<Reclamacao> procurarParaLevantamento(@Param("id") Long id);
}