package com.upt.lp.perdidosachados.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Reclamacao;

/**
 * acesso aos dados de reclamacao
 */
public interface ReclamacaoRepository extends JpaRepository<Reclamacao, Long> {

    /**
     * procura registos por identificador de utilizador
     *
     * @param id identificador do registo
     * @return lista dos registos que correspondem a operacao
     */
    List<Reclamacao> findByUtilizadorId(Long id);
    /**
     * procura registos por identificador de objeto
     *
     * @param id identificador do registo
     * @return lista dos registos que correspondem a operacao
     */
    List<Reclamacao> findByObjetoId(Long id);
    /**
     * verifica se existe um registo por objeto id and utilizador id and estado ignore case and tipo levantamento
     *
     * @param objetoId identificador de objeto
     * @param utilizadorId identificador de utilizador
     * @param estado estado
     * @param tipoLevantamento tipo levantamento
     * @return verdadeiro quando a condicao se verifica
     */
    boolean existsByObjetoIdAndUtilizadorIdAndEstadoIgnoreCaseAndTipoLevantamento(
            Long objetoId, Long utilizadorId, String estado, String tipoLevantamento);

    /**
     * find reclamacoes ativas
     *
     * @return lista dos registos que correspondem a operacao
     */
    @Query("select r from Reclamacao r where lower(r.estado) in ('pendente','aprovada') and r.objeto.estado <> 'Arquivado'")
    List<Reclamacao> findReclamacoesAtivas();

    /**
     * find reclamacoes ativas por local
     *
     * @param localId identificador de local
     * @return lista dos registos que correspondem a operacao
     */
    @Query("select r from Reclamacao r where lower(r.estado) in ('pendente','aprovada') and r.objeto.estado <> 'Arquivado' and r.objeto.localRecolha.id = :localId")
    List<Reclamacao> findReclamacoesAtivasPorLocal(@Param("localId") Long localId);

    /**
     * procurar para levantamento
     *
     * @param id identificador do registo
     * @return registo encontrado ou resultado vazio
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reclamacao r where r.id = :id")
    Optional<Reclamacao> procurarParaLevantamento(@Param("id") Long id);
}