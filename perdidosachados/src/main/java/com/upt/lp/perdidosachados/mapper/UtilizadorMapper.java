package com.upt.lp.perdidosachados.mapper;

import org.springframework.stereotype.Component;

import com.upt.lp.perdidosachados.dto.UtilizadorDTO;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.entity.Utilizador;

/**
 * classe responsavel por converter objetos entre a entidade utilizador e o utilizador dto
 */
@Component
public class UtilizadorMapper {

    /**
     * cria o conversor sem dados iniciais
     */
    public UtilizadorMapper() {
    }

    /**
     * converte uma entidade utilizador num dto para devolver na resposta da api sem expor a password
     * @param utilizador a entidade vinda da base de dados
     * @return o dto preenchido com os dados seguros do utilizador
     */
    public UtilizadorDTO toDTO(Utilizador utilizador) {
        if (utilizador == null) {
            return null;
        }

        Long localTrabalhoId = null;
        String nomeLocalTrabalho = null;

        if (utilizador.getLocalTrabalho() != null) {
            localTrabalhoId = utilizador.getLocalTrabalho().getId();
            nomeLocalTrabalho = utilizador.getLocalTrabalho().getNomeEdificio();
        }

        return new UtilizadorDTO(
                utilizador.getId(),
                utilizador.getTipoUtilizador(),
                null,
                utilizador.getNomeUtilizador(),
                utilizador.getEmail(),
                utilizador.getContacto(),
                localTrabalhoId,
                nomeLocalTrabalho
        );
    }

    /**
     * converte um dto numa entidade utilizador para guardar na base de dados
     * @param dto os dados recebidos pela api
     * @param localTrabalho o objeto local associado ao utilizador caso exista
     * @return a entidade utilizador pronta para ser gravada
     */
    public Utilizador toEntity(UtilizadorDTO dto, Local localTrabalho) {
        if (dto == null) {
            return null;
        }

        Utilizador utilizador = new Utilizador(
                dto.getTipoUtilizador(),
                dto.getPassword(),
                dto.getNomeUtilizador(),
                dto.getEmail(),
                dto.getContacto()
        );

        if (localTrabalho != null) {
            utilizador.setLocalTrabalho(localTrabalho);
        }

        return utilizador;
    }
}