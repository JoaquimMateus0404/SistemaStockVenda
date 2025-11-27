package org.cleansoft.sistemastockvenda.model;

import java.time.LocalDateTime;

/**
 * Classe de modelo para representar um Cliente no sistema
 * Armazena informações básicas dos clientes
 *
 * @author Sistema de Gestão de Vendas
 */
public class Cliente {

    // ========== ATRIBUTOS ==========

    /** Identificador único do cliente */
    private int id;

    /** Nome completo do cliente */
    private String nome;

    /** Telefone de contato */
    private String telefone;

    /** E-mail do cliente */
    private String email;

    /** Endereço completo */
    private String endereco;

    /** Data de cadastro */
    private LocalDateTime dataCadastro;

    // ========== CONSTRUTORES ==========

    /**
     * Construtor vazio
     */
    public Cliente() {
    }

    /**
     * Construtor com parâmetros principais
     *
     * @param nome Nome do cliente
     * @param telefone Telefone de contato
     */
    public Cliente(String nome, String telefone) {
        this.nome = nome;
        this.telefone = telefone;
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

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    @Override
    public String toString() {
        return nome;
    }
}

