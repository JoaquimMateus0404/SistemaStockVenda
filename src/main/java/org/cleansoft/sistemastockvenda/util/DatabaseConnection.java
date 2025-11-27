package org.cleansoft.sistemastockvenda.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe utilitária para gerenciar a conexão com o banco de dados MySQL
 * Implementa o padrão Singleton para garantir uma única instância da conexão
 *
 * @author Sistema de Gestão de Vendas
 */
public class DatabaseConnection {

    // ========== CONFIGURAÇÕES DO BANCO DE DADOS ==========

    /** URL de conexão com o banco de dados */
    private static final String URL = "jdbc:mysql://172.19.90.62:3306/sistema_vendas";

    /** Usuário do banco de dados */
    private static final String USER = "wslmysql";

    /** Senha do banco de dados */
    private static final String PASSWORD = "000404@Dg";

    /** Driver JDBC do MySQL */
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    /** Instância única da conexão (Singleton) */
    private static Connection connection = null;

    // ========== CONSTRUTOR PRIVADO ==========

    /**
     * Construtor privado para evitar instanciação
     */
    private DatabaseConnection() {
    }

    // ========== MÉTODOS PÚBLICOS ==========

    /**
     * Obtém a conexão com o banco de dados
     * Se não existir conexão ativa, cria uma nova
     *
     * @return Objeto Connection para manipulação do banco
     * @throws SQLException Se houver erro na conexão
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Verifica se a conexão é nula ou está fechada
            if (connection == null || connection.isClosed()) {
                // Carrega o driver JDBC do MySQL
                Class.forName(DRIVER);

                // Estabelece a conexão com o banco de dados
                connection = DriverManager.getConnection(URL, USER, PASSWORD);

                System.out.println("Conexão com banco de dados estabelecida com sucesso!");
            }

            return connection;

        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC não encontrado: " + e.getMessage());
            throw new SQLException("Driver JDBC não encontrado", e);
        } catch (SQLException e) {
            System.err.println("Erro ao conectar com o banco de dados: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Fecha a conexão com o banco de dados
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexão com banco de dados fechada.");
            }
        } catch (SQLException e) {
            System.err.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }

    /**
     * Testa a conexão com o banco de dados
     *
     * @return true se conseguir conectar, false caso contrário
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Falha no teste de conexão: " + e.getMessage());
            return false;
        }
    }
}

