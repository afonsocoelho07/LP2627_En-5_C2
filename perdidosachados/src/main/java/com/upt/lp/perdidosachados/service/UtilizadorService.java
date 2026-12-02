package com.upt.lp.perdidosachados.service;

import java.util.LinkedHashSet;
import java.util.Set;
import com.upt.lp.perdidosachados.entity.Objeto;
import com.upt.lp.perdidosachados.entity.Agendamento;
import com.upt.lp.perdidosachados.entity.Reclamacao;
import com.upt.lp.perdidosachados.entity.Locky;
import com.upt.lp.perdidosachados.repository.ObjetoRepository;
import com.upt.lp.perdidosachados.repository.AgendamentoRepository;
import com.upt.lp.perdidosachados.repository.ReclamacaoRepository;
import com.upt.lp.perdidosachados.repository.LockyRepository;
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
    private final ObjetoRepository objetoRepository;
    private final AgendamentoRepository agendamentoRepository;
    private final ReclamacaoRepository reclamacaoRepository;
    private final LockyRepository lockyRepository;

    /** repositorio de locais para validar e associar o local de trabalho */
    private final LocalRepository localRepository;

    /** conversor entre entidade utilizador e dto */
    private final UtilizadorMapper utilizadorMapper;

    /**
     * construtor com injecao das dependencias necessarias ao servico
     * @param utilizadorRepository repositorio de utilizadores
     * @param localRepository repositorio de locais
     * @param utilizadorMapper conversor de entidade para dto e vice versa
     * @param agendamentoRepository repositorio de agendamento
     * @param lockyRepository repositorio de locky
     * @param objetoRepository repositorio de objeto
     * @param reclamacaoRepository repositorio de reclamacao
     */
    public UtilizadorService(UtilizadorRepository utilizadorRepository,
                             ObjetoRepository objetoRepository,
                             AgendamentoRepository agendamentoRepository,
                             ReclamacaoRepository reclamacaoRepository,
                             LockyRepository lockyRepository,
                             LocalRepository localRepository,
                             UtilizadorMapper utilizadorMapper) {
        this.utilizadorRepository = utilizadorRepository;
        this.objetoRepository = objetoRepository;
        this.agendamentoRepository = agendamentoRepository;
        this.reclamacaoRepository = reclamacaoRepository;
        this.lockyRepository = lockyRepository;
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
        if ("Admin".equalsIgnoreCase(utilizador.getTipoUtilizador()) ||
                "Administrador".equalsIgnoreCase(utilizador.getTipoUtilizador())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não é permitido eliminar administradores");
        }
        List<Objeto> objetos = objetoRepository.findByUtilizadorId(id);
        Set<Long> objetoIds = new LinkedHashSet<>();
        Set<Agendamento> agendamentos = new LinkedHashSet<>(agendamentoRepository.findByUtilizadorId(id));
        Set<Reclamacao> reclamacoes = new LinkedHashSet<>(reclamacaoRepository.findByUtilizadorId(id));
        for (Objeto objeto : objetos) {
            objetoIds.add(objeto.getId());
            agendamentoRepository.findByObjetoId(objeto.getId()).ifPresent(agendamentos::add);
            reclamacoes.addAll(reclamacaoRepository.findByObjetoId(objeto.getId()));
        }
        Set<Long> reclamacaoIds = new LinkedHashSet<>();
        for (Reclamacao r : reclamacoes) reclamacaoIds.add(r.getId());

        // Um objeto ainda dentro de um cacifo não deve desaparecer da base de dados.
        for (Locky cacifo : lockyRepository.findAll()) {
            Reclamacao r = cacifo.getReclamacaoReservada();
            Objeto o = cacifo.getObjeto();
            boolean associado = (r != null && reclamacaoIds.contains(r.getId())) ||
                    (o != null && objetoIds.contains(o.getId()));
            if (!associado) continue;
            Locky bloqueado = lockyRepository.procurarParaReserva(cacifo.getId()).orElseThrow();
            if (bloqueado.getEstado() == Locky.EstadoLocky.OCUPADO) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Conclua ou devolva o objeto do cacifo antes de eliminar a conta");
            }
            bloqueado.cancelarReserva();
        }
        lockyRepository.flush();

        // Remove os agendamentos e restaura os objetos que vão permanecer no sistema.
        for (Agendamento agendamento : agendamentos) {
            Objeto objeto = agendamento.getObjeto();
            if (objeto != null && !objetoIds.contains(objeto.getId()) &&
                    ("Agendado".equalsIgnoreCase(objeto.getEstado()) ||
                     "Agendado para Levantamento".equalsIgnoreCase(objeto.getEstado()) ||
                     "Agendado para levantamento.".equalsIgnoreCase(objeto.getEstado()))) {
                objeto.setEstado(objeto.getPrateleira() == null ? "Aguardando Armazém" : "Em Armazém");
            }
        }
        agendamentoRepository.deleteAll(agendamentos);
        agendamentoRepository.flush();
        reclamacaoRepository.deleteAll(reclamacoes);
        reclamacaoRepository.flush();

        // Desfaz também ligações vindas de outros objetos antes do cascade de remoção.
        if (!objetoIds.isEmpty()) {
            for (Objeto associado : objetoRepository.findByObjetoAssociadoIdIn(objetoIds)) {
                associado.setObjetoAssociado(null);
            }
            for (Objeto objeto : objetos) objeto.setObjetoAssociado(null);
            objetoRepository.flush();
        }
        utilizadorRepository.delete(utilizador);
        utilizadorRepository.flush();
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
    /**
     * lista os utilizadores com o tipo indicado
     * @param tipo tipo
     * @return lista dos registos que correspondem a operacao
     */
    public List<UtilizadorDTO> listarPorTipo(String tipo) {
        return utilizadorRepository.findByTipoUtilizador(tipo)
                .stream()
                .map(utilizadorMapper::toDTO)
                .toList();
    }

    /** Validação de credenciais da aplicação académica (sem sessão ou token).
     * @param identificador email ou contacto do utilizador
     * @param password palavra passe do utilizador
     * @return resultado da operacao em utilizador dto
     */
    public UtilizadorDTO fazerLogin(String identificador, String password) {
        if (identificador == null || password == null || identificador.isBlank() || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Credenciais obrigatórias");
        }
        Utilizador utilizador;
        if (identificador.contains("@")) {
            utilizador = utilizadorRepository.findByEmail(identificador).orElse(null);
        } else {
            try {
                utilizador = utilizadorRepository.findByContacto(Integer.parseInt(identificador)).orElse(null);
            } catch (NumberFormatException e) {
                utilizador = null;
            }
        }
        if (utilizador == null || !password.equals(utilizador.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }
        return utilizadorMapper.toDTO(utilizador);
    }
}