package org.cleansoft.sistemastockvenda.dao;

import org.cleansoft.sistemastockvenda.model.Categoria;
import org.cleansoft.sistemastockvenda.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO para gerenciar operações de Categoria no banco de dados
 *
 * @author Sistema de Gestão de Vendas
 */
public class CategoriaDAO {

    /**
     * Insere uma nova categoria no banco de dados
     *
     * @param categoria Categoria a ser inserida
     * @return true se inserida com sucesso
     */
    public boolean inserir(Categoria categoria) {
        String sql = "INSERT INTO categorias (nome, descricao) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, categoria.getNome());
            stmt.setString(2, categoria.getDescricao());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    categoria.setId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Erro ao inserir categoria: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Atualiza uma categoria existente
     *
     * @param categoria Categoria com dados atualizados
     * @return true se atualizada com sucesso
     */
    public boolean atualizar(Categoria categoria) {
        String sql = "UPDATE categorias SET nome = ?, descricao = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categoria.getNome());
            stmt.setString(2, categoria.getDescricao());
            stmt.setInt(3, categoria.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar categoria: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Exclui uma categoria do banco de dados
     *
     * @param id ID da categoria
     * @return true se excluída com sucesso
     */
    public boolean excluir(int id) {
        String sql = "DELETE FROM categorias WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir categoria: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Busca uma categoria por ID
     *
     * @param id ID da categoria
     * @return Categoria encontrada ou null
     */
    public Categoria buscarPorId(int id) {
        String sql = "SELECT * FROM categorias WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairCategoriaDoResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar categoria: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Lista todas as categorias
     *
     * @return Lista de categorias
     */
    public List<Categoria> listarTodos() {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT * FROM categorias ORDER BY nome";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                categorias.add(extrairCategoriaDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar categorias: " + e.getMessage());
            e.printStackTrace();
        }

        return categorias;
    }

    /**
     * Extrai um objeto Categoria de um ResultSet
     *
     * @param rs ResultSet com os dados
     * @return Objeto Categoria preenchido
     * @throws SQLException Se houver erro ao acessar o ResultSet
     */
    private Categoria extrairCategoriaDoResultSet(ResultSet rs) throws SQLException {
        Categoria categoria = new Categoria();
        categoria.setId(rs.getInt("id"));
        categoria.setNome(rs.getString("nome"));
        categoria.setDescricao(rs.getString("descricao"));

        Timestamp timestamp = rs.getTimestamp("data_cadastro");
        if (timestamp != null) {
            categoria.setDataCadastro(timestamp.toLocalDateTime());
        }

        return categoria;
    }
}

