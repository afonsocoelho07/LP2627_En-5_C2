package com.upt.lp.perdidosachados.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.upt.lp.perdidosachados.entity.Agendamento;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Verificar se um objeto ja possui agendamento (relacao OneToOne)
    Optional<Agendamento> findByObjetoId(Long objetoId);

    boolean existsByObjetoId(Long objetoId);

    // Listar todos os agendamentos de um utilizador especifico
    List<Agendamento> findByUtilizadorId(Long utilizadorId);

    // Filtrar agendamentos entre duas datas/horas (funcionalidade da C1)
    List<Agendamento> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    // Listar agendamentos futuros a partir de uma data/hora
    List<Agendamento> findByDataHoraAfterOrderByDataHoraAsc(LocalDateTime dataHora);

    List<Agendamento> findByDataHoraBefore(LocalDateTime dataHora);
}