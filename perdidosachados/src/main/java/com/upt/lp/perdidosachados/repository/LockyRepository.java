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

public interface LockyRepository extends JpaRepository<Locky, Long> {

    List<Locky> findByPontoLocky_Local_IdAndEstado(
            Long localId, EstadoLocky estado);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Locky l where l.id = :id")
    Optional<Locky> procurarParaReserva(@Param("id") Long id);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<Locky> findByEstadoAndPrazoLevantamentoLessThanEqual(
            EstadoLocky estado, LocalDateTime limite);
}