package org.cleansoft.sistemastockvenda.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe de modelo para representar uma Venda no sistema
 * Contém informações da venda e seus itens
 *
 * @author Sistema de Gestão de Vendas
 */
public class Venda {

    // ========== ATRIBUTOS ==========

    /** Identificador único da venda */
    private int id;

    /** ID do cliente (pode ser null para venda sem cadastro) */
    private Integer clienteId;

    /** Nome do cliente (para exibição) */
    private String clienteNome;

    /** Data e hora da venda */
    private LocalDateTime dataVenda;

    /** Valor total antes do desconto */
    private double valorTotal;

    /** Valor do desconto aplicado */
    private double desconto;

    /** Valor final após desconto */
    private double valorFinal;

    /** Forma de pagamento (Dinheiro, Cartão, etc) */
    private String formaPagamento;

    /** Observações adicionais */
    private String observacoes;

    /** Lista de itens da venda */
    private List<ItemVenda> itens;

    // ========== CONSTRUTORES ==========

    /**
     * Construtor vazio
     */
    public Venda() {
        this.itens = new ArrayList<>();
        this.dataVenda = LocalDateTime.now();
    }

    // ========== GETTERS E SETTERS ==========

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Integer getClienteId() {
        return clienteId;
    }

    public void setClienteId(Integer clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }

    public LocalDateTime getDataVenda() {
        return dataVenda;
    }

    public void setDataVenda(LocalDateTime dataVenda) {
        this.dataVenda = dataVenda;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public double getDesconto() {
        return desconto;
    }

    public void setDesconto(double desconto) {
        this.desconto = desconto;
    }

    public double getValorFinal() {
        return valorFinal;
    }

    public void setValorFinal(double valorFinal) {
        this.valorFinal = valorFinal;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public List<ItemVenda> getItens() {
        return itens;
    }

    public void setItens(List<ItemVenda> itens) {
        this.itens = itens;
    }

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Adiciona um item à venda
     *
     * @param item Item a ser adicionado
     */
    public void adicionarItem(ItemVenda item) {
        this.itens.add(item);
        calcularTotal();
    }

    /**
     * Remove um item da venda
     *
     * @param item Item a ser removido
     */
    public void removerItem(ItemVenda item) {
        this.itens.remove(item);
        calcularTotal();
    }

    /**
     * Calcula o valor total da venda
     */
    public void calcularTotal() {
        valorTotal = itens.stream()
                .mapToDouble(ItemVenda::getSubtotal)
                .sum();
        valorFinal = valorTotal - desconto;
    }
}

