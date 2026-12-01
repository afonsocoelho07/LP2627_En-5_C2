package com.upt.lp.perdidosachados.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.dto.PrateleiraDTO;
import com.upt.lp.perdidosachados.entity.Armazem;
import com.upt.lp.perdidosachados.entity.Prateleira;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.mapper.PrateleiraMapper;
import com.upt.lp.perdidosachados.repository.ArmazemRepository;
import com.upt.lp.perdidosachados.repository.PrateleiraRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;

@Service
public class PrateleiraService {
	
	private final ArmazemRepository armazemRepository;
	private final PrateleiraRepository prateleiraRepository;
	private final UtilizadorRepository utilizadorRepository;	 	
	
    private final ObjetoRepository objetoRepository;
    
	public PrateleiraService(ArmazemRepository armazemRepository,
			PrateleiraRepository prateleiraRepository,
			UtilizadorRepository utilizadoRepository, ObjetoRepository objetoRepository) {
		this.armazemRepository = armazemRepository;
		this.prateleiraRepository = prateleiraRepository;
		this.utilizadorRepository = utilizadoRepository;
		
        this.objetoRepository = objetoRepository;
	}

	public Prateleira criarPrateleira(PrateleiraDTO dto) {
		
		if (dto.codigoPrateleira() == null || dto.codigoPrateleira().trim().isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"O código da prateleira é obrigatório"
					);
		}
		
		if (dto.lotacaoPrateleira() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"A lotação é obrigatória"
					);
		}
		
		if (dto.lotacaoPrateleira() <= 0) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"A lotação tem de ser superior a zero"
					);
		}
		
		if (dto.armazemId() == null) {
			throw new ResponseStatusException(
					HttpStatus.BAD_REQUEST,
					"O armazém é obrigatório"
					);
		}
		
		Armazem armazem = armazemRepository
				.findById(dto.armazemId())
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND,
						"Armazém não encontrado"
				));
		
		Prateleira prateleira = PrateleiraMapper.toEntity(dto);
		prateleira.setArmazem(armazem);
		
		return prateleiraRepository.save(prateleira);
	}
	
	public List<Prateleira> listarPrateleiras() {
		return prateleiraRepository.findAll();
	}
	
	public Prateleira getPrateleira(Long id) {
		Prateleira prateleira = prateleiraRepository
								.findById(id)
								.orElseThrow(() -> new ResponseStatusException(
										HttpStatus.NOT_FOUND,
										"Prateleira não encontrada"
								));
		return prateleira;
	}
	
	@Transactional
	public void eliminarPrateleira(Long id, Long funcionarioId) {
		Prateleira p = getPrateleira(id);
		Utilizador u = utilizadorRepository.findById(funcionarioId)
									.orElseThrow(() -> new ResponseStatusException(
											HttpStatus.NOT_FOUND,
											"Funcionário não encontrado"
									));
		
		if (!"Funcionario".equalsIgnoreCase(u.getTipoUtilizador())) {
			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"Utilizador não é um funcionário"
					);
		}
		
		if (u.getLocalTrabalho() == null) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"Funcionário sem local de trabalho"
					);
		}
		
		if (p.getArmazem() == null
				|| p.getArmazem().getLocal() == null
				|| !u.getLocalTrabalho().getId()
				.equals(p.getArmazem().getLocal().getId())) {
			
			throw new ResponseStatusException(
					HttpStatus.FORBIDDEN,
					"A prateleira pertence a outro local"
					);
		}
		
		if (!p.getObjetos().isEmpty()) {
			throw new ResponseStatusException(
					HttpStatus.CONFLICT,
					"A prateleira não está vazia"
					);
		}
		
		prateleiraRepository.delete(p);
	}
	public void eliminarPrateleira(Long id) {
        
        Prateleira prateleira = prateleiraRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Prateleira não encontrada com o ID: " + id));

        
        if (objetoRepository.existsByPrateleiraId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Não é possível eliminar a prateleira porque ainda contém objetos armazenados.");
        }

        
        prateleiraRepository.delete(prateleira);
    }
}
