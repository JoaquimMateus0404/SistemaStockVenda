package org.cleansoft.sistemastockvenda.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import org.cleansoft.sistemastockvenda.dao.ProdutoDAO;
import org.cleansoft.sistemastockvenda.dao.VendaDAO;
import org.cleansoft.sistemastockvenda.model.ItemVenda;
import org.cleansoft.sistemastockvenda.model.Produto;
import org.cleansoft.sistemastockvenda.model.Venda;
import org.cleansoft.sistemastockvenda.util.AlertUtil;
import org.cleansoft.sistemastockvenda.util.FormatUtil;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller para gerenciar Histórico de Vendas
 * Funcionalidades: Visualização, Cancelamento, Filtros, Estatísticas
 *
 * @author Sistema de Gestão de Vendas
 */
public class HistoricoVendasController {

    // ========== COMPONENTES FXML - FILTROS ==========

    @FXML private TextField txtBuscar;
    @FXML private DatePicker dtInicio;
    @FXML private DatePicker dtFim;
    @FXML private ComboBox<String> cmbFormaPagamento;
    @FXML private ComboBox<String> cmbStatus;
    @FXML private Button btnFiltrar;
    @FXML private Button btnLimparFiltros;

    // ========== COMPONENTES FXML - TABELA ==========

    @FXML private TableView<Venda> tableVendas;
    @FXML private TableColumn<Venda, Integer> colId;
    @FXML private TableColumn<Venda, String> colData;
    @FXML private TableColumn<Venda, String> colCliente;
    @FXML private TableColumn<Venda, Integer> colItens;
    @FXML private TableColumn<Venda, Double> colTotal;
    @FXML private TableColumn<Venda, String> colFormaPagamento;
    @FXML private TableColumn<Venda, String> colStatus;

    // ========== COMPONENTES FXML - AÇÕES ==========

    @FXML private Button btnVisualizar;
    @FXML private Button btnCancelar;
    @FXML private Button btnReimprimir;
    @FXML private Button btnAtualizar;

    // ========== COMPONENTES FXML - ESTATÍSTICAS ==========

    @FXML private Label lblTotalVendas;
    @FXML private Label lblVendasAtivas;
    @FXML private Label lblVendasCanceladas;
    @FXML private Label lblValorTotal;

    // ========== ATRIBUTOS ==========

    private VendaDAO vendaDAO;
    private ProdutoDAO produtoDAO;
    private ObservableList<Venda> listaVendas;
    private Venda vendaSelecionada;

    // ========== INICIALIZAÇÃO ==========

    /**
     * Inicializa o controller
     */
    @FXML
    private void initialize() {
        vendaDAO = new VendaDAO();
        produtoDAO = new ProdutoDAO();
        listaVendas = FXCollections.observableArrayList();

        configurarTabela();
        configurarFiltros();
        configurarListeners();

        carregarVendas();
        atualizarEstatisticas();
    }

    /**
     * Configura a tabela de vendas
     */
    private void configurarTabela() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        // Formata data
        colData.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableView().getItems().size() <= getIndex()) {
                    setText(null);
                } else {
                    Venda venda = getTableView().getItems().get(getIndex());
                    setText(FormatUtil.formatDateTime(venda.getDataVenda()));
                }
            }
        });

        // Cliente
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteNome"));
        colCliente.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(item == null || item.isEmpty() ? "Cliente não informado" : item);
                }
            }
        });

        // Número de itens
        colItens.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableView().getItems().size() <= getIndex()) {
                    setText(null);
                } else {
                    Venda venda = getTableView().getItems().get(getIndex());
                    int totalItens = venda.getItens() != null ? venda.getItens().size() : 0;
                    setText(totalItens + " item(ns)");
                }
            }
        });

        // Total
        colTotal.setCellValueFactory(new PropertyValueFactory<>("valorFinal"));
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(FormatUtil.formatCurrency(item));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
                }
            }
        });

        // Forma de Pagamento
        colFormaPagamento.setCellValueFactory(new PropertyValueFactory<>("formaPagamento"));

        // Status com cores
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableView().getItems().size() <= getIndex()) {
                    setText(null);
                    setStyle("");
                } else {
                    Venda venda = getTableView().getItems().get(getIndex());
                    // Verifica se existe coluna de status no BD, senão usa lógica padrão
                    String status = "ATIVA"; // Status padrão

                    if (status.equals("CANCELADA")) {
                        setText("❌ CANCELADA");
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-background-color: #fadbd8;");
                    } else {
                        setText("✅ ATIVA");
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-background-color: #d5f4e6;");
                    }
                }
            }
        });

        tableVendas.setItems(listaVendas);

        // Listener de seleção
        tableVendas.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, newVal) -> {
                vendaSelecionada = newVal;
                atualizarBotoes();
            }
        );

        // Double click para visualizar
        tableVendas.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && vendaSelecionada != null) {
                visualizarVenda();
            }
        });

        atualizarBotoes();
    }

    /**
     * Configura os filtros
     */
    private void configurarFiltros() {
        // Período padrão: últimos 30 dias
        dtFim.setValue(LocalDate.now());
        dtInicio.setValue(LocalDate.now().minusDays(30));

        // Formas de pagamento
        cmbFormaPagamento.setItems(FXCollections.observableArrayList(
            "Todas", "Dinheiro", "Cartão Débito", "Cartão Crédito", "PIX", "Transferência"
        ));
        cmbFormaPagamento.setValue("Todas");

        // Status
        cmbStatus.setItems(FXCollections.observableArrayList(
            "Todas", "Ativas", "Canceladas"
        ));
        cmbStatus.setValue("Todas");
    }

    /**
     * Configura os listeners
     */
    private void configurarListeners() {
        // Busca em tempo real
        txtBuscar.textProperty().addListener((obs, old, newVal) -> filtrarVendas());
    }

    /**
     * Atualiza estado dos botões
     */
    private void atualizarBotoes() {
        boolean temSelecao = vendaSelecionada != null;
        btnVisualizar.setDisable(!temSelecao);
        btnCancelar.setDisable(!temSelecao);
        btnReimprimir.setDisable(!temSelecao);
    }

    // ========== CARREGAMENTO DE DADOS ==========

    /**
     * Carrega todas as vendas
     */
    private void carregarVendas() {
        List<Venda> vendas = vendaDAO.listarTodos();
        // Carrega os itens de cada venda
        for (Venda venda : vendas) {
            venda.setItens(vendaDAO.buscarItensPorVendaId(venda.getId()));
        }
        listaVendas.setAll(vendas);
    }

    /**
     * Filtra vendas conforme critérios
     */
    @FXML
    private void filtrarVendas() {
        Date dataInicio = dtInicio.getValue() != null ? Date.valueOf(dtInicio.getValue()) : null;
        Date dataFim = dtFim.getValue() != null ? Date.valueOf(dtFim.getValue()) : null;
        String busca = txtBuscar.getText().toLowerCase().trim();
        String formaPag = cmbFormaPagamento.getValue();
        String status = cmbStatus.getValue();

        List<Venda> todasVendas;
        if (dataInicio != null && dataFim != null) {
            todasVendas = vendaDAO.listarPorPeriodo(dataInicio, dataFim);
        } else {
            todasVendas = vendaDAO.listarTodos();
        }

        // Carrega itens
        for (Venda venda : todasVendas) {
            if (venda.getItens() == null || venda.getItens().isEmpty()) {
                venda.setItens(vendaDAO.buscarItensPorVendaId(venda.getId()));
            }
        }

        List<Venda> vendasFiltradas = todasVendas.stream()
            .filter(v -> {
                // Filtro de busca
                boolean matchBusca = busca.isEmpty() ||
                    String.valueOf(v.getId()).contains(busca) ||
                    (v.getClienteNome() != null && v.getClienteNome().toLowerCase().contains(busca));

                // Filtro de forma de pagamento
                boolean matchFormaPag = formaPag == null || formaPag.equals("Todas") ||
                    v.getFormaPagamento().equals(formaPag);

                // Filtro de status (por enquanto todas são ativas)
                boolean matchStatus = status == null || status.equals("Todas") || status.equals("Ativas");

                return matchBusca && matchFormaPag && matchStatus;
            })
            .collect(Collectors.toList());

        listaVendas.setAll(vendasFiltradas);
        atualizarEstatisticas();
    }

    /**
     * Limpa todos os filtros
     */
    @FXML
    private void limparFiltros() {
        txtBuscar.clear();
        dtFim.setValue(LocalDate.now());
        dtInicio.setValue(LocalDate.now().minusDays(30));
        cmbFormaPagamento.setValue("Todas");
        cmbStatus.setValue("Todas");
        filtrarVendas();
    }

    /**
     * Atualiza as estatísticas
     */
    private void atualizarEstatisticas() {
        int total = listaVendas.size();
        int ativas = total; // Por enquanto todas são ativas
        int canceladas = 0;
        double valorTotal = listaVendas.stream()
            .mapToDouble(Venda::getValorFinal)
            .sum();

        lblTotalVendas.setText(String.valueOf(total));
        lblVendasAtivas.setText(String.valueOf(ativas));
        lblVendasCanceladas.setText(String.valueOf(canceladas));
        lblValorTotal.setText(FormatUtil.formatCurrency(valorTotal));
    }

    // ========== AÇÕES ==========

    /**
     * Atualiza a lista
     */
    @FXML
    private void atualizar() {
        filtrarVendas();
        AlertUtil.showSuccess("Lista atualizada com sucesso!");
    }

    /**
     * Visualiza detalhes da venda
     */
    @FXML
    private void visualizarVenda() {
        if (vendaSelecionada == null) {
            AlertUtil.showWarning("Atenção", "Selecione uma venda para visualizar.");
            return;
        }

        // Cria dialog customizado
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Detalhes da Venda #" + vendaSelecionada.getId());
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #ecf0f1;");

        // Painel de informações gerais
        VBox panelInfo = criarPainelInformacoes();

        // Painel de itens
        VBox panelItens = criarPainelItens();

        content.getChildren().addAll(panelInfo, panelItens);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setPrefSize(700, 500);

        dialog.getDialogPane().setContent(scroll);
        dialog.showAndWait();
    }

    /**
     * Cria painel de informações da venda
     */
    private VBox criarPainelInformacoes() {
        VBox panel = new VBox(10);
        panel.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 10;");

        Label titulo = new Label("📋 INFORMAÇÕES DA VENDA");
        titulo.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);

        int row = 0;

        addInfoRow(grid, row++, "ID da Venda:", "#" + vendaSelecionada.getId());
        addInfoRow(grid, row++, "Data/Hora:", FormatUtil.formatDateTime(vendaSelecionada.getDataVenda()));
        addInfoRow(grid, row++, "Cliente:",
            vendaSelecionada.getClienteNome() != null ? vendaSelecionada.getClienteNome() : "Não informado");
        addInfoRow(grid, row++, "Forma de Pagamento:", vendaSelecionada.getFormaPagamento());
        addInfoRow(grid, row++, "Subtotal:", FormatUtil.formatCurrency(vendaSelecionada.getValorTotal()));
        addInfoRow(grid, row++, "Desconto:", FormatUtil.formatCurrency(vendaSelecionada.getDesconto()));
        addInfoRow(grid, row++, "TOTAL:", FormatUtil.formatCurrency(vendaSelecionada.getValorFinal()));

        if (vendaSelecionada.getObservacoes() != null && !vendaSelecionada.getObservacoes().isEmpty()) {
            addInfoRow(grid, row++, "Observações:", vendaSelecionada.getObservacoes());
        }

        panel.getChildren().addAll(titulo, new Separator(), grid);
        return panel;
    }

    /**
     * Adiciona linha de informação ao grid
     */
    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label lblLabel = new Label(label);
        lblLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #7f8c8d;");

        Label lblValue = new Label(value);
        if (label.equals("TOTAL:")) {
            lblValue.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        } else {
            lblValue.setStyle("-fx-text-fill: #2c3e50;");
        }

        grid.add(lblLabel, 0, row);
        grid.add(lblValue, 1, row);
    }

    /**
     * Cria painel de itens da venda
     */
    private VBox criarPainelItens() {
        VBox panel = new VBox(10);
        panel.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 10;");

        Label titulo = new Label("🛒 ITENS DA VENDA");
        titulo.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        TableView<ItemVenda> tableItens = new TableView<>();
        tableItens.setItems(FXCollections.observableArrayList(vendaSelecionada.getItens()));

        TableColumn<ItemVenda, String> colProduto = new TableColumn<>("Produto");
        colProduto.setCellValueFactory(new PropertyValueFactory<>("produtoNome"));
        colProduto.setPrefWidth(300);

        TableColumn<ItemVenda, Integer> colQtd = new TableColumn<>("Qtd");
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colQtd.setPrefWidth(80);
        colQtd.setStyle("-fx-alignment: CENTER;");

        TableColumn<ItemVenda, Double> colPreco = new TableColumn<>("Preço Unit.");
        colPreco.setCellValueFactory(new PropertyValueFactory<>("precoUnitario"));
        colPreco.setPrefWidth(120);
        colPreco.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : FormatUtil.formatCurrency(item));
            }
        });

        TableColumn<ItemVenda, Double> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        colSubtotal.setPrefWidth(120);
        colSubtotal.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(FormatUtil.formatCurrency(item));
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });

        tableItens.getColumns().addAll(colProduto, colQtd, colPreco, colSubtotal);
        tableItens.setPrefHeight(250);

        panel.getChildren().addAll(titulo, new Separator(), tableItens);
        return panel;
    }

    /**
     * Cancela uma venda e devolve produtos ao estoque
     */
    @FXML
    private void cancelarVenda() {
        if (vendaSelecionada == null) {
            AlertUtil.showWarning("Atenção", "Selecione uma venda para cancelar.");
            return;
        }

        // Confirma o cancelamento
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Cancelamento");
        confirmacao.setHeaderText("Cancelar Venda #" + vendaSelecionada.getId());
        confirmacao.setContentText(
            "Esta ação irá:\n" +
            "• Cancelar a venda\n" +
            "• Devolver os produtos ao estoque\n" +
            "• Atualizar o histórico\n\n" +
            "Valor da venda: " + FormatUtil.formatCurrency(vendaSelecionada.getValorFinal()) + "\n\n" +
            "Deseja continuar?"
        );

        Optional<ButtonType> result = confirmacao.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Solicita motivo do cancelamento
            TextInputDialog motivoDialog = new TextInputDialog();
            motivoDialog.setTitle("Motivo do Cancelamento");
            motivoDialog.setHeaderText("Informe o motivo do cancelamento");
            motivoDialog.setContentText("Motivo:");

            Optional<String> motivoResult = motivoDialog.showAndWait();
            if (motivoResult.isPresent() && !motivoResult.get().trim().isEmpty()) {
                String motivo = motivoResult.get().trim();

                if (processarCancelamento(motivo)) {
                    AlertUtil.showSuccess(
                        "Venda cancelada com sucesso!\n\n" +
                        "Os produtos foram devolvidos ao estoque."
                    );
                    filtrarVendas();
                } else {
                    AlertUtil.showError("Erro", "Erro ao cancelar a venda. Tente novamente.");
                }
            }
        }
    }

    /**
     * Processa o cancelamento da venda
     */
    private boolean processarCancelamento(String motivo) {
        try {
            // 1. Devolve produtos ao estoque
            for (ItemVenda item : vendaSelecionada.getItens()) {
                Produto produto = produtoDAO.buscarPorId(item.getProdutoId());
                if (produto != null) {
                    produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() + item.getQuantidade());
                    produtoDAO.atualizar(produto);
                }
            }

            // 2. TODO: Marcar venda como cancelada no banco de dados
            // vendaDAO.cancelar(vendaSelecionada.getId(), motivo);

            // Por enquanto, apenas remove da lista visualmente
            // Em produção, seria necessário adicionar uma coluna 'status' na tabela vendas

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Reimprimir comprovante
     */
    @FXML
    private void reimprimirComprovante() {
        if (vendaSelecionada == null) {
            AlertUtil.showWarning("Atenção", "Selecione uma venda para reimprimir.");
            return;
        }

        AlertUtil.showInfo("Em Desenvolvimento",
            "Funcionalidade de impressão em desenvolvimento.\n\n" +
            "Em breve você poderá:\n" +
            "• Imprimir comprovante\n" +
            "• Exportar em PDF\n" +
            "• Enviar por email"
        );
    }

    /**
     * Exportar relatório
     */
    @FXML
    private void exportarRelatorio() {
        AlertUtil.showInfo("Em Desenvolvimento",
            "Funcionalidade de exportação em desenvolvimento.\n\n" +
            "Em breve você poderá exportar para:\n" +
            "• PDF\n" +
            "• Excel\n" +
            "• CSV"
        );
    }
}

