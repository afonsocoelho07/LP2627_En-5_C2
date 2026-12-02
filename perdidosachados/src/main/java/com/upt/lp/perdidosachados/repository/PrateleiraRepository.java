package com.upt.lp.perdidosachados.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Prateleira;

/**
 * acesso aos dados de prateleira
 */
public interface PrateleiraRepository extends JpaRepository<Prateleira, Long> {

}
