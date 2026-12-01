package com.upt.lp.perdidosachados.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Agendamento;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {
}