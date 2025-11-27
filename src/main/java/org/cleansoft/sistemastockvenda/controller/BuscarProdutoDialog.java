package org.cleansoft.sistemastockvenda.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import org.cleansoft.sistemastockvenda.dao.ProdutoDAO;
import org.cleansoft.sistemastockvenda.model.Produto;
import org.cleansoft.sistemastockvenda.util.FormatUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dialog customizado para buscar e selecionar produtos
 * Modal moderno e intuitivo para o PDV
 *
 * @author Sistema de Gestão de Vendas
 */
public class BuscarProdutoDialog extends Dialog<Produto> {

    private TextField txtBuscar;
    private ComboBox<String> cmbFiltro;
    private TableView<Produto> tableProdutos;
    private TextField txtQuantidade;
    private Label lblEstoqueInfo;
    private ProdutoDAO produtoDAO;
    private ObservableList<Produto> listaProdutos;
    private Produto produtoSelecionado;

    public BuscarProdutoDialog() {
        produtoDAO = new ProdutoDAO();
        listaProdutos = FXCollections.observableArrayList();

        configurarDialog();
        criarInterface();
        carregarProdutos();
    }

    private void configurarDialog() {
        setTitle("🔍 Buscar Produto");
        setHeaderText("Selecione um produto para adicionar ao carrinho");
        initModality(Modality.APPLICATION_MODAL);
        setResizable(true);
        getDialogPane().setPrefSize(800, 600);

        // Botões
        ButtonType btnAdicionar = new ButtonType("➕ Adicionar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(btnAdicionar, btnCancelar);

        // Desabilita botão adicionar inicialmente
        getDialogPane().lookupButton(btnAdicionar).setDisable(true);

        // Resultado
        setResultConverter(buttonType -> {
            if (buttonType == btnAdicionar && produtoSelecionado != null) {
                try {
                    int quantidade = Integer.parseInt(txtQuantidade.getText());
                    if (quantidade > 0 && quantidade <= produtoSelecionado.getQuantidadeEstoque()) {
                        // Cria um produto temporário com a quantidade solicitada
                        Produto resultado = new Produto();
                        resultado.setId(produtoSelecionado.getId());
                        resultado.setNome(produtoSelecionado.getNome());
                        resultado.setPrecoVenda(produtoSelecionado.getPrecoVenda());
                        resultado.setQuantidadeEstoque(quantidade); // Usa este campo para passar a quantidade
                        return resultado;
                    }
                } catch (NumberFormatException e) {
                    // Quantidade inválida
                }
            }
            return null;
        });
    }

    private void criarInterface() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: #ecf0f1;");

        // ========== PAINEL DE BUSCA ==========
        VBox panelBusca = new VBox(10);
        panelBusca.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        Label lblTituloBusca = new Label("🔎 PESQUISAR");
        lblTituloBusca.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox boxBusca = new HBox(10);
        txtBuscar = new TextField();
        txtBuscar.setPromptText("Digite o nome, código ou categoria...");
        txtBuscar.setStyle("-fx-font-size: 13; -fx-pref-height: 35;");
        HBox.setHgrow(txtBuscar, Priority.ALWAYS);

        cmbFiltro = new ComboBox<>();
        cmbFiltro.setItems(FXCollections.observableArrayList("Todos", "Nome", "Categoria", "Código"));
        cmbFiltro.setValue("Todos");
        cmbFiltro.setPrefWidth(120);
        cmbFiltro.setStyle("-fx-font-size: 12;");

        Button btnLimpar = new Button("🔄");
        btnLimpar.setStyle("-fx-font-size: 14; -fx-pref-width: 40; -fx-pref-height: 35;");
        btnLimpar.setTooltip(new Tooltip("Limpar busca"));
        btnLimpar.setOnAction(e -> {
            txtBuscar.clear();
            carregarProdutos();
        });

        boxBusca.getChildren().addAll(txtBuscar, cmbFiltro, btnLimpar);
        panelBusca.getChildren().addAll(lblTituloBusca, boxBusca);

        // Listener para busca em tempo real
        txtBuscar.textProperty().addListener((obs, old, newVal) -> buscarProduto());
        cmbFiltro.valueProperty().addListener((obs, old, newVal) -> buscarProduto());

        // ========== TABELA DE PRODUTOS ==========
        VBox panelTabela = new VBox(10);
        panelTabela.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        VBox.setVgrow(panelTabela, Priority.ALWAYS);

        Label lblTituloTabela = new Label("📦 PRODUTOS DISPONÍVEIS");
        lblTituloTabela.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        tableProdutos = new TableView<>();
        tableProdutos.setItems(listaProdutos);
        tableProdutos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tableProdutos, Priority.ALWAYS);

        // Colunas
        TableColumn<Produto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(param -> new javafx.beans.property.SimpleIntegerProperty(param.getValue().getId()).asObject());
        colId.setPrefWidth(60);

        TableColumn<Produto, String> colNome = new TableColumn<>("Produto");
        colNome.setCellValueFactory(param -> new javafx.beans.property.SimpleStringProperty(param.getValue().getNome()));
        colNome.setPrefWidth(250);

        TableColumn<Produto, String> colCategoria = new TableColumn<>("Categoria");
        colCategoria.setCellValueFactory(param -> new javafx.beans.property.SimpleStringProperty(param.getValue().getCategoriaNome()));
        colCategoria.setPrefWidth(150);

        TableColumn<Produto, String> colPreco = new TableColumn<>("Preço");
        colPreco.setCellValueFactory(param -> new javafx.beans.property.SimpleStringProperty(
            FormatUtil.formatCurrency(param.getValue().getPrecoVenda())
        ));
        colPreco.setPrefWidth(100);

        TableColumn<Produto, Integer> colEstoque = new TableColumn<>("Estoque");
        colEstoque.setCellValueFactory(param -> new javafx.beans.property.SimpleIntegerProperty(param.getValue().getQuantidadeEstoque()).asObject());
        colEstoque.setPrefWidth(80);
        colEstoque.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    Produto produto = getTableView().getItems().get(getIndex());
                    if (item <= produto.getEstoqueMinimo()) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (item <= produto.getEstoqueMinimo() * 2) {
                        setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });

        tableProdutos.getColumns().addAll(colId, colNome, colCategoria, colPreco, colEstoque);

        // Seleção
        tableProdutos.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            produtoSelecionado = newVal;
            atualizarPainelQuantidade();
        });

        // Double click para selecionar rapidamente
        tableProdutos.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && produtoSelecionado != null) {
                if (validarQuantidade()) {
                    setResult(produtoSelecionado);
                    close();
                }
            }
        });

        panelTabela.getChildren().addAll(lblTituloTabela, tableProdutos);

        // ========== PAINEL DE QUANTIDADE ==========
        VBox panelQuantidade = new VBox(10);
        panelQuantidade.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");

        Label lblTituloQtd = new Label("📊 QUANTIDADE");
        lblTituloQtd.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox boxQuantidade = new HBox(10);
        boxQuantidade.setStyle("-fx-alignment: center-left;");

        Button btnMenos = new Button("➖");
        btnMenos.setStyle("-fx-font-size: 16; -fx-pref-width: 40; -fx-pref-height: 40; -fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        btnMenos.setOnAction(e -> {
            try {
                int qtd = Integer.parseInt(txtQuantidade.getText());
                if (qtd > 1) {
                    txtQuantidade.setText(String.valueOf(qtd - 1));
                }
            } catch (NumberFormatException ex) {
                txtQuantidade.setText("1");
            }
        });

        txtQuantidade = new TextField("1");
        txtQuantidade.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-alignment: center; -fx-pref-width: 100; -fx-pref-height: 40;");
        txtQuantidade.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*")) {
                txtQuantidade.setText(old);
            }
            atualizarPainelQuantidade();
        });

        Button btnMais = new Button("➕");
        btnMais.setStyle("-fx-font-size: 16; -fx-pref-width: 40; -fx-pref-height: 40; -fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");
        btnMais.setOnAction(e -> {
            try {
                int qtd = Integer.parseInt(txtQuantidade.getText());
                if (produtoSelecionado != null && qtd < produtoSelecionado.getQuantidadeEstoque()) {
                    txtQuantidade.setText(String.valueOf(qtd + 1));
                }
            } catch (NumberFormatException ex) {
                txtQuantidade.setText("1");
            }
        });

        lblEstoqueInfo = new Label("Selecione um produto");
        lblEstoqueInfo.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d; -fx-padding: 0 0 0 10;");

        boxQuantidade.getChildren().addAll(btnMenos, txtQuantidade, btnMais, lblEstoqueInfo);
        panelQuantidade.getChildren().addAll(lblTituloQtd, boxQuantidade);

        // ========== DICA ==========
        Label lblDica = new Label("💡 Dica: Dê duplo clique no produto para adicionar rapidamente com a quantidade selecionada");
        lblDica.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11; -fx-font-style: italic; -fx-padding: 5;");

        content.getChildren().addAll(panelBusca, panelTabela, panelQuantidade, lblDica);
        getDialogPane().setContent(content);

        // Estilo dos botões
        getDialogPane().lookupButton(getDialogPane().getButtonTypes().get(0)).setStyle(
            "-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 10 20;"
        );
    }

    private void carregarProdutos() {
        List<Produto> produtos = produtoDAO.listarTodos();
        listaProdutos.setAll(produtos);
    }

    private void buscarProduto() {
        String termo = txtBuscar.getText().trim().toLowerCase();
        String filtro = cmbFiltro.getValue();

        if (termo.isEmpty()) {
            carregarProdutos();
            return;
        }

        List<Produto> todosOsProdutos = produtoDAO.listarTodos();
        List<Produto> produtosFiltrados = new ArrayList<>();

        for (Produto p : todosOsProdutos) {
            boolean match = switch (filtro) {
                case "Nome" -> p.getNome().toLowerCase().contains(termo);
                case "Categoria" -> p.getCategoriaNome() != null && p.getCategoriaNome().toLowerCase().contains(termo);
                case "Código" -> String.valueOf(p.getId()).contains(termo);
                default -> p.getNome().toLowerCase().contains(termo) ||
                        (p.getCategoriaNome() != null && p.getCategoriaNome().toLowerCase().contains(termo)) ||
                        String.valueOf(p.getId()).contains(termo);
            };

            if (match) {
                produtosFiltrados.add(p);
            }
        }

        listaProdutos.setAll(produtosFiltrados);
    }

    private void atualizarPainelQuantidade() {
        Button btnAdicionar = (Button) getDialogPane().lookupButton(getDialogPane().getButtonTypes().get(0));

        if (produtoSelecionado == null) {
            lblEstoqueInfo.setText("Selecione um produto");
            lblEstoqueInfo.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d; -fx-padding: 0 0 0 10;");
            btnAdicionar.setDisable(true);
            return;
        }

        if (produtoSelecionado.getQuantidadeEstoque() <= 0) {
            lblEstoqueInfo.setText("❌ SEM ESTOQUE");
            lblEstoqueInfo.setStyle("-fx-font-size: 12; -fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-padding: 0 0 0 10;");
            btnAdicionar.setDisable(true);
            txtQuantidade.setText("0");
            return;
        }

        btnAdicionar.setDisable(!validarQuantidade());

        int estoque = produtoSelecionado.getQuantidadeEstoque();
        lblEstoqueInfo.setText("✅ Disponível: " + estoque + " un.");

        if (estoque <= produtoSelecionado.getEstoqueMinimo()) {
            lblEstoqueInfo.setStyle("-fx-font-size: 12; -fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-padding: 0 0 0 10;");
        } else if (estoque <= produtoSelecionado.getEstoqueMinimo() * 2) {
            lblEstoqueInfo.setStyle("-fx-font-size: 12; -fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-padding: 0 0 0 10;");
        } else {
            lblEstoqueInfo.setStyle("-fx-font-size: 12; -fx-text-fill: #27ae60; -fx-font-weight: bold; -fx-padding: 0 0 0 10;");
        }
    }

    private boolean validarQuantidade() {
        if (produtoSelecionado == null) return false;

        try {
            int quantidade = Integer.parseInt(txtQuantidade.getText());
            return quantidade > 0 && quantidade <= produtoSelecionado.getQuantidadeEstoque();
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Retorna a quantidade selecionada
     */
    public int getQuantidadeSelecionada() {
        try {
            return Integer.parseInt(txtQuantidade.getText());
        } catch (NumberFormatException e) {
            return 1;
        }
    }
}

