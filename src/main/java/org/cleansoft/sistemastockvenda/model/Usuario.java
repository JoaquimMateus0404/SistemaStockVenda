package org.cleansoft.sistemastockvenda.model;

import java.time.LocalDateTime;

/**
 * Classe de modelo para representar um Usuário do sistema
 * Controla o acesso e permissões
 *
 * @author Sistema de Gestão de Vendas
 */
public class Usuario {

    // ========== ENUMS ==========

    /**
     * Níveis de acesso do sistema
     */
    public enum NivelAcesso {
        ADMINISTRADOR,
        VENDEDOR
    }

    // ========== ATRIBUTOS ==========

    /** Identificador único do usuário */
    private int id;

    /** Nome completo do usuário */
    private String nome;

    /** Nome de usuário para login */
    private String usuario;

    /** Senha do usuário */
    private String senha;

    /** Nível de acesso */
    private NivelAcesso nivelAcesso;

    /** Status do usuário (ativo/inativo) */
    private boolean ativo;

    /** Data de cadastro */
    private LocalDateTime dataCadastro;

    // ========== CONSTRUTORES ==========

    /**
     * Construtor vazio
     */
    public Usuario() {
        this.ativo = true;
    }

    /**
     * Construtor com parâmetros
     *
     * @param nome Nome completo
     * @param usuario Nome de usuário
     * @param senha Senha
     * @param nivelAcesso Nível de acesso
     */
    public Usuario(String nome, String usuario, String senha, NivelAcesso nivelAcesso) {
        this.nome = nome;
        this.usuario = usuario;
        this.senha = senha;
        this.nivelAcesso = nivelAcesso;
        this.ativo = true;
    }

    // ========== GETTERS E SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public NivelAcesso getNivelAcesso() {
        return nivelAcesso;
    }

    public void setNivelAcesso(NivelAcesso nivelAcesso) {
        this.nivelAcesso = nivelAcesso;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Verifica se o usuário é administrador
     *
     * @return true se for administrador
     */
    public boolean isAdministrador() {
        return nivelAcesso == NivelAcesso.ADMINISTRADOR;
    }
}

