package org.cleansoft.sistemastockvenda.model;

/**
 * Classe de modelo para representar um Item de Venda
 * Representa cada produto dentro de uma venda
 *
 * @author Sistema de Gestão de Vendas
 */
public class ItemVenda {

    // ========== ATRIBUTOS ==========

    /** Identificador único do item */
    private int id;

    /** ID da venda a qual pertence */
    private int vendaId;

    /** ID do produto */
    private Integer produtoId;

    /** Nome do produto (para exibição) */
    private String produtoNome;

    /** Quantidade vendida */
    private int quantidade;

    /** Preço unitário no momento da venda */
    private double precoUnitario;

    /** Subtotal (quantidade * preço unitário) */
    private double subtotal;

    // ========== CONSTRUTORES ==========

    /**
     * Construtor vazio
     */
    public ItemVenda() {
    }

    /**
     * Construtor com parâmetros
     *
     * @param produtoId ID do produto
     * @param produtoNome Nome do produto
     * @param quantidade Quantidade
     * @param precoUnitario Preço unitário
     */
    public ItemVenda(int produtoId, String produtoNome, int quantidade, double precoUnitario) {
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.subtotal = quantidade * precoUnitario;
    }

    // ========== GETTERS E SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getVendaId() {
        return vendaId;
    }

    public void setVendaId(int vendaId) {
        this.vendaId = vendaId;
    }

    public Integer getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(Integer produtoId) {
        this.produtoId = produtoId;
    }

    public String getProdutoNome() {
        return produtoNome;
    }

    public void setProdutoNome(String produtoNome) {
        this.produtoNome = produtoNome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
        this.subtotal = quantidade * precoUnitario;
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        this.precoUnitario = precoUnitario;
        this.subtotal = quantidade * precoUnitario;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}

