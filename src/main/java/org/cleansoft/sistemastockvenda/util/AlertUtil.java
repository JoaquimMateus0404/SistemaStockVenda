package org.cleansoft.sistemastockvenda.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

/**
 * Classe utilitaria para exibir alertas e dialogos na aplicacao
 * Facilita a comunicacao com o usuario atraves de mensagens padronizadas
 *
 * @author Sistema de Gestao de Vendas
 */
public class AlertUtil {

    /**
     * Exibe um alerta de informacao
     *
     * @param titulo Titulo do alerta
     * @param mensagem Mensagem a ser exibida
     */
    public static void showInfo(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    /**
     * Exibe um alerta de erro
     *
     * @param titulo Titulo do alerta
     * @param mensagem Mensagem de erro
     */
    public static void showError(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    /**
     * Exibe um alerta de aviso
     *
     * @param titulo Titulo do alerta
     * @param mensagem Mensagem de aviso
     */
    public static void showWarning(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    /**
     * Exibe um dialogo de confirmacao
     *
     * @param titulo Titulo do dialogo
     * @param mensagem Mensagem de confirmacao
     * @return true se o usuario confirmar, false caso contrario
     */
    public static boolean showConfirmation(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Exibe alerta de sucesso
     *
     * @param mensagem Mensagem de sucesso
     */
    public static void showSuccess(String mensagem) {
        showInfo("Sucesso", mensagem);
    }

    /**
     * Exibe alerta de operacao bem-sucedida
     *
     * @param operacao Nome da operacao realizada
     */
    public static void showOperationSuccess(String operacao) {
        showSuccess(operacao + " realizado com sucesso!");
    }
}

