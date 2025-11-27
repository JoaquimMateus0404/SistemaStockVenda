package org.cleansoft.sistemastockvenda.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.cleansoft.sistemastockvenda.util.AlertUtil;
import org.cleansoft.sistemastockvenda.util.SessionManager;

/**
 * Controller para o Dashboard (Tela Principal)
 * Gerencia a navegação entre os módulos do sistema
 *
 * @author Sistema de Gestão de Vendas
 */
public class DashboardController {

    // ========== COMPONENTES FXML ==========

    @FXML
    private BorderPane rootPane;

    @FXML
    private Label lblUsuario;

    @FXML
    private Label lblNivelAcesso;

    // ========== INICIALIZAÇÃO ==========

    /**
     * Inicializa o dashboard
     * Exibe informações do usuário logado
     */
    @FXML
    private void initialize() {
        carregarInformacoesUsuario();
        // Carrega a tela inicial (pode ser vendas ou produtos)
        handleNovaVenda();
    }

    /**
     * Carrega as informações do usuário logado no cabeçalho
     */
    private void carregarInformacoesUsuario() {
        if (SessionManager.getInstance().isLoggedIn()) {
            lblUsuario.setText(SessionManager.getInstance().getUsuarioLogado().getNome());
            lblNivelAcesso.setText(SessionManager.getInstance().getUsuarioLogado().getNivelAcesso().name());
        }
    }

    // ========== NAVEGAÇÃO ==========

    /**
     * Carrega uma view no painel central
     *
     * @param fxmlPath Caminho do arquivo FXML
     */
    private void carregarView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            rootPane.setCenter(view);
        } catch (Exception e) {
            System.err.println("Erro ao carregar view: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.showError("Erro", "Não foi possível carregar a tela solicitada.");
        }
    }

    // ========== MENU VENDAS ==========

    /**
     * Abre a tela de Nova Venda
     */
    @FXML
    private void handleNovaVenda() {
        carregarView("/fxml/NovaVenda.fxml");
    }

    /**
     * Abre a tela de Histórico de Vendas
     */
    @FXML
    private void handleHistoricoVendas() {
        carregarView("/fxml/HistoricoVendas.fxml");
    }

    // ========== MENU PRODUTOS ==========

    /**
     * Abre a tela de Gerenciamento de Produtos
     */
    @FXML
    private void handleProdutos() {
        carregarView("/fxml/Produtos.fxml");
    }

    /**
     * Abre a tela de Gerenciamento de Categorias
     */
    @FXML
    private void handleCategorias() {
        carregarView("/fxml/Categorias.fxml");
    }

    /**
     * Abre a tela de Alerta de Estoque Baixo
     */
    @FXML
    private void handleEstoqueBaixo() {
        carregarView("/fxml/Estoque.fxml");
    }

    // ========== MENU CADASTROS ==========

    /**
     * Abre a tela de Gerenciamento de Clientes
     */
    @FXML
    private void handleClientes() {
        carregarView("/fxml/Clientes.fxml");
    }

    /**
     * Abre a tela de Gerenciamento de Fornecedores
     */
    @FXML
    private void handleFornecedores() {
        carregarView("/fxml/Fornecedores.fxml");
    }

    // ========== MENU RELATÓRIOS ==========

    /**
     * Abre a tela de Relatórios
     */
    @FXML
    private void handleRelatorios() {
        carregarView("/fxml/Relatorios.fxml");
    }

    // ========== MENU SISTEMA ==========

    /**
     * Abre a tela de Gerenciamento de Usuários (apenas administrador)
     */
    @FXML
    private void handleUsuarios() {
        // Verifica se é administrador
        if (!SessionManager.getInstance().isAdministrador()) {
            AlertUtil.showWarning("Acesso Negado",
                "Apenas administradores podem acessar o gerenciamento de usuários.");
            return;
        }
        carregarView("/fxml/Usuarios.fxml");
    }

    /**
     * Realiza logout do sistema
     */
    @FXML
    private void handleSair() {
        boolean confirmacao = AlertUtil.showConfirmation(
            "Sair do Sistema",
            "Deseja realmente sair do sistema?"
        );

        if (confirmacao) {
            // Limpa a sessão
            SessionManager.getInstance().logout();

            // Volta para a tela de login
            voltarParaLogin();
        }
    }

    /**
     * Volta para a tela de login
     */
    private void voltarParaLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Login.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            Stage stage = (Stage) rootPane.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Sistema de Gestão de Vendas - Login");
            stage.setResizable(false);
            stage.centerOnScreen();

        } catch (Exception e) {
            System.err.println("Erro ao voltar para login: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Abre a janela Sobre o Sistema
     */
    @FXML
    private void handleSobre() {
        AlertUtil.showInfo("Sobre o Sistema",
            "Sistema de Gestão de Controlo e Vendas\n\n" +
            "Versão: 1.0\n" +
            "Desenvolvido para pequenos negócios\n\n" +
            "Recursos:\n" +
            "- Controle de Estoque\n" +
            "- Gestão de Vendas\n" +
            "- Cadastro de Clientes e Fornecedores\n" +
            "- Relatórios Gerenciais\n" +
            "- Alertas de Estoque Baixo");
    }
}

