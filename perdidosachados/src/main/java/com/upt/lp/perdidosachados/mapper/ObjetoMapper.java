package com.upt.lp.perdidosachados.mapper;

import com.upt.lp.perdidosachados.dto.ObjetoDTO;
import com.upt.lp.perdidosachados.entity.Objeto;

/**
 * permite converter objetos entre entidade e dto
 */
public class ObjetoMapper {

    /**
     * cria o conversor sem dados iniciais
     */
    public ObjetoMapper() {
    }

    /**
     * converte uma entidade objeto num dto
     *
     * @param objeto objeto a converter
     * @return dto com os dados do objeto
     */
    public static ObjetoDTO toDTO(Objeto objeto) {

        return new ObjetoDTO(
            objeto.getId(),
            objeto.getData(),
            objeto.getMarca(),
            objeto.getTipo(), 
            objeto.getCor(),
            objeto.getEstado(),

            // devolve o identificador do utilizador se existir
            objeto.getUtilizador() == null
                ? null : objeto.getUtilizador().getId(),

            // devolve o identificador da prateleira se existir
            objeto.getPrateleira() == null
                ? null : objeto.getPrateleira().getId(),

            // devolve o identificador do objeto associado se existir
            objeto.getObjetoAssociado() == null
                ? null : objeto.getObjetoAssociado().getId(),

            // devolve o identificador do local se existir
            objeto.getLocalRecolha() == null
                ? null : objeto.getLocalRecolha().getId()
        );
    }

    /**
     * converte um dto numa entidade objeto
     *
     * @param dto dados do objeto
     * @return objeto criado
     */
    public static Objeto toEntity(ObjetoDTO dto) {

        // cria um novo objeto
        Objeto objeto = new Objeto();

        // define os dados principais do objeto
        objeto.setData(dto.dataHoraPerda());
        objeto.setMarca(dto.marca());
        objeto.setTipo(dto.tipo());
        objeto.setCor(dto.cor());

        // devolve o objeto criado
        return objeto;
    }
}