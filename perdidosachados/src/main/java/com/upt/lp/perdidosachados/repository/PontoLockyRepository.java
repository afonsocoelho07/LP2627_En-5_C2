package com.upt.lp.perdidosachados.repository;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.upt.lp.perdidosachados.entity.PontoLocky;

/**
 * acesso aos dados de ponto locky
 */
public interface PontoLockyRepository extends JpaRepository<PontoLocky, Long> {
    /**
     * procura registos por identificador de local
     *
     * @param localId identificador de local
     * @return lista dos registos que correspondem a operacao
     */
    List<PontoLocky> findByLocalId(Long localId);
    /**
     * lista os registos segundo order by local nome edificio asc nome asc
     *
     * @return lista dos registos que correspondem a operacao
     */
    List<PontoLocky> findAllByOrderByLocal_NomeEdificioAscNomeAsc();

    /**
     * procurar para alteracao
     *
     * @param id identificador do registo
     * @return registo encontrado ou resultado vazio
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PontoLocky p where p.id = :id")
    Optional<PontoLocky> procurarParaAlteracao(@Param("id") Long id);
}