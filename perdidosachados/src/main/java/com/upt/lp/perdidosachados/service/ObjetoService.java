package com.upt.lp.perdidosachados.service;

import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.entity.Utilizador;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.UtilizadorRepository;
import com.upt.lp.perdidosachados.dto.ObjetoDTO;
import com.upt.lp.perdidosachados.mapper.ObjetoMapper;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.entity.Armazem;
import com.upt.lp.perdidosachados.entity.Prateleira;
import java.util.List;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import com.upt.lp.perdidosachados.entity.Local;
import com.upt.lp.perdidosachados.repository.LocalRepository;

@Service
public class ObjetoService {

    private final ObjetoRepository objetoRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final LocalRepository localRepository;
    
    public ObjetoService(ObjetoRepository objetoRepository,
            UtilizadorRepository utilizadorRepository,
            LocalRepository localRepository) {

			this.objetoRepository = objetoRepository;
			this.utilizadorRepository = utilizadorRepository;
			this.localRepository = localRepository;
		}

    public List<Objeto> getAllObjetos() {
        return objetoRepository.findAll();
    }

    public Objeto getObjeto(Long id) {
        return objetoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Objeto não encontrado"
            ));
    }

    public Objeto createObjeto(ObjetoDTO dto) {

        validarObjeto(dto);

        if (dto.utilizadorId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O utilizador é obrigatório"
            );
        }

        Utilizador utilizador = utilizadorRepository
            .findById(dto.utilizadorId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilizador não encontrado"
            ));

        Objeto objeto = ObjetoMapper.toEntity(dto);

        objeto.setUtilizador(utilizador);
        objeto.setEstado("Perdido");

        if (dto.localRecolhaId() != null) {

            Local local = localRepository
                .findById(dto.localRecolhaId())
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Local não encontrado"
                ));

            objeto.setLocalRecolha(local);
        }

        return objetoRepository.save(objeto);
    }
    
    public Objeto updateObjeto(Long id, ObjetoDTO dto) {
    	validarObjeto(dto);
        Objeto objeto = getObjeto(id);

        objeto.setData(dto.dataHoraPerda());
        objeto.setMarca(dto.marca());
        objeto.setTipo(dto.tipo());
        objeto.setCor(dto.cor());

        return objetoRepository.save(objeto);
    }
    
    public List<Objeto> getObjetosByMarca(String marca) {
        return objetoRepository.findByMarcaIgnoreCase(marca);
    }

    public List<Objeto> getObjetosByTipo(String tipo) {
        return objetoRepository.findByTipoIgnoreCase(tipo);
    }

    public List<Objeto> getObjetosByCor(String cor) {
        return objetoRepository.findByCorIgnoreCase(cor);
    }

    public List<Objeto> getObjetosByEstado(String estado) {
        return objetoRepository.findByEstadoIgnoreCase(estado);
    }
    
    @Transactional
    public Objeto associarObjetos(Long id1, Long id2, Long funcionarioId) {

        if (id1.equals(id2)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Não é possível associar um objeto a si próprio"
            );
        }

        Objeto perdido = getObjeto(id1);
        Objeto achado = getObjeto(id2);

        Utilizador funcionario = utilizadorRepository
            .findById(funcionarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        if (funcionario.getLocalTrabalho() == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Funcionário sem local de trabalho"
            );
        }

        if (perdido.getObjetoAssociado() != null ||
            achado.getObjetoAssociado() != null) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Um dos objetos já está associado"
            );
        }

        if (!"Perdido".equals(perdido.getEstado()) ||
            !"Em Armazém".equals(achado.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Os estados dos objetos não permitem a associação"
            );
        }

        if (achado.getLocalRecolha() == null ||
            !funcionario.getLocalTrabalho().getId()
                .equals(achado.getLocalRecolha().getId())) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O objeto pertence a outro local"
            );
        }

        perdido.setObjetoAssociado(achado);
        achado.setObjetoAssociado(perdido);

        perdido.setLocalRecolha(achado.getLocalRecolha());
        perdido.setPrateleira(achado.getPrateleira());

        achado.setLocalRecolha(null);
        achado.setPrateleira(null);

        perdido.setEstado("Autorizado para Levantamento");
        achado.setEstado("Arquivado (Correspondido)");

        return perdido;
    }
    
    @Transactional
    public Objeto desassociarObjetos(Long id, Long funcionarioId) {

        Objeto perdido = getObjeto(id);
        Objeto achado = perdido.getObjetoAssociado();
        Utilizador funcionario = utilizadorRepository
                .findById(funcionarioId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Funcionário não encontrado"
                ));
        
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }
        
        if (funcionario.getLocalTrabalho() == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Funcionário sem local de trabalho"
            );
        }

        if (achado == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O objeto não possui nenhuma associação"
            );
        }

        if (achado.getObjetoAssociado() == null ||
            !achado.getObjetoAssociado().getId().equals(id)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "A associação não é recíproca"
            );
        }

        if (!"Autorizado para Levantamento".equals(perdido.getEstado()) ||
            !"Arquivado (Correspondido)".equals(achado.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Os estados dos objetos não permitem a desassociação"
            );
        }
        
        if (perdido.getLocalRecolha() == null ||
                !funcionario.getLocalTrabalho().getId()
                    .equals(perdido.getLocalRecolha().getId())) {

                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "O objeto pertence a outro local"
                );
            }

        achado.setPrateleira(perdido.getPrateleira());
        achado.setLocalRecolha(perdido.getLocalRecolha());

        perdido.setPrateleira(null);
        perdido.setLocalRecolha(null);

        perdido.setObjetoAssociado(null);
        achado.setObjetoAssociado(null);

        perdido.setEstado("Perdido");
        achado.setEstado("Em Armazém");

        return perdido;
    }
    
    public Objeto arquivarObjeto(Long id, Long funcionarioId) {

        Objeto objeto = getObjeto(id);
        Utilizador funcionario = utilizadorRepository
                .findById(funcionarioId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Funcionário não encontrado"
                ));
        
        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }
        
        if (funcionario.getLocalTrabalho() == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Funcionário sem local de trabalho"
            );
        }
        
        if (!"Concluído".equals(objeto.getEstado())) {
        	throw new ResponseStatusException(
        			HttpStatus.CONFLICT,
        			"Só é possível arquivar processos concluídos"
        		);
        }
        
        if (objeto.getLocalRecolha() == null ||
                !funcionario.getLocalTrabalho().getId()
                    .equals(objeto.getLocalRecolha().getId())) {

                throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "O objeto pertence a outro local"
                );
            }

        objeto.setEstado("Arquivado");

        return objetoRepository.save(objeto);
    }
    
    @Transactional
    public Objeto registarObjetoEncontrado(ObjetoDTO dto) {
    	validarObjeto(dto);
        if (dto.utilizadorId() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "É necessário indicar um funcionário"
            );
        }

        Utilizador funcionario = utilizadorRepository
            .findById(dto.utilizadorId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        Local local = funcionario.getLocalTrabalho();

        if (local == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O funcionário não tem local de trabalho atribuído"
            );
        }

        Prateleira melhorPrateleira = null;
        long menorOcupacao = Long.MAX_VALUE;

        for (Armazem a : local.getArmazens()) {

            for (Prateleira p : a.getPrateleiras()) {

                long atual = objetoRepository
                    .contarObjetosPrateleira(p.getId());

                if (atual < p.getLotacaoPrateleira() &&
                    atual < menorOcupacao) {

                    menorOcupacao = atual;
                    melhorPrateleira = p;
                }
            }
        }

        if (melhorPrateleira == null) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O armazém está cheio"
            );
        }

        Objeto objeto = ObjetoMapper.toEntity(dto);

        objeto.setUtilizador(funcionario);
        objeto.setLocalRecolha(local);
        objeto.setPrateleira(melhorPrateleira);
        objeto.setEstado("Em Armazém");

        return objetoRepository.save(objeto);
    }
    
    public List<Objeto> pesquisarPalavraChave(String palavra) {

        if (palavra == null || palavra.trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "É necessário indicar uma palavra-chave"
            );
        }

        return objetoRepository.pesquisarPalavraChave(palavra.trim());
    }
    @Transactional
    public int verificarObjetosExpirados() {

        List<Objeto> objetos = objetoRepository.findAll();

        LocalDateTime hoje = LocalDateTime.now();

        int total = 0;

        for (Objeto objeto : objetos) {

            if (objeto.getData() != null &&
                objeto.getPrateleira() != null &&
                "Em Armazém".equals(objeto.getEstado())) {

                long dias = ChronoUnit.DAYS.between(
                    objeto.getData(), hoje
                );

                if (dias > 30) {

                    objeto.setPrateleira(null);
                    objeto.setEstado("Expirado (No Armazém)");

                    objetoRepository.save(objeto);

                    total++;
                }
            }
        }

        return total;
    }
    @Transactional
    public Objeto doarOuEliminarObjeto(Long id, Long funcionarioId) {

        Objeto objeto = getObjeto(id);

        Utilizador funcionario = utilizadorRepository
            .findById(funcionarioId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Funcionário não encontrado"
            ));

        if (!"Funcionario".equalsIgnoreCase(funcionario.getTipoUtilizador())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "O utilizador não é um funcionário"
            );
        }

        if (!"Expirado (No Armazém)".equals(objeto.getEstado()) &&
            !"Em Armazém".equals(objeto.getEstado())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "O estado do objeto não permite a doação ou eliminação"
            );
        }

        objeto.setEstado("Doado/Eliminado");
        objeto.setPrateleira(null);
        objeto.setLocalRecolha(null);

        return objetoRepository.save(objeto);
    }
    
    public double calcularEstatisticaEntregas() {

        long total = objetoRepository.count();

        long concluidos = objetoRepository.countByEstadoIn(
            List.of(
                "Arquivado",
                "Entregue",
                "Concluído",
                "Arquivado (Correspondido)"
            )
        );

        if (total == 0) {
            return 0.0;
        }

        return ((double) concluidos / total) * 100;
    }
    
    private void validarObjeto(ObjetoDTO dto) {

        if (dto.marca() == null || dto.marca().trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A marca é obrigatória"
            );
        }

        if (dto.tipo() == null || dto.tipo().trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O tipo é obrigatório"
            );
        }

        if (dto.cor() == null || dto.cor().trim().isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A cor é obrigatória"
            );
        }

        if (dto.dataHoraPerda() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A data é obrigatória"
            );
        }

        if (dto.dataHoraPerda().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "A data não pode ser superior à atual"
            );
        }
    }
    
    public List<Objeto> getObjetosDisponiveis() {

        return objetoRepository.findByEstadoIn(
            List.of("Em Armazém", "Aguardando Armazém")
        );
    }
    
    public List<Objeto> getObjetosByUtilizador(Long utilizadorId) {

        if (!utilizadorRepository.existsById(utilizadorId)) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilizador não encontrado"
            );
        }

        return objetoRepository.findByUtilizadorIdAndEstadoIn(
            utilizadorId,
            List.of(
                "Perdido",
                "Autorizado para Levantamento",
                "Agendado para Levantamento",
                "Agendado para levantamento.",
                "Concluído"
            )
        );
    }
}