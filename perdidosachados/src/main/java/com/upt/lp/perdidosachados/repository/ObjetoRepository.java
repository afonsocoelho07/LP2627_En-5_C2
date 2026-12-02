package com.upt.lp.perdidosachados.repository;

import java.util.Collection;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.upt.lp.perdidosachados.entity.Objeto;

import java.util.List;

/**
 * permite aceder aos objetos na base de dados
 */
public interface ObjetoRepository extends JpaRepository<Objeto, Long> {

    /**
     * procura objetos pela marca
     *
     * @param marca marca a procurar
     * @return lista de objetos encontrados
     */
    List<Objeto> findByMarcaIgnoreCase(String marca);

    /**
     * procura objetos pelo tipo
     *
     * @param tipo tipo a procurar
     * @return lista de objetos encontrados
     */
    List<Objeto> findByTipoIgnoreCase(String tipo); 

    /**
     * procura objetos pela cor
     *
     * @param cor cor a procurar
     * @return lista de objetos encontrados
     */
    List<Objeto> findByCorIgnoreCase(String cor);

    /**
     * procura objetos pelo estado
     *
     * @param estado estado a procurar
     * @return lista de objetos encontrados
     */
    List<Objeto> findByEstadoIgnoreCase(String estado);

    /**
     * conta os objetos que ocupam uma prateleira
     *
     * @param idPrat identificador da prateleira
     * @return numero de objetos que ocupam a prateleira
     */
    @Query("SELECT COUNT(o) FROM Objeto o "
            + "WHERE o.prateleira.id = :idPrat "
            + "AND o.estado NOT IN ('Concluído', "
            + "'Arquivado (Correspondido)', 'Arquivado', "
            + "'Doado/Eliminado', 'Expirado (No Armazém)')")
       long contarObjetosPrateleira(@Param("idPrat") Long idPrat);

       /**
        * verifica se existem objetos associados a uma prateleira
        *
        * @param prateleiraId identificador da prateleira
        * @return verdadeiro se existirem objetos associados
        */
       boolean existsByPrateleiraId(Long prateleiraId);

    /**
     * procura objetos pela marca ou tipo atraves de uma palavra
     *
     * @param palavra palavra a procurar
     * @return lista de objetos encontrados
     */
    @Query("SELECT o FROM Objeto o "
         + "WHERE LOWER(o.marca) LIKE LOWER(CONCAT('%', :palavra, '%')) "
         + "OR LOWER(o.tipo) LIKE LOWER(CONCAT('%', :palavra, '%'))")
    List<Objeto> pesquisarPalavraChave(@Param("palavra") String palavra);

    /**
     * conta os objetos com os estados indicados
     *
     * @param estados lista de estados
     * @return numero de objetos encontrados
     */
    long countByEstadoIn(List<String> estados);

    /**
     * procura objetos com os estados indicados
     *
     * @param estados lista de estados
     * @return lista de objetos encontrados
     */
    List<Objeto> findByEstadoIn(List<String> estados);

    /**
     * procura objetos de um utilizador com os estados indicados
     *
     * @param utilizadorId identificador do utilizador
     * @param estados lista de estados
     * @return lista de objetos encontrados
     */
    List<Objeto> findByUtilizadorIdAndEstadoIn(
        Long utilizadorId, List<String> estados
    );

    /**
     * procura registos por identificador de utilizador
     *
     * @param utilizadorId identificador de utilizador
     * @return lista dos registos que correspondem a operacao
     */
    List<Objeto> findByUtilizadorId(Long utilizadorId);
    /**
     * procura registos por objeto associado id in
     *
     * @param ids identificadores dos registos
     * @return lista dos registos que correspondem a operacao
     */
    List<Objeto> findByObjetoAssociadoIdIn(Collection<Long> ids);

    /**
     * procurar para levantamento
     *
     * @param id identificador do registo
     * @return registo encontrado ou resultado vazio
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Objeto o where o.id = :id")
    Optional<Objeto> procurarParaLevantamento(@Param("id") Long id);
}