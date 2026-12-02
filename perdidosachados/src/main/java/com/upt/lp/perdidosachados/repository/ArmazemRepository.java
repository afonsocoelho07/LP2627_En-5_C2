package com.upt.lp.perdidosachados.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Armazem;

/**
 * acesso aos dados de armazem
 */
public interface ArmazemRepository extends JpaRepository<Armazem, Long> {

}
