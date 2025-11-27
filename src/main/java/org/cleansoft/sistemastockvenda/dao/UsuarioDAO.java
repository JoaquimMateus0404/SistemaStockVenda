package org.cleansoft.sistemastockvenda.dao;

import org.cleansoft.sistemastockvenda.model.Usuario;
import org.cleansoft.sistemastockvenda.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO para gerenciar operações de Usuário no banco de dados
 *
 * @author Sistema de Gestão de Vendas
 */
public class UsuarioDAO {

    /**
     * Insere um novo usuário no banco de dados
     *
     * @param usuario Usuário a ser inserido
     * @return true se inserido com sucesso
     */
    public boolean inserir(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome, usuario, senha, nivel_acesso, ativo) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getUsuario());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getNivelAcesso().name());
            stmt.setBoolean(5, usuario.isAtivo());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    usuario.setId(rs.getInt(1));
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Erro ao inserir usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Atualiza um usuário existente
     *
     * @param usuario Usuário com dados atualizados
     * @return true se atualizado com sucesso
     */
    public boolean atualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET nome = ?, usuario = ?, senha = ?, nivel_acesso = ?, ativo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getUsuario());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getNivelAcesso().name());
            stmt.setBoolean(5, usuario.isAtivo());
            stmt.setInt(6, usuario.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao atualizar usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Exclui um usuário do banco de dados
     *
     * @param id ID do usuário
     * @return true se excluído com sucesso
     */
    public boolean excluir(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Erro ao excluir usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Busca um usuário por ID
     *
     * @param id ID do usuário
     * @return Usuário encontrado ou null
     */
    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairUsuarioDoResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Lista todos os usuários
     *
     * @return Lista de usuários
     */
    public List<Usuario> listarTodos() {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY nome";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                usuarios.add(extrairUsuarioDoResultSet(rs));
            }

        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários: " + e.getMessage());
            e.printStackTrace();
        }

        return usuarios;
    }

    /**
     * Autentica um usuário no sistema
     * Verifica usuário, senha e se está ativo
     *
     * @param usuario Nome de usuário
     * @param senha Senha do usuário
     * @return Usuário autenticado ou null se falhar
     */
    public Usuario autenticar(String usuario, String senha) {
        String sql = "SELECT * FROM usuarios WHERE usuario = ? AND senha = ? AND ativo = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario);
            stmt.setString(2, senha);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extrairUsuarioDoResultSet(rs);
            }

        } catch (SQLException e) {
            System.err.println("Erro ao autenticar usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Verifica se um nome de usuário já existe no banco
     *
     * @param usuario Nome de usuário
     * @return true se já existe
     */
    public boolean usuarioExiste(String usuario) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE usuario = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, usuario);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Erro ao verificar existência de usuário: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Extrai um objeto Usuario de um ResultSet
     *
     * @param rs ResultSet com os dados
     * @return Objeto Usuario preenchido
     * @throws SQLException Se houver erro ao acessar o ResultSet
     */
    private Usuario extrairUsuarioDoResultSet(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setUsuario(rs.getString("usuario"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setNivelAcesso(Usuario.NivelAcesso.valueOf(rs.getString("nivel_acesso")));
        usuario.setAtivo(rs.getBoolean("ativo"));

        Timestamp timestamp = rs.getTimestamp("data_cadastro");
        if (timestamp != null) {
            usuario.setDataCadastro(timestamp.toLocalDateTime());
        }

        return usuario;
    }
}

