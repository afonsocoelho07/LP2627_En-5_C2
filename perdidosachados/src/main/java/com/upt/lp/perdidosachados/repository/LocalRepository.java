package com.upt.lp.perdidosachados.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.upt.lp.perdidosachados.entity.Local;

/**
 * acesso aos dados de local
 */
public interface LocalRepository extends JpaRepository<Local, Long> {

}