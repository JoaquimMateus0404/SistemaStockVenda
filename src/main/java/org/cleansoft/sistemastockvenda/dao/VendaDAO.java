package org.cleansoft.sistemastockvenda.dao;

import org.cleansoft.sistemastockvenda.model.ItemVenda;
import org.cleansoft.sistemastockvenda.model.Venda;
import org.cleansoft.sistemastockvenda.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO para gerenciar operações de Venda no banco de dados
 * Gerencia tanto a venda quanto seus itens
 *
 * @author Sistema de Gestão de Vendas
 */
public class VendaDAO {

    /**
     * Insere uma nova venda completa (venda + itens) no banco de dados
     * Usa transação para garantir integridade
     *
     * @param venda Venda com itens a ser inserida
     * @return true se inserida com sucesso
     */
    public boolean inserir(Venda venda) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            // Inicia transação
            conn.setAutoCommit(false);

            // Insere a venda
            String sqlVenda = "INSERT INTO vendas (cliente_id, valor_total, desconto, valor_final, forma_pagamento, observacoes) " +
                             "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement stmtVenda = conn.prepareStatement(sqlVenda, Statement.RETURN_GENERATED_KEYS);
            stmtVenda.setObject(1, venda.getClienteId());
            stmtVenda.setDouble(2, venda.getValorTotal());
            stmtVenda.setDouble(3, venda.getDesconto());
            stmtVenda.setDouble(4, venda.getValorFinal());
            stmtVenda.setString(5, venda.getFormaPagamento());
            stmtVenda.setString(6, venda.getObservacoes());

            stmtVenda.executeUpdate();

            // Obtém o ID da venda gerado
            ResultSet rs = stmtVenda.getGeneratedKeys();
            if (rs.next()) {
                int vendaId = rs.getInt(1);
                venda.setId(vendaId);

                // Insere os itens da venda
                String sqlItem = "INSERT INTO itens_venda (venda_id, produto_id, quantidade, preco_unitario, subtotal) " +
                                "VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmtItem = conn.prepareStatement(sqlItem);

                for (ItemVenda item : venda.getItens()) {
                    stmtItem.setInt(1, vendaId);
                    stmtItem.setObject(2, item.getProdutoId());
                    stmtItem.setInt(3, item.getQuantidade());
                    stmtItem.setDouble(4, item.getPrecoUnitario());
                    stmtItem.setDouble(5, item.getSubtotal());
                    stmtItem.addBatch();

                    // Atualiza o estoque do produto
                    String sqlUpdateEstoque = "UPDATE produtos SET quantidade_estoque = quantidade_estoque - ? WHERE id = ?";
                    PreparedStatement stmtEstoque = conn.prepareStatement(sqlUpdateEstoque);
                    stmtEstoque.setInt(1, item.getQuantidade());
                    stmtEstoque.setInt(2, item.getProdutoId());
                    stmtEstoque.executeUpdate();
                }

                stmtItem.executeBatch();
            }

            // Confirma a transação
            conn.commit();
            return true;

        } catch (SQLException e) {
            // Em caso de erro, desfaz todas as alterações
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.err.println("Erro ao fazer rollback: " + ex.getMessage());
            }
            System.err.println("Erro ao inserir venda: " + e.getMessage());
            e.printStackTrace();

        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException e) {
                System.err.println("Erro ao restaurar autoCommit: " + e.getMessage());
            }
        }

        return false;
    }

    /**
     * Busca uma venda por ID incluindo seus itens
     *
     * @param id ID da venda
     * @return Venda com itens ou null
     */
    public Venda buscarPorId(int id) {
        String sql = "SELECT v.*, c.nome as cliente_nome " +
                    "FROM vendas v " +
                    "LEFT JOIN clientes c ON v.cliente_id = c.id " +
                    "WHERE v.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Venda venda = extrairVendaDoResultSet(rs);
                // Carrega os itens da venda
                venda.setItens(buscarItensPorVendaId(id));
                return venda;
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar venda: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Lista todas as vendas
     *
     * @return Lista de vendas (sem os itens detalhados)
     */
    public List<Venda> listarTodos() {
        List<Venda> vendas = new ArrayList<>();
        String sql = "SELECT v.*, c.nome as cliente_nome " +
                    "FROM vendas v " +
                    "LEFT JOIN clientes c ON v.cliente_id = c.id " +
                    "ORDER BY v.data_venda DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                vendas.add(extrairVendaDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar vendas: " + e.getMessage());
            e.printStackTrace();
        }

        return vendas;
    }

    /**
     * Lista vendas em um período específico
     * IMPORTANTE: Carrega os itens de cada venda para permitir cálculos de lucro
     *
     * @param dataInicio Data inicial
     * @param dataFim Data final
     * @return Lista de vendas no período com seus itens
     */
    public List<Venda> listarPorPeriodo(Date dataInicio, Date dataFim) {
        List<Venda> vendas = new ArrayList<>();
        String sql = "SELECT v.*, c.nome as cliente_nome " +
                    "FROM vendas v " +
                    "LEFT JOIN clientes c ON v.cliente_id = c.id " +
                    "WHERE DATE(v.data_venda) BETWEEN ? AND ? " +
                    "ORDER BY v.data_venda DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, dataInicio);
            stmt.setDate(2, dataFim);

            ResultSet rs = stmt.executeQuery();
            // CORREÇÃO: Primeiro coleta todas as vendas
            while (rs.next()) {
                Venda venda = extrairVendaDoResultSet(rs);
                vendas.add(venda);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar vendas por período: " + e.getMessage());
            e.printStackTrace();
        }

        // CORREÇÃO: Depois carrega os itens de cada venda (evita conflito de ResultSet)
        for (Venda venda : vendas) {
            venda.setItens(buscarItensPorVendaId(venda.getId()));
        }

        return vendas;
    }

    /**
     * Busca os itens de uma venda específica
     *
     * @param vendaId ID da venda
     * @return Lista de itens da venda
     */
    public List<ItemVenda> buscarItensPorVendaId(int vendaId) {
        List<ItemVenda> itens = new ArrayList<>();
        String sql = "SELECT iv.*, p.nome as produto_nome " +
                    "FROM itens_venda iv " +
                    "LEFT JOIN produtos p ON iv.produto_id = p.id " +
                    "WHERE iv.venda_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, vendaId);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ItemVenda item = new ItemVenda();
                item.setId(rs.getInt("id"));
                item.setVendaId(rs.getInt("venda_id"));
                item.setProdutoId((Integer) rs.getObject("produto_id"));
                item.setProdutoNome(rs.getString("produto_nome"));
                item.setQuantidade(rs.getInt("quantidade"));
                item.setPrecoUnitario(rs.getDouble("preco_unitario"));
                item.setSubtotal(rs.getDouble("subtotal"));

                itens.add(item);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar itens da venda: " + e.getMessage());
            e.printStackTrace();
        }

        return itens;
    }

    /**
     * Calcula o total de vendas em um período
     *
     * @param dataInicio Data inicial
     * @param dataFim Data final
     * @return Valor total das vendas
     */
    public double calcularTotalVendasPeriodo(Date dataInicio, Date dataFim) {
        String sql = "SELECT COALESCE(SUM(valor_final), 0) as total " +
                    "FROM vendas " +
                    "WHERE DATE(data_venda) BETWEEN ? AND ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, dataInicio);
            stmt.setDate(2, dataFim);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.err.println("Erro ao calcular total de vendas: " + e.getMessage());
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Extrai um objeto Venda de um ResultSet
     *
     * @param rs ResultSet com os dados
     * @return Objeto Venda preenchido
     * @throws SQLException Se houver erro ao acessar o ResultSet
     */
    private Venda extrairVendaDoResultSet(ResultSet rs) throws SQLException {
        Venda venda = new Venda();
        venda.setId(rs.getInt("id"));
        venda.setClienteId((Integer) rs.getObject("cliente_id"));
        venda.setClienteNome(rs.getString("cliente_nome"));
        venda.setValorTotal(rs.getDouble("valor_total"));
        venda.setDesconto(rs.getDouble("desconto"));
        venda.setValorFinal(rs.getDouble("valor_final"));
        venda.setFormaPagamento(rs.getString("forma_pagamento"));
        venda.setObservacoes(rs.getString("observacoes"));

        Timestamp timestamp = rs.getTimestamp("data_venda");
        if (timestamp != null) {
            venda.setDataVenda(timestamp.toLocalDateTime());
        }

        return venda;
    }
}

