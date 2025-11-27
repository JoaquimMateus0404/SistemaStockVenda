package org.cleansoft.sistemastockvenda.dao;

import org.cleansoft.sistemastockvenda.model.Fornecedor;
import org.cleansoft.sistemastockvenda.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO para gerenciar operações de Fornecedor no banco de dados
 *
 * @author Sistema de Gestão de Vendas
 */
public class FornecedorDAO {

    /**
     * Insere um novo fornecedor no banco de dados
     *
     * @param fornecedor Fornecedor a ser inserido
     * @return true se inserido com sucesso
     */
    public boolean inserir(Fornecedor fornecedor) {
        String sql = "INSERT INTO fornecedores (nome, telefone, email, endereco) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, fornecedor.getNome());
            stmt.setString(2, fornecedor.getTelefone());
            stmt.setString(3, fornecedor.getEmail());
            stmt.setString(4, fornecedor.getEndereco());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    fornecedor.setId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Erro ao inserir fornecedor: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Atualiza um fornecedor existente
     *
     * @param fornecedor Fornecedor com dados atualizados
     * @return true se atualizado com sucesso
     */
    public boolean atualizar(Fornecedor fornecedor) {
        String sql = "UPDATE fornecedores SET nome = ?, telefone = ?, email = ?, endereco = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fornecedor.getNome());
            stmt.setString(2, fornecedor.getTelefone());
            stmt.setString(3, fornecedor.getEmail());
            stmt.setString(4, fornecedor.getEndereco());
            stmt.setInt(5, fornecedor.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar fornecedor: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Exclui um fornecedor do banco de dados
     *
     * @param id ID do fornecedor
     * @return true se excluído com sucesso
     */
    public boolean excluir(int id) {
        String sql = "DELETE FROM fornecedores WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir fornecedor: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Busca um fornecedor por ID
     *
     * @param id ID do fornecedor
     * @return Fornecedor encontrado ou null
     */
    public Fornecedor buscarPorId(int id) {
        String sql = "SELECT * FROM fornecedores WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairFornecedorDoResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar fornecedor: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Lista todos os fornecedores
     *
     * @return Lista de fornecedores
     */
    public List<Fornecedor> listarTodos() {
        List<Fornecedor> fornecedores = new ArrayList<>();
        String sql = "SELECT * FROM fornecedores ORDER BY nome";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                fornecedores.add(extrairFornecedorDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar fornecedores: " + e.getMessage());
            e.printStackTrace();
        }

        return fornecedores;
    }

    /**
     * Busca fornecedores por nome
     *
     * @param nome Nome ou parte do nome
     * @return Lista de fornecedores encontrados
     */
    public List<Fornecedor> buscarPorNome(String nome) {
        List<Fornecedor> fornecedores = new ArrayList<>();
        String sql = "SELECT * FROM fornecedores WHERE nome LIKE ? ORDER BY nome";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + nome + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                fornecedores.add(extrairFornecedorDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar fornecedores por nome: " + e.getMessage());
            e.printStackTrace();
        }

        return fornecedores;
    }

    /**
     * Extrai um objeto Fornecedor de um ResultSet
     *
     * @param rs ResultSet com os dados
     * @return Objeto Fornecedor preenchido
     * @throws SQLException Se houver erro ao acessar o ResultSet
     */
    private Fornecedor extrairFornecedorDoResultSet(ResultSet rs) throws SQLException {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(rs.getInt("id"));
        fornecedor.setNome(rs.getString("nome"));
        fornecedor.setTelefone(rs.getString("telefone"));
        fornecedor.setEmail(rs.getString("email"));
        fornecedor.setEndereco(rs.getString("endereco"));

        Timestamp timestamp = rs.getTimestamp("data_cadastro");
        if (timestamp != null) {
            fornecedor.setDataCadastro(timestamp.toLocalDateTime());
        }

        return fornecedor;
    }
}

