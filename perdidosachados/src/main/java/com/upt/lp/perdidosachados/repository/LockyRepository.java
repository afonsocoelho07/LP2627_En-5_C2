package com.upt.lp.perdidosachados.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Locky;
import com.upt.lp.perdidosachados.entity.Locky.EstadoLocky;

/**
 * Consulta cacifos por disponibilidade e prazo e suporta o bloqueio utilizado nas alterações de estado.
 */
public interface LockyRepository extends JpaRepository<Locky, Long> {

    /**
     * Devolve cacifos com o estado indicado no local selecionado.
     *
     * @param localId identificador do local
     * @param estado estado a pesquisar
     * @return cacifos correspondentes
     */
    List<Locky> findByPontoLocky_Local_IdAndEstado(
            Long localId, EstadoLocky estado);
    
    /**
     * Carrega o cacifo com um bloqueio de escrita durante a transação.
     *
     * @param id identificador do cacifo
     * @return cacifo encontrado, se existir
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Locky l where l.id = :id")
    Optional<Locky> procurarParaReserva(@Param("id") Long id);
    
    /**
     * Seleciona e bloqueia os cacifos cujo prazo termina até ao limite indicado.
     *
     * @param estado estado a pesquisar
     * @param limite data e hora de corte, inclusive
     * @return cacifos que satisfazem os critérios
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Locky> findByEstadoAndPrazoLevantamentoLessThanEqual(
            EstadoLocky estado, LocalDateTime limite);

    /**
     * procura registos por ponto locky id order by codigo cacifo asc
     *
     * @param pontoId identificador de ponto
     * @return lista dos registos que correspondem a operacao
     */
    List<Locky> findByPontoLocky_IdOrderByCodigoCacifoAsc(Long pontoId);

    /**
     * procura registos por ponto locky id and estado order by codigo cacifo asc
     *
     * @param pontoId identificador de ponto
     * @param estado estado
     * @return lista dos registos que correspondem a operacao
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Locky> findByPontoLocky_IdAndEstadoOrderByCodigoCacifoAsc(
            Long pontoId, EstadoLocky estado);

    /**
     * procura registos por identificador de reclamacao reservada
     *
     * @param reclamacaoId identificador de reclamacao
     * @return registo encontrado ou resultado vazio
     */
    Optional<Locky> findByReclamacaoReservadaId(Long reclamacaoId);
    /**
     * verifica se existe um registo por identificador de reclamacao reservada
     *
     * @param reclamacaoId identificador de reclamacao
     * @return verdadeiro quando a condicao se verifica
     */
    boolean existsByReclamacaoReservadaId(Long reclamacaoId);
    /**
     * verifica se existe um registo por identificador de reclamacao reservada objeto
     *
     * @param objetoId identificador de objeto
     * @return verdadeiro quando a condicao se verifica
     */
    boolean existsByReclamacaoReservada_Objeto_Id(Long objetoId);
}