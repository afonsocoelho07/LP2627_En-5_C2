package com.upt.lp.perdidosachados.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.upt.lp.perdidosachados.entity.Agendamento;

/**
 * acesso aos dados de agendamento
 */
@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    // Verificar se um objeto ja possui agendamento (relacao OneToOne)
    /**
     * procura registos por identificador de objeto
     *
     * @param objetoId identificador de objeto
     * @return registo encontrado ou resultado vazio
     */
    Optional<Agendamento> findByObjetoId(Long objetoId);

    /**
     * verifica se existe um registo por identificador de objeto
     *
     * @param objetoId identificador de objeto
     * @return verdadeiro quando a condicao se verifica
     */
    boolean existsByObjetoId(Long objetoId);

    // Listar todos os agendamentos de um utilizador especifico
    /**
     * procura registos por identificador de utilizador
     *
     * @param utilizadorId identificador de utilizador
     * @return lista dos registos que correspondem a operacao
     */
    List<Agendamento> findByUtilizadorId(Long utilizadorId);

    // Filtrar agendamentos entre duas datas/horas (funcionalidade da C1)
    /**
     * procura registos por data hora between
     *
     * @param inicio inicio do intervalo de pesquisa
     * @param fim fim do intervalo de pesquisa
     * @return lista dos registos que correspondem a operacao
     */
    List<Agendamento> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);

    // Listar agendamentos futuros a partir de uma data/hora
    /**
     * procura registos por data hora after order by data hora asc
     *
     * @param dataHora data e hora do agendamento
     * @return lista dos registos que correspondem a operacao
     */
    List<Agendamento> findByDataHoraAfterOrderByDataHoraAsc(LocalDateTime dataHora);

    /**
     * procura registos por data hora before
     *
     * @param dataHora data e hora do agendamento
     * @return lista dos registos que correspondem a operacao
     */
    List<Agendamento> findByDataHoraBefore(LocalDateTime dataHora);
}