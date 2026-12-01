package com.upt.lp.perdidosachados.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.upt.lp.perdidosachados.entity.Objeto;

import java.util.List;

public interface ObjetoRepository extends JpaRepository<Objeto, Long> {

    List<Objeto> findByMarcaIgnoreCase(String marca);

    List<Objeto> findByTipoIgnoreCase(String tipo);

    List<Objeto> findByCorIgnoreCase(String cor);

    List<Objeto> findByEstadoIgnoreCase(String estado);

    @Query("SELECT COUNT(o) FROM Objeto o "
         + "WHERE o.prateleira.id = :idPrat "
         + "AND o.estado NOT IN ('Concluído', "
         + "'Arquivado (Correspondido)', 'Arquivado', "
         + "'Doado/Eliminado', 'Expirado (No Armazém)')")
    long contarObjetosPrateleira(@Param("idPrat") Long idPrat);
    
    boolean existsByPrateleiraId(Long prateleiraId);

    @Query("SELECT o FROM Objeto o "
         + "WHERE LOWER(o.marca) LIKE LOWER(CONCAT('%', :palavra, '%')) "
         + "OR LOWER(o.tipo) LIKE LOWER(CONCAT('%', :palavra, '%'))")
    List<Objeto> pesquisarPalavraChave(@Param("palavra") String palavra);
    long countByEstadoIn(List<String> estados);
    
    List<Objeto> findByEstadoIn(List<String> estados);
    
    List<Objeto> findByUtilizadorIdAndEstadoIn(Long utilizadorId, List<String> estados);
}