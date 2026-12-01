package com.upt.lp.perdidosachados.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Reclamacao;

public interface ReclamacaoRepository extends JpaRepository<Reclamacao, Long> {
}
