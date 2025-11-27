package org.cleansoft.sistemastockvenda.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.cleansoft.sistemastockvenda.dao.UsuarioDAO;
import org.cleansoft.sistemastockvenda.model.Usuario;
import org.cleansoft.sistemastockvenda.util.AlertUtil;
import org.cleansoft.sistemastockvenda.util.SessionManager;

/**
 * Controller para a tela de Login
 * Gerencia a autenticação de usuários no sistema
 *
 * @author Sistema de Gestão de Vendas
 */
public class LoginController {

    // ========== COMPONENTES FXML ==========

    @FXML
    private TextField txtUsuario;

    @FXML
    private PasswordField txtSenha;

    @FXML
    private Button btnEntrar;

    @FXML
    private Button btnSair;

    // ========== ATRIBUTOS ==========

    private UsuarioDAO usuarioDAO;

    // ========== INICIALIZAÇÃO ==========

    /**
     * Inicializa o controller
     * Chamado automaticamente após o carregamento do FXML
     */
    @FXML
    private void initialize() {
        usuarioDAO = new UsuarioDAO();

        // Adiciona listener para pressionar Enter no campo senha
        txtSenha.setOnAction(event -> handleEntrar());
    }

    // ========== MANIPULADORES DE EVENTOS ==========

    /**
     * Manipula o clique no botão Entrar
     * Valida credenciais e abre o sistema principal
     */
    @FXML
    private void handleEntrar() {
        // Obtém os valores dos campos
        String usuario = txtUsuario.getText().trim();
        String senha = txtSenha.getText();

        // Valida se os campos foram preenchidos
        if (usuario.isEmpty()) {
            AlertUtil.showWarning("Campo obrigatório", "Por favor, informe o usuário.");
            txtUsuario.requestFocus();
            return;
        }

        if (senha.isEmpty()) {
            AlertUtil.showWarning("Campo obrigatório", "Por favor, informe a senha.");
            txtSenha.requestFocus();
            return;
        }

        // Tenta autenticar o usuário
        Usuario usuarioAutenticado = usuarioDAO.autenticar(usuario, senha);

        if (usuarioAutenticado != null) {
            // Salva o usuário na sessão
            SessionManager.getInstance().setUsuarioLogado(usuarioAutenticado);

            // Abre a tela principal
            abrirTelaPrincipal();

        } else {
            // Credenciais inválidas
            AlertUtil.showError("Erro de autenticação",
                "Usuário ou senha incorretos.\nVerifique suas credenciais e tente novamente.");
            txtSenha.clear();
            txtUsuario.requestFocus();
        }
    }

    /**
     * Manipula o clique no botão Sair
     * Fecha a aplicação
     */
    @FXML
    private void handleSair() {
        // Confirma se deseja sair
        boolean confirmacao = AlertUtil.showConfirmation(
            "Sair do Sistema",
            "Deseja realmente sair do sistema?"
        );

        if (confirmacao) {
            System.exit(0);
        }
    }

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Abre a tela principal do sistema
     */
    private void abrirTelaPrincipal() {
        try {
            // Carrega o FXML da tela principal
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
            Parent root = loader.load();

            // Cria nova cena
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            // Obtém o palco atual e troca a cena
            Stage stage = (Stage) btnEntrar.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Sistema de Gestão de Vendas - Dashboard");
            stage.setMaximized(true);
            stage.centerOnScreen();

        } catch (Exception e) {
            System.err.println("Erro ao abrir tela principal: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.showError("Erro", "Não foi possível abrir a tela principal do sistema.");
        }
    }
}

