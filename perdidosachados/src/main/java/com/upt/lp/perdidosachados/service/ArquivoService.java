package com.upt.lp.perdidosachados.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;

/**
 * regras de negocio de arquivo
 */
@Service
public class ArquivoService {
	
		
	private final ObjetoRepository objetoRepository;
	private final UtilizadorRepository utilizadorRepository;
	    
	/**
	 * cria arquivo service
	 *
	 * @param objetoRepository repositorio de objeto
	 * @param utilizadorRepository repositorio de utilizador
	 */
	public ArquivoService(ObjetoRepository objetoRepository,
	    	UtilizadorRepository utilizadorRepository) {
	    this.objetoRepository = objetoRepository;
	    this.utilizadorRepository = utilizadorRepository;
	}
	
	/**
	 * consultar historico
	 *
	 * @param utilizadorId identificador de utilizador
	 * @return lista dos registos que correspondem a operacao
	 */
	public List<Objeto> consultarHistorico(Long utilizadorId) {
		Utilizador utilizador = utilizadorRepository
				.findById(utilizadorId)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Utilizador não encontrado"
				));
		
		String tipo = utilizador.getTipoUtilizador() == null
				? "" : utilizador.getTipoUtilizador().trim();
		if (!"Admin".equalsIgnoreCase(tipo)
				&& !"Administrador".equalsIgnoreCase(tipo)) {
			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"Apenas o administrador pode consultar o histórico"
					);
		}
		
		return objetoRepository.findByEstadoIgnoreCase("Arquivado");
	}
}
