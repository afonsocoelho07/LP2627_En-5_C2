package com.upt.lp.perdidosachados.mapper;

import com.upt.lp.perdidosachados.dto.ArmazemDTO;
import com.upt.lp.perdidosachados.entity.Armazem;

/**
 * conversao entre entidades e dados da api para armazem
 */
public class ArmazemMapper {

    /**
     * cria o conversor sem dados iniciais
     */
    public ArmazemMapper() {
    }

    /**
     * converte a entidade para os dados da api
     *
     * @param armazem armazem
     * @return resultado da operacao em armazem dto
     */
    public static ArmazemDTO toDTO(Armazem armazem) {

        return new ArmazemDTO(
                armazem.getId(),
                armazem.getNomeArmazem(),
                armazem.getLocal() == null
                    ? null : armazem.getLocal().getId()
        );
    }

    /**
     * converte os dados da api numa entidade
     *
     * @param dto dados recebidos para a operacao
     * @return resultado da operacao em armazem
     */
    public static Armazem toEntity(ArmazemDTO dto) {

        Armazem a = new Armazem();

        a.setNomeArmazem(dto.nomeArmazem());

        return a;
    }
}
