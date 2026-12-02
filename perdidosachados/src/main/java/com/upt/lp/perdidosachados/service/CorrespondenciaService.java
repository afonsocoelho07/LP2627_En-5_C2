package com.upt.lp.perdidosachados.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.perdidosachados.dto.CorrespondenciaDTO;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.repository.LocalRepository;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;

/**
 * regras de negocio de correspondencia
 */
@Service
public class CorrespondenciaService {
	
	private final ObjetoRepository objetoRepository;
	private final LocalRepository localRepository;
	
	/**
	 * cria correspondencia service
	 *
	 * @param objetoRepository repositorio de objeto
	 * @param localRepository repositorio de local
	 */
	public CorrespondenciaService(ObjetoRepository objetoRepository,
			LocalRepository localRepository) {
		this.objetoRepository = objetoRepository;
		this.localRepository = localRepository;
	}
	
	/**
	 * verificar correspondencia
	 *
	 * @param dto dados recebidos para a operacao
	 * @return lista dos registos que correspondem a operacao
	 */
	public List<Objeto> verificarCorrespondencia(CorrespondenciaDTO dto) {
		
		if (dto.marca() == null || dto.marca().trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A marca é obrigatória");
		}

		if (dto.tipo() == null || dto.tipo().trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O tipo é obrigatório");
		}

		if (dto.cor() == null || dto.cor().trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A cor é obrigatória");
		}
		
		if (dto.localRecolhaId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O edifício é obrigatório");
		}
		
		if (!localRepository.existsById(dto.localRecolhaId())) {
			throw new ResponseStatusException(
					HttpStatus.NOT_FOUND,
					"Edifício não encontrado"
				);
		}
		
		List<Objeto> objetos = objetoRepository.findByEstadoIgnoreCase("Em Armazém");
		List<Objeto> filtrada = new ArrayList<>();
		
		for (Objeto o : objetos) {
			if (o.getMarca().equalsIgnoreCase(dto.marca().trim()) &&
					o.getCor().equalsIgnoreCase(dto.cor()) &&
							o.getTipo().equalsIgnoreCase(dto.tipo()) &&
							o.getLocalRecolha() != null &&
							o.getLocalRecolha().getId().equals(dto.localRecolhaId())) {
				filtrada.add(o);
			}
		}
		
		return filtrada;
	}
}
