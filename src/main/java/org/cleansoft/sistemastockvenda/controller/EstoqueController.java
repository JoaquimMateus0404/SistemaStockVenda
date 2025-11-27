package org.cleansoft.sistemastockvenda.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import org.cleansoft.sistemastockvenda.dao.ProdutoDAO;
import org.cleansoft.sistemastockvenda.model.Produto;
import org.cleansoft.sistemastockvenda.util.AlertUtil;
import org.cleansoft.sistemastockvenda.util.FormatUtil;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller para gerenciar o Estoque de Produtos
 * Controla visualização, ajustes e alertas de estoque
 *
 * @author Sistema de Gestão de Vendas
 */
public class EstoqueController {

    // ========== COMPONENTES FXML ==========

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroStatus;
    @FXML private ComboBox<String> cmbFiltroCategoria;

    @FXML private TableView<Produto> tableEstoque;
    @FXML private TableColumn<Produto, Integer> colId;
    @FXML private TableColumn<Produto, String> colNome;
    @FXML private TableColumn<Produto, String> colCategoria;
    @FXML private TableColumn<Produto, Integer> colEstoqueAtual;
    @FXML private TableColumn<Produto, Integer> colEstoqueMinimo;
    @FXML private TableColumn<Produto, String> colStatus;
    @FXML private TableColumn<Produto, Double> colValorEstoque;

    @FXML private Button btnAjustarEstoque;
    @FXML private Button btnAtualizar;

    // Cards de estatísticas
    @FXML private Label lblTotalProdutos;
    @FXML private Label lblEstoqueBaixo;
    @FXML private Label lblSemEstoque;
    @FXML private Label lblValorTotal;

    // ========== ATRIBUTOS ==========

    private ProdutoDAO produtoDAO;
    private ObservableList<Produto> listaProdutos;
    private Produto produtoSelecionado;

    // ========== INICIALIZAÇÃO ==========

    /**
     * Inicializa o controller
     */
    @FXML
    private void initialize() {
        produtoDAO = new ProdutoDAO();
        listaProdutos = FXCollections.observableArrayList();

        configurarTabela();
        configurarFiltros();
        configurarListeners();

        carregarProdutos();
        atualizarEstatisticas();
    }

    /**
     * Configura a tabela de estoque
     */
    private void configurarTabela() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoriaNome"));
        colEstoqueAtual.setCellValueFactory(new PropertyValueFactory<>("quantidadeEstoque"));
        colEstoqueMinimo.setCellValueFactory(new PropertyValueFactory<>("estoqueMinimo"));

        // Coluna de Status com cores
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableView().getItems().size() <= getIndex()) {
                    setText(null);
                    setStyle("");
                } else {
                    Produto produto = getTableView().getItems().get(getIndex());
                    int estoque = produto.getQuantidadeEstoque();
                    int minimo = produto.getEstoqueMinimo();

                    if (estoque == 0) {
                        setText("❌ SEM ESTOQUE");
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-background-color: #fadbd8;");
                    } else if (estoque <= minimo) {
                        setText("⚠️ ESTOQUE BAIXO");
                        setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold; -fx-background-color: #fdebd0;");
                    } else if (estoque <= minimo * 2) {
                        setText("⚡ ATENÇÃO");
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-background-color: #fef5e7;");
                    } else {
                        setText("✅ ESTOQUE OK");
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-background-color: #d5f4e6;");
                    }
                }
            }
        });

        // Coluna de Estoque Atual com cores
        colEstoqueAtual.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    Produto produto = getTableView().getItems().get(getIndex());

                    if (item == 0) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 14;");
                    } else if (item <= produto.getEstoqueMinimo()) {
                        setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold; -fx-font-size: 14;");
                    } else if (item <= produto.getEstoqueMinimo() * 2) {
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 14;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-font-size: 14;");
                    }
                }
            }
        });

        // Coluna de Valor do Estoque
        colValorEstoque.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableView().getItems().size() <= getIndex()) {
                    setText(null);
                } else {
                    Produto produto = getTableView().getItems().get(getIndex());
                    double valorTotal = produto.getQuantidadeEstoque() * produto.getPrecoCusto();
                    setText(FormatUtil.formatCurrency(valorTotal));
                }
            }
        });

        tableEstoque.setItems(listaProdutos);

        // Listener de seleção
        tableEstoque.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, newVal) -> {
                produtoSelecionado = newVal;
                btnAjustarEstoque.setDisable(produtoSelecionado == null);
            }
        );

        // Double click para ajustar estoque
        tableEstoque.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && produtoSelecionado != null) {
                abrirDialogAjusteEstoque();
            }
        });

        btnAjustarEstoque.setDisable(true);
    }

    /**
     * Configura os filtros
     */
    private void configurarFiltros() {
        // Filtro de Status
        cmbFiltroStatus.setItems(FXCollections.observableArrayList(
            "Todos",
            "✅ Estoque OK",
            "⚡ Atenção",
            "⚠️ Estoque Baixo",
            "❌ Sem Estoque"
        ));
        cmbFiltroStatus.setValue("Todos");

        // Filtro de Categoria - será preenchido dinamicamente
        cmbFiltroCategoria.setPromptText("Todas as categorias");
    }

    /**
     * Configura os listeners
     */
    private void configurarListeners() {
        // Busca em tempo real
        txtBuscar.textProperty().addListener((obs, old, newVal) -> filtrarProdutos());

        // Filtros
        cmbFiltroStatus.valueProperty().addListener((obs, old, newVal) -> filtrarProdutos());
        cmbFiltroCategoria.valueProperty().addListener((obs, old, newVal) -> filtrarProdutos());
    }

    // ========== CARREGAMENTO E FILTROS ==========

    /**
     * Carrega todos os produtos
     */
    private void carregarProdutos() {
        List<Produto> produtos = produtoDAO.listarTodos();
        listaProdutos.setAll(produtos);

        // Atualiza categorias no filtro
        atualizarFiltroCategorias(produtos);
    }

    /**
     * Atualiza o combo de categorias
     */
    private void atualizarFiltroCategorias(List<Produto> produtos) {
        List<String> categorias = produtos.stream()
            .map(Produto::getCategoriaNome)
            .filter(cat -> cat != null && !cat.isEmpty())
            .distinct()
            .sorted()
            .collect(Collectors.toList());

        categorias.add(0, "Todas");
        cmbFiltroCategoria.setItems(FXCollections.observableArrayList(categorias));
        cmbFiltroCategoria.setValue("Todas");
    }

    /**
     * Filtra os produtos conforme critérios
     */
    private void filtrarProdutos() {
        String busca = txtBuscar.getText().toLowerCase().trim();
        String status = cmbFiltroStatus.getValue();
        String categoria = cmbFiltroCategoria.getValue();

        List<Produto> todosProdutos = produtoDAO.listarTodos();
        List<Produto> produtosFiltrados = todosProdutos.stream()
            .filter(p -> {
                // Filtro de busca
                boolean matchBusca = busca.isEmpty() ||
                    p.getNome().toLowerCase().contains(busca) ||
                    String.valueOf(p.getId()).contains(busca);

                // Filtro de status
                boolean matchStatus = true;
                if (status != null && !status.equals("Todos")) {
                    int estoque = p.getQuantidadeEstoque();
                    int minimo = p.getEstoqueMinimo();

                    matchStatus = switch (status) {
                        case "❌ Sem Estoque" -> estoque == 0;
                        case "⚠️ Estoque Baixo" -> estoque > 0 && estoque <= minimo;
                        case "⚡ Atenção" -> estoque > minimo && estoque <= minimo * 2;
                        case "✅ Estoque OK" -> estoque > minimo * 2;
                        default -> true;
                    };
                }

                // Filtro de categoria
                boolean matchCategoria = categoria == null ||
                    categoria.equals("Todas") ||
                    (p.getCategoriaNome() != null && p.getCategoriaNome().equals(categoria));

                return matchBusca && matchStatus && matchCategoria;
            })
            .collect(Collectors.toList());

        listaProdutos.setAll(produtosFiltrados);
        atualizarEstatisticas();
    }

    /**
     * Atualiza as estatísticas
     */
    private void atualizarEstatisticas() {
        List<Produto> todosProdutos = produtoDAO.listarTodos();

        int total = todosProdutos.size();
        long estoqueBaixo = todosProdutos.stream()
            .filter(p -> p.getQuantidadeEstoque() > 0 && p.getQuantidadeEstoque() <= p.getEstoqueMinimo())
            .count();
        long semEstoque = todosProdutos.stream()
            .filter(p -> p.getQuantidadeEstoque() == 0)
            .count();
        double valorTotal = todosProdutos.stream()
            .mapToDouble(p -> p.getQuantidadeEstoque() * p.getPrecoCusto())
            .sum();

        lblTotalProdutos.setText(String.valueOf(total));
        lblEstoqueBaixo.setText(String.valueOf(estoqueBaixo));
        lblSemEstoque.setText(String.valueOf(semEstoque));
        lblValorTotal.setText(FormatUtil.formatCurrency(valorTotal));
    }

    // ========== AÇÕES ==========

    /**
     * Atualiza a lista de produtos
     */
    @FXML
    private void atualizar() {
        carregarProdutos();
        filtrarProdutos();
        AlertUtil.showInfo("Atualizado", "Lista de estoque atualizada com sucesso!");
    }

    /**
     * Abre dialog para ajustar estoque
     */
    @FXML
    private void abrirDialogAjusteEstoque() {
        if (produtoSelecionado == null) {
            AlertUtil.showWarning("Atenção", "Selecione um produto para ajustar o estoque.");
            return;
        }

        Dialog<AjusteEstoque> dialog = new Dialog<>();
        dialog.setTitle("Ajustar Estoque");
        dialog.setHeaderText("Produto: " + produtoSelecionado.getNome() + "\nEstoque Atual: " + produtoSelecionado.getQuantidadeEstoque());

        // Botões
        ButtonType btnConfirmar = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnConfirmar, ButtonType.CANCEL);

        // Formulário
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        ComboBox<String> cmbTipo = new ComboBox<>();
        cmbTipo.setItems(FXCollections.observableArrayList("Entrada", "Saída"));
        cmbTipo.setValue("Entrada");
        cmbTipo.setPrefWidth(200);

        TextField txtQuantidade = new TextField();
        txtQuantidade.setPromptText("Quantidade");
        txtQuantidade.setPrefWidth(200);

        TextArea txtMotivo = new TextArea();
        txtMotivo.setPromptText("Motivo do ajuste (opcional)");
        txtMotivo.setPrefRowCount(3);
        txtMotivo.setWrapText(true);

        // Preview do novo estoque
        Label lblPreview = new Label("Novo estoque: " + produtoSelecionado.getQuantidadeEstoque());
        lblPreview.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Atualiza preview quando mudar
        txtQuantidade.textProperty().addListener((obs, old, newVal) -> {
            try {
                int qtd = Integer.parseInt(newVal);
                int novoEstoque = cmbTipo.getValue().equals("Entrada")
                    ? produtoSelecionado.getQuantidadeEstoque() + qtd
                    : produtoSelecionado.getQuantidadeEstoque() - qtd;

                lblPreview.setText("Novo estoque: " + novoEstoque);

                if (novoEstoque < 0) {
                    lblPreview.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
                } else if (novoEstoque <= produtoSelecionado.getEstoqueMinimo()) {
                    lblPreview.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
                } else {
                    lblPreview.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
                }
            } catch (NumberFormatException e) {
                lblPreview.setText("Novo estoque: " + produtoSelecionado.getQuantidadeEstoque());
                lblPreview.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
            }
        });

        cmbTipo.valueProperty().addListener((obs, old, newVal) -> {
            txtQuantidade.setText(txtQuantidade.getText()); // Trigger update
        });

        grid.add(new Label("Tipo de Ajuste:"), 0, 0);
        grid.add(cmbTipo, 1, 0);
        grid.add(new Label("Quantidade:"), 0, 1);
        grid.add(txtQuantidade, 1, 1);
        grid.add(new Label("Motivo:"), 0, 2);
        grid.add(txtMotivo, 1, 2);
        grid.add(lblPreview, 0, 3, 2, 1);

        dialog.getDialogPane().setContent(grid);

        // Resultado
        dialog.setResultConverter(buttonType -> {
            if (buttonType == btnConfirmar) {
                try {
                    int quantidade = Integer.parseInt(txtQuantidade.getText());
                    if (quantidade <= 0) {
                        AlertUtil.showWarning("Quantidade Inválida", "A quantidade deve ser maior que zero.");
                        return null;
                    }

                    boolean isEntrada = cmbTipo.getValue().equals("Entrada");
                    String motivo = txtMotivo.getText().trim();

                    return new AjusteEstoque(isEntrada, quantidade, motivo);
                } catch (NumberFormatException e) {
                    AlertUtil.showError("Erro", "Quantidade inválida.");
                    return null;
                }
            }
            return null;
        });

        Optional<AjusteEstoque> result = dialog.showAndWait();
        result.ifPresent(ajuste -> {
            int novoEstoque;
            if (ajuste.isEntrada) {
                novoEstoque = produtoSelecionado.getQuantidadeEstoque() + ajuste.quantidade;
            } else {
                novoEstoque = produtoSelecionado.getQuantidadeEstoque() - ajuste.quantidade;
                if (novoEstoque < 0) {
                    AlertUtil.showError("Erro", "Estoque não pode ficar negativo!");
                    return;
                }
            }

            // Atualiza no banco
            produtoSelecionado.setQuantidadeEstoque(novoEstoque);
            if (produtoDAO.atualizar(produtoSelecionado)) {
                String tipo = ajuste.isEntrada ? "Entrada" : "Saída";
                AlertUtil.showSuccess(
                    "Estoque ajustado com sucesso!\n\n" +
                    "Tipo: " + tipo + "\n" +
                    "Quantidade: " + ajuste.quantidade + "\n" +
                    "Novo estoque: " + novoEstoque
                );

                carregarProdutos();
                filtrarProdutos();
            } else {
                AlertUtil.showError("Erro", "Erro ao ajustar estoque.");
            }
        });
    }

    /**
     * Classe auxiliar para armazenar dados de ajuste
     */
    private static class AjusteEstoque {
        boolean isEntrada;
        int quantidade;
        String motivo;

        public AjusteEstoque(boolean isEntrada, int quantidade, String motivo) {
            this.isEntrada = isEntrada;
            this.quantidade = quantidade;
            this.motivo = motivo;
        }
    }

    /**
     * Exporta relatório de estoque
     */
    @FXML
    private void exportarRelatorio() {
        AlertUtil.showInfo("Em Desenvolvimento",
            "Funcionalidade de exportação de relatório em desenvolvimento.\n\n" +
            "Em breve você poderá exportar para PDF e Excel.");
    }
}

