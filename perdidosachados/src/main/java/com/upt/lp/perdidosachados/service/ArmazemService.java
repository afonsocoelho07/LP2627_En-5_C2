
package com.upt.lp.perdidosachados.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.perdidosachados.dto.ArmazemDTO;
import com.upt.lp.perdidosachados.entity.Armazem;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.mapper.ArmazemMapper;
import com.upt.lp.perdidosachados.repository.ArmazemRepository;
import com.upt.lp.perdidosachados.repository.LocalRepository;

@Service
public class ArmazemService {

    private final ArmazemRepository armazemRepository;
    private final LocalRepository localRepository;

    public ArmazemService(ArmazemRepository armazemRepository,
                          LocalRepository localRepository) {
        this.armazemRepository = armazemRepository;
        this.localRepository = localRepository;
    }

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

    public List<Armazem> listarArmazens() {
        return armazemRepository.findAll();
    }

    public Armazem getArmazem(Long id) {
        return armazemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Armazém não encontrado"
                ));
    }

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

    public void eliminarArmazem(Long id) {

        Armazem armazem = getArmazem(id);

        if (!armazem.getPrateleiras().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível eliminar um armazém que contém prateleiras"
            );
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
