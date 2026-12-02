
package com.upt.lp.perdidosachados.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import com.upt.lp.perdidosachados.dto.ArmazemDTO;
import com.upt.lp.perdidosachados.entity.Armazem;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.mapper.ArmazemMapper;
import com.upt.lp.perdidosachados.repository.ArmazemRepository;
import com.upt.lp.perdidosachados.repository.LocalRepository;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.entity.Prateleira;

/**
 * regras de negocio de armazem
 */
@Service
public class ArmazemService {

    private final ArmazemRepository armazemRepository;
    private final LocalRepository localRepository;
    private final ObjetoRepository objetoRepository;

    /**
     * cria armazem service
     *
     * @param armazemRepository repositorio de armazem
     * @param localRepository repositorio de local
     * @param objetoRepository repositorio de objeto
     */
    public ArmazemService(ArmazemRepository armazemRepository,
                          LocalRepository localRepository,
                          ObjetoRepository objetoRepository) {
        this.armazemRepository = armazemRepository;
        this.localRepository = localRepository;
        this.objetoRepository = objetoRepository;
    }

    /**
     * criar armazem
     *
     * @param dto dados recebidos para a operacao
     * @return resultado da operacao em armazem
     */
    public Armazem criarArmazem(ArmazemDTO dto) {

        validarDados(dto);

        Local local = localRepository.findById(dto.localId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Local não encontrado"
                ));

        Armazem armazem = ArmazemMapper.toEntity(dto);
        armazem.setLocal(local);

        return armazemRepository.save(armazem);
    }

    /**
     * listar armazens
     *
     * @return lista dos registos que correspondem a operacao
     */
    public List<Armazem> listarArmazens() {
        return armazemRepository.findAll();
    }

    /**
     * devolve armazem
     *
     * @param id identificador do registo
     * @return armazem
     */
    public Armazem getArmazem(Long id) {
        return armazemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Armazém não encontrado"
                ));
    }

    /**
     * atualizar armazem
     *
     * @param id identificador do registo
     * @param dto dados recebidos para a operacao
     * @return resultado da operacao em armazem
     */
    public Armazem atualizarArmazem(Long id, ArmazemDTO dto) {

        validarDados(dto);

        Armazem armazem = getArmazem(id);

        Local local = localRepository.findById(dto.localId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Local não encontrado"
                ));

        armazem.setNomeArmazem(dto.nomeArmazem());
        armazem.setLocal(local);

        return armazemRepository.save(armazem);
    }

    /**
     * eliminar armazem
     *
     * @param id identificador do registo
     */
    @Transactional
    public void eliminarArmazem(Long id) {

        Armazem armazem = getArmazem(id);

        for (Prateleira prateleira : armazem.getPrateleiras()) {

            if (objetoRepository.existsByPrateleiraId(prateleira.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Não é possível eliminar o armazém porque a prateleira "
                        + prateleira.getCodigoPrateleira()
                        + " contém objetos."
                );
            }
        }

        armazemRepository.delete(armazem);
    }

    private void validarDados(ArmazemDTO dto) {

        if (dto == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Os dados do armazém são obrigatórios"
            );
        }

        if (dto.nomeArmazem() == null ||
                dto.nomeArmazem().trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O nome do armazém é obrigatório"
            );
        }

        if (dto.localId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O local é obrigatório"
            );
        }
    }
}






