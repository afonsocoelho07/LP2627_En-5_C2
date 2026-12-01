package com.upt.lp.perdidosachados.dto;

/**
 * classe que transporta os dados do utilizador entre o cliente e a api sem expor a entidade da base de dados
 */
public class UtilizadorDTO {

    /** o numero de identificacao do utilizador */
    private Long id;

    /** o perfil do utilizador como admin funcionario ou utilizador normal */
    private String tipoUtilizador;

    /** a palavra passe enviada no registo ou autenticacao */
    private String password;

    /** o nome completo do utilizador */
    private String nomeUtilizador;

    /** o endereco de email do utilizador */
    private String email;

    /** o numero de telemovel do utilizador */
    private int contacto;

    /** o id do edificio onde o funcionario trabalha */
    private Long localTrabalhoId;

    /** o nome do edificio onde o funcionario trabalha */
    private String nomeLocalTrabalho;

    /**
     * construtor vazio necessario para o spring converter json em objeto java
     */
    public UtilizadorDTO() {
    }

    /**
     * construtor completo para preencher todos os dados do dto do utilizador
     * @param id o numero de identificacao do utilizador
     * @param tipoUtilizador o perfil do utilizador
     * @param password a palavra passe do utilizador
     * @param nomeUtilizador o nome do utilizador
     * @param email o email do utilizador
     * @param contacto o numero de telemovel do utilizador
     * @param localTrabalhoId o id do local de trabalho
     * @param nomeLocalTrabalho o nome do edificio do local de trabalho
     */
    public UtilizadorDTO(Long id, String tipoUtilizador, String password, String nomeUtilizador,
                         String email, int contacto, Long localTrabalhoId, String nomeLocalTrabalho) {
        this.id = id;
        this.tipoUtilizador = tipoUtilizador;
        this.password = password;
        this.nomeUtilizador = nomeUtilizador;
        this.email = email;
        this.contacto = contacto;
        this.localTrabalhoId = localTrabalhoId;
        this.nomeLocalTrabalho = nomeLocalTrabalho;
    }

    /**
     * vai buscar o id do utilizador
     * @return o numero de identificacao
     */
    public Long getId() {
        return id;
    }

    /**
     * define o id do utilizador
     * @param id o novo numero de identificacao
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * vai buscar o tipo de perfil do utilizador
     * @return o perfil do utilizador
     */
    public String getTipoUtilizador() {
        return tipoUtilizador;
    }

    /**
     * define o tipo de perfil do utilizador
     * @param tipoUtilizador o novo perfil
     */
    public void setTipoUtilizador(String tipoUtilizador) {
        this.tipoUtilizador = tipoUtilizador;
    }

    /**
     * vai buscar a palavra passe do utilizador
     * @return a password
     */
    public String getPassword() {
        return password;
    }

    /**
     * define a palavra passe do utilizador
     * @param password a nova password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * vai buscar o nome do utilizador
     * @return o nome do utilizador
     */
    public String getNomeUtilizador() {
        return nomeUtilizador;
    }

    /**
     * define o nome do utilizador
     * @param nomeUtilizador o novo nome
     */
    public void setNomeUtilizador(String nomeUtilizador) {
        this.nomeUtilizador = nomeUtilizador;
    }

    /**
     * vai buscar o email do utilizador
     * @return o email
     */
    public String getEmail() {
        return email;
    }

    /**
     * define o email do utilizador
     * @param email o novo email
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * vai buscar o numero de telemovel do utilizador
     * @return o contacto
     */
    public int getContacto() {
        return contacto;
    }

    /**
     * define o numero de telemovel do utilizador
     * @param contacto o novo contacto
     */
    public void setContacto(int contacto) {
        this.contacto = contacto;
    }

    /**
     * vai buscar o id do local de trabalho
     * @return o id do local
     */
    public Long getLocalTrabalhoId() {
        return localTrabalhoId;
    }

    /**
     * define o id do local de trabalho
     * @param localTrabalhoId o novo id do local
     */
    public void setLocalTrabalhoId(Long localTrabalhoId) {
        this.localTrabalhoId = localTrabalhoId;
    }

    /**
     * vai buscar o nome do edificio do local de trabalho
     * @return o nome do edificio
     */
    public String getNomeLocalTrabalho() {
        return nomeLocalTrabalho;
    }

    /**
     * define o nome do edificio do local de trabalho
     * @param nomeLocalTrabalho o novo nome do edificio
     */
    public void setNomeLocalTrabalho(String nomeLocalTrabalho) {
        this.nomeLocalTrabalho = nomeLocalTrabalho;
    }
}