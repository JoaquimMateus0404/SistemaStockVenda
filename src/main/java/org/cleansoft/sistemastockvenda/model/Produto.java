package org.cleansoft.sistemastockvenda.model;

import java.time.LocalDateTime;

/**
 * Classe de modelo para representar um Produto no sistema
 * Contém todos os atributos e métodos relacionados aos produtos
 *
 * @author Sistema de Gestão de Vendas
 */
public class Produto {

    // ========== ATRIBUTOS ==========

    /** Identificador único do produto */
    private int id;

    /** Nome do produto */
    private String nome;

    /** Descrição detalhada do produto */
    private String descricao;

    /** Preço de custo do produto (quanto foi pago) */
    private double precoCusto;

    /** Preço de venda do produto (quanto será vendido) */
    private double precoVenda;

    /** Quantidade atual em estoque */
    private int quantidadeEstoque;

    /** Quantidade mínima que deve ter em estoque (alerta) */
    private int estoqueMinimo;

    /** ID da categoria do produto */
    private Integer categoriaId;

    /** Nome da categoria (para exibição) */
    private String categoriaNome;

    /** ID do fornecedor do produto */
    private Integer fornecedorId;

    /** Nome do fornecedor (para exibição) */
    private String fornecedorNome;

    /** Data de cadastro do produto */
    private LocalDateTime dataCadastro;

    // ========== CONSTRUTORES ==========

    /**
     * Construtor vazio
     */
    public Produto() {
    }

    /**
     * Construtor com parâmetros principais
     *
     * @param nome Nome do produto
     * @param precoCusto Preço de custo
     * @param precoVenda Preço de venda
     * @param quantidadeEstoque Quantidade em estoque
     * @param estoqueMinimo Estoque mínimo
     */
    public Produto(String nome, double precoCusto, double precoVenda,
                   int quantidadeEstoque, int estoqueMinimo) {
        this.nome = nome;
        this.precoCusto = precoCusto;
        this.precoVenda = precoVenda;
        this.quantidadeEstoque = quantidadeEstoque;
        this.estoqueMinimo = estoqueMinimo;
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

    public double getPrecoCusto() {
        return precoCusto;
    }

    public void setPrecoCusto(double precoCusto) {
        this.precoCusto = precoCusto;
    }

    public double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public int getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(int quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        this.estoqueMinimo = estoqueMinimo;
    }

    public Integer getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Integer categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNome() {
        return categoriaNome;
    }

    public void setCategoriaNome(String categoriaNome) {
        this.categoriaNome = categoriaNome;
    }

    public Integer getFornecedorId() {
        return fornecedorId;
    }

    public void setFornecedorId(Integer fornecedorId) {
        this.fornecedorId = fornecedorId;
    }

    public String getFornecedorNome() {
        return fornecedorNome;
    }

    public void setFornecedorNome(String fornecedorNome) {
        this.fornecedorNome = fornecedorNome;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Verifica se o estoque está abaixo do mínimo
     *
     * @return true se estoque está baixo, false caso contrário
     */
    public boolean isEstoqueBaixo() {
        return quantidadeEstoque <= estoqueMinimo;
    }

    /**
     * Calcula a margem de lucro do produto
     *
     * @return Percentual de lucro
     */
    public double calcularMargemLucro() {
        if (precoCusto == 0) return 0;
        return ((precoVenda - precoCusto) / precoCusto) * 100;
    }

    @Override
    public String toString() {
        return nome;
    }
}

