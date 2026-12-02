package com.upt.lp.perdidosachados.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.upt.lp.perdidosachados.entity.Utilizador;

/**
 * interface responsavel pelas operacoes de acesso a dados da entidade utilizador na base de dados
 */
public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {

    /**
     * procura um utilizador pelo endereco de email
     * @param email o email a pesquisar
     * @return o utilizador encontrado ou vazio se nao existir
     */
    Optional<Utilizador> findByEmail(String email);

    /**
     * procura um utilizador pelo numero de contacto
     * @param contacto o numero de telemovel a pesquisar
     * @return o utilizador encontrado ou vazio se nao existir
     */
    Optional<Utilizador> findByContacto(int contacto);

    /**
     * verifica se ja existe algum utilizador registado com este email
     * @param email o email a verificar
     * @return verdadeiro se ja existir e falso caso contrario
     */
    boolean existsByEmail(String email);

    /**
     * verifica se ja existe algum utilizador registado com este contacto
     * @param contacto o numero de telemovel a verificar
     * @return verdadeiro se ja existir e falso caso contrario
     */
    boolean existsByContacto(int contacto);

    /**
     * lista todos os utilizadores de um determinado tipo de perfil
     * @param tipoUtilizador o perfil a filtrar
     * @return a lista de utilizadores com esse perfil
     */
    List<Utilizador> findByTipoUtilizador(String tipoUtilizador);

    /**
     * procura registos por identificador de local trabalho
     *
     * @param localId identificador de local
     * @return lista dos registos que correspondem a operacao
     */
    List<Utilizador> findByLocalTrabalhoId(Long localId);
}