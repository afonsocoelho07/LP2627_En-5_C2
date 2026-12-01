package com.upt.lp.perdidosachados.mapper;

import com.upt.lp.perdidosachados.dto.ArmazemDTO;
import com.upt.lp.perdidosachados.entity.Armazem;

public class ArmazemMapper {

    public static ArmazemDTO toDTO(Armazem armazem) {

        return new ArmazemDTO(
                armazem.getId(),
                armazem.getNomeArmazem(),
                armazem.getLocal() == null
                    ? null : armazem.getLocal().getId()
        );
    }

    public static Armazem toEntity(ArmazemDTO dto) {

        Armazem a = new Armazem();

        a.setNomeArmazem(dto.nomeArmazem());

        return a;
    }
}
