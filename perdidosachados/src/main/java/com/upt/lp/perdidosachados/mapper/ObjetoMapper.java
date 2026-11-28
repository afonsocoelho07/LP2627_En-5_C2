package com.upt.lp.perdidosachados.mapper;

import com.upt.lp.perdidosachados.dto.ObjetoDTO;
import com.upt.lp.perdidosachados.entity.Objeto;

public class ObjetoMapper {

    public static ObjetoDTO toDTO(Objeto objeto) {

        return new ObjetoDTO(
            objeto.getId(),
            objeto.getData(),
            objeto.getMarca(),
            objeto.getTipo(),
            objeto.getCor(),
            objeto.getEstado(),

            objeto.getUtilizador() == null
                ? null : objeto.getUtilizador().getId(),

            objeto.getPrateleira() == null
                ? null : objeto.getPrateleira().getId(),

            objeto.getObjetoAssociado() == null
                ? null : objeto.getObjetoAssociado().getId(),

            objeto.getLocalRecolha() == null
                ? null : objeto.getLocalRecolha().getId()
        );
    }

    public static Objeto toEntity(ObjetoDTO dto) {

        Objeto objeto = new Objeto();

        objeto.setData(dto.dataHoraPerda());
        objeto.setMarca(dto.marca());
        objeto.setTipo(dto.tipo());
        objeto.setCor(dto.cor());

        return objeto;
    }
}