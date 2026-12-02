package com.upt.lp.perdidosachados.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.upt.lp.perdidosachados.entity.PontoLocky;

public interface PontoLockyRepository extends JpaRepository<PontoLocky, Long> {
    List<PontoLocky> findByLocalId(Long localId);
    List<PontoLocky> findAllByOrderByLocal_NomeEdificioAscNomeAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PontoLocky p where p.id = :id")
    Optional<PontoLocky> procurarParaAlteracao(@Param("id") Long id);
}