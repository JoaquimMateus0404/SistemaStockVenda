package org.cleansoft.sistemastockvenda.dao;

import org.cleansoft.sistemastockvenda.model.Produto;
import org.cleansoft.sistemastockvenda.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO (Data Access Object) para gerenciar operações de Produto no banco de dados
 * Implementa operações CRUD (Create, Read, Update, Delete)
 *
 * @author Sistema de Gestão de Vendas
 */
public class ProdutoDAO {

    /**
     * Insere um novo produto no banco de dados
     *
     * @param produto Produto a ser inserido
     * @return true se inserido com sucesso, false caso contrário
     */
    public boolean inserir(Produto produto) {
        String sql = "INSERT INTO produtos (nome, descricao, preco_custo, preco_venda, " +
                    "quantidade_estoque, estoque_minimo, categoria_id, fornecedor_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Define os parâmetros da query
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getPrecoCusto());
            stmt.setDouble(4, produto.getPrecoVenda());
            stmt.setInt(5, produto.getQuantidadeEstoque());
            stmt.setInt(6, produto.getEstoqueMinimo());
            stmt.setObject(7, produto.getCategoriaId());
            stmt.setObject(8, produto.getFornecedorId());

            // Executa a inserção
            int rowsAffected = stmt.executeUpdate();

            // Obtém o ID gerado
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    produto.setId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Erro ao inserir produto: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Atualiza um produto existente no banco de dados
     *
     * @param produto Produto com dados atualizados
     * @return true se atualizado com sucesso, false caso contrário
     */
    public boolean atualizar(Produto produto) {
        String sql = "UPDATE produtos SET nome = ?, descricao = ?, preco_custo = ?, " +
                    "preco_venda = ?, quantidade_estoque = ?, estoque_minimo = ?, " +
                    "categoria_id = ?, fornecedor_id = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getDescricao());
            stmt.setDouble(3, produto.getPrecoCusto());
            stmt.setDouble(4, produto.getPrecoVenda());
            stmt.setInt(5, produto.getQuantidadeEstoque());
            stmt.setInt(6, produto.getEstoqueMinimo());
            stmt.setObject(7, produto.getCategoriaId());
            stmt.setObject(8, produto.getFornecedorId());
            stmt.setInt(9, produto.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar produto: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Exclui um produto do banco de dados
     *
     * @param id ID do produto a ser excluído
     * @return true se excluído com sucesso, false caso contrário
     */
    public boolean excluir(int id) {
        String sql = "DELETE FROM produtos WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir produto: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Busca um produto por ID
     *
     * @param id ID do produto
     * @return Produto encontrado ou null
     */
    public Produto buscarPorId(int id) {
        String sql = "SELECT p.*, c.nome as categoria_nome, f.nome as fornecedor_nome " +
                    "FROM produtos p " +
                    "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                    "LEFT JOIN fornecedores f ON p.fornecedor_id = f.id " +
                    "WHERE p.id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairProdutoDoResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar produto: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Lista todos os produtos do banco de dados
     *
     * @return Lista de produtos
     */
    public List<Produto> listarTodos() {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT p.*, c.nome as categoria_nome, f.nome as fornecedor_nome " +
                    "FROM produtos p " +
                    "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                    "LEFT JOIN fornecedores f ON p.fornecedor_id = f.id " +
                    "ORDER BY p.nome";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                produtos.add(extrairProdutoDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos: " + e.getMessage());
            e.printStackTrace();
        }

        return produtos;
    }

    /**
     * Lista produtos com estoque baixo
     *
     * @return Lista de produtos com estoque abaixo do mínimo
     */
    public List<Produto> listarEstoqueBaixo() {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT p.*, c.nome as categoria_nome, f.nome as fornecedor_nome " +
                    "FROM produtos p " +
                    "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                    "LEFT JOIN fornecedores f ON p.fornecedor_id = f.id " +
                    "WHERE p.quantidade_estoque <= p.estoque_minimo " +
                    "ORDER BY p.quantidade_estoque";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                produtos.add(extrairProdutoDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar produtos com estoque baixo: " + e.getMessage());
            e.printStackTrace();
        }

        return produtos;
    }

    /**
     * Atualiza apenas a quantidade em estoque de um produto
     *
     * @param id ID do produto
     * @param novaQuantidade Nova quantidade em estoque
     * @return true se atualizado com sucesso
     */
    public boolean atualizarEstoque(int id, int novaQuantidade) {
        String sql = "UPDATE produtos SET quantidade_estoque = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, novaQuantidade);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar estoque: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Busca produtos por nome (pesquisa parcial)
     *
     * @param nome Nome ou parte do nome do produto
     * @return Lista de produtos encontrados
     */
    public List<Produto> buscarPorNome(String nome) {
        List<Produto> produtos = new ArrayList<>();
        String sql = "SELECT p.*, c.nome as categoria_nome, f.nome as fornecedor_nome " +
                    "FROM produtos p " +
                    "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                    "LEFT JOIN fornecedores f ON p.fornecedor_id = f.id " +
                    "WHERE p.nome LIKE ? " +
                    "ORDER BY p.nome";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nome + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                produtos.add(extrairProdutoDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar produtos por nome: " + e.getMessage());
            e.printStackTrace();
        }

        return produtos;
    }

    /**
     * Extrai um objeto Produto de um ResultSet
     *
     * @param rs ResultSet com os dados
     * @return Objeto Produto preenchido
     * @throws SQLException Se houver erro ao acessar o ResultSet
     */
    private Produto extrairProdutoDoResultSet(ResultSet rs) throws SQLException {
        Produto produto = new Produto();
        produto.setId(rs.getInt("id"));
        produto.setNome(rs.getString("nome"));
        produto.setDescricao(rs.getString("descricao"));
        produto.setPrecoCusto(rs.getDouble("preco_custo"));
        produto.setPrecoVenda(rs.getDouble("preco_venda"));
        produto.setQuantidadeEstoque(rs.getInt("quantidade_estoque"));
        produto.setEstoqueMinimo(rs.getInt("estoque_minimo"));

        // Categoria
        Integer categoriaId = (Integer) rs.getObject("categoria_id");
        produto.setCategoriaId(categoriaId);
        produto.setCategoriaNome(rs.getString("categoria_nome"));

        // Fornecedor
        Integer fornecedorId = (Integer) rs.getObject("fornecedor_id");
        produto.setFornecedorId(fornecedorId);
        produto.setFornecedorNome(rs.getString("fornecedor_nome"));

        // Data de cadastro
        Timestamp timestamp = rs.getTimestamp("data_cadastro");
        if (timestamp != null) {
            produto.setDataCadastro(timestamp.toLocalDateTime());
        }

        return produto;
    }
}

