package org.cleansoft.sistemastockvenda.model;

import java.time.LocalDateTime;

/**
 * Classe de modelo para representar uma Categoria no sistema
 * Categoriza os produtos para melhor organização
 *
 * @author Sistema de Gestão de Vendas
 */
public class Categoria {

    // ========== ATRIBUTOS ==========

    /** Identificador único da categoria */
    private int id;

    /** Nome da categoria */
    private String nome;

    /** Descrição da categoria */
    private String descricao;

    /** Data de cadastro */
    private LocalDateTime dataCadastro;

    // ========== CONSTRUTORES ==========

    /**
     * Construtor vazio
     */
    public Categoria() {
    }

    /**
     * Construtor com parâmetros
     *
     * @param nome Nome da categoria
     */
    public Categoria(String nome) {
        this.nome = nome;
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

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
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

