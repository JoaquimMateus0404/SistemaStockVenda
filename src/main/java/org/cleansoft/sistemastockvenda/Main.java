package org.cleansoft.sistemastockvenda;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principal da aplicação
 * Responsável por inicializar o sistema JavaFX
 *
 * @author Sistema de Gestão de Vendas
 * @version 1.0
 */
public class Main extends Application {

    /**
     * Método principal de inicialização da interface gráfica
     * Carrega a tela de login como primeira tela do sistema
     *
     * @param primaryStage Janela principal da aplicação
     * @throws Exception Caso haja erro ao carregar o FXML
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        // Carrega o arquivo FXML da tela de login
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/Login.fxml"));

        // Configura a cena com o layout carregado
        Scene scene = new Scene(root);

        // Adiciona folha de estilo CSS para visual moderno
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        // Configura a janela principal
        primaryStage.setTitle("Sistema de Gestão de Vendas");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();

        // Exibe a janela
        primaryStage.show();
    }

    /**
     * Método main - Ponto de entrada da aplicação
     *
     * @param args Argumentos da linha de comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}

