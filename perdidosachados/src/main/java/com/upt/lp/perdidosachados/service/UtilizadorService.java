package com.upt.lp.perdidosachados.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.perdidosachados.dto.UtilizadorDTO;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.mapper.UtilizadorMapper;
import com.upt.lp.perdidosachados.repository.LocalRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;

/**
 * classe de servico com as regras de negocio e operacoes associadas aos utilizadores
 */
@Service
public class UtilizadorService {

    /** repositorio de utilizadores para acesso a base de dados */
    private final UtilizadorRepository utilizadorRepository;

    /** repositorio de locais para validar e associar o local de trabalho */
    private final LocalRepository localRepository;

    /** conversor entre entidade utilizador e dto */
    private final UtilizadorMapper utilizadorMapper;

    /**
     * construtor com injecao das dependencias necessarias ao servico
     * @param utilizadorRepository repositorio de utilizadores
     * @param localRepository repositorio de locais
     * @param utilizadorMapper conversor de entidade para dto e vice versa
     */
    public UtilizadorService(UtilizadorRepository utilizadorRepository,
                             LocalRepository localRepository,
                             UtilizadorMapper utilizadorMapper) {
        this.utilizadorRepository = utilizadorRepository;
        this.localRepository = localRepository;
        this.utilizadorMapper = utilizadorMapper;
    }

    /**
     * lista todos os utilizadores registados no sistema
     * @return a lista de utilizadores em formato dto
     */
    public List<UtilizadorDTO> listarTodos() {
        return utilizadorRepository.findAll()
                .stream()
                .map(utilizadorMapper::toDTO)
                .toList();
    }

    /**
     * procura um utilizador pelo id
     * @param id o identificador do utilizador
     * @return o dto do utilizador encontrado
     */
    public UtilizadorDTO buscarPorId(Long id) {
        Utilizador utilizador = buscarEntidadePorId(id);
        return utilizadorMapper.toDTO(utilizador);
    }

    /**
     * cria um novo utilizador validando email e contacto unicos e local de trabalho se indicado
     * @param dto os dados do novo utilizador
     * @return o dto do utilizador criado
     */
    @Transactional
    public UtilizadorDTO criar(UtilizadorDTO dto) {
        if (dto == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados do utilizador em falta");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O email e obrigatorio");
        }
        if (dto.getNomeUtilizador() == null || dto.getNomeUtilizador().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O nome do utilizador e obrigatorio");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A password e obrigatoria");
        }
        if (utilizadorRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe um utilizador com este email");
        }
        if (utilizadorRepository.existsByContacto(dto.getContacto())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe um utilizador com este contacto");
        }

        Local localTrabalho = resolverLocalTrabalho(dto.getLocalTrabalhoId());
        Utilizador entidade = utilizadorMapper.toEntity(dto, localTrabalho);
        Utilizador guardado = utilizadorRepository.save(entidade);
        return utilizadorMapper.toDTO(guardado);
    }

    /**
     * atualiza o local de trabalho de um utilizador existente
     * @param id o id do utilizador
     * @param localTrabalhoId o id do novo local de trabalho ou nulo para remover
     * @return o dto do utilizador atualizado
     */
    @Transactional
    public UtilizadorDTO atualizarLocalTrabalho(Long id, Long localTrabalhoId) {
        Utilizador utilizador = buscarEntidadePorId(id);
        Local localTrabalho = resolverLocalTrabalho(localTrabalhoId);
        utilizador.setLocalTrabalho(localTrabalho);
        Utilizador atualizado = utilizadorRepository.save(utilizador);
        return utilizadorMapper.toDTO(atualizado);
    }

    /**
     * remove um utilizador pelo id
     * @param id o id do utilizador a apagar
     */
    @Transactional
    public void remover(Long id) {
        Utilizador utilizador = buscarEntidadePorId(id);
        utilizadorRepository.delete(utilizador);
    }

    /**
     * metodo auxiliar para obter a entidade utilizador ou lancar 404 caso nao exista
     * @param id o id do utilizador
     * @return a entidade utilizador encontrada
     */
    public Utilizador buscarEntidadePorId(Long id) {
        return utilizadorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilizador nao encontrado com o id " + id));
    }

    /**
     * metodo auxiliar para validar e carregar o local de trabalho quando e passado um id
     * @param localTrabalhoId o id do local de trabalho
     * @return o objeto local encontrado ou nulo se nao foi indicado id
     */
    private Local resolverLocalTrabalho(Long localTrabalhoId) {
        if (localTrabalhoId == null) {
            return null;
        }
        return localRepository.findById(localTrabalhoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Local de trabalho nao encontrado com o id " + localTrabalhoId));
    }
}