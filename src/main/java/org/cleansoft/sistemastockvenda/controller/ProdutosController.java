package org.cleansoft.sistemastockvenda.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.cleansoft.sistemastockvenda.dao.CategoriaDAO;
import org.cleansoft.sistemastockvenda.dao.FornecedorDAO;
import org.cleansoft.sistemastockvenda.dao.ProdutoDAO;
import org.cleansoft.sistemastockvenda.model.Categoria;
import org.cleansoft.sistemastockvenda.model.Fornecedor;
import org.cleansoft.sistemastockvenda.model.Produto;
import org.cleansoft.sistemastockvenda.util.AlertUtil;
import org.cleansoft.sistemastockvenda.util.FormatUtil;

/**
 * Controller para gerenciar Produtos
 * Permite cadastrar, editar, excluir e buscar produtos
 *
 * @author Sistema de Gestão de Vendas
 */
public class ProdutosController {

    // ========== COMPONENTES FXML ==========

    @FXML private TextField txtNome;
    @FXML private TextArea txtDescricao;
    @FXML private TextField txtPrecoCusto;
    @FXML private TextField txtPrecoVenda;
    @FXML private TextField txtQuantidade;
    @FXML private TextField txtEstoqueMinimo;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private ComboBox<Fornecedor> cmbFornecedor;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Produto> tableProdutos;
    @FXML private TableColumn<Produto, Integer> colId;
    @FXML private TableColumn<Produto, String> colNome;
    @FXML private TableColumn<Produto, String> colCategoria;
    @FXML private TableColumn<Produto, Double> colPrecoVenda;
    @FXML private TableColumn<Produto, Integer> colEstoque;
    @FXML private TableColumn<Produto, Integer> colStatus;

    @FXML private Button btnNovo;
    @FXML private Button btnSalvar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private Button btnExcluir;

    // ========== ATRIBUTOS ==========

    private ProdutoDAO produtoDAO;
    private CategoriaDAO categoriaDAO;
    private FornecedorDAO fornecedorDAO;
    private ObservableList<Produto> listaProdutos;
    private Produto produtoSelecionado;
    private boolean modoEdicao = false;

    // ========== INICIALIZAÇÃO ==========

    /**
     * Inicializa o controller
     */
    @FXML
    private void initialize() {
        // Inicializa os DAOs
        produtoDAO = new ProdutoDAO();
        categoriaDAO = new CategoriaDAO();
        fornecedorDAO = new FornecedorDAO();

        // Configura a tabela
        configurarTabela();

        // Carrega os dados
        carregarCategorias();
        carregarFornecedores();
        carregarProdutos();

        // Configura listener de busca
        txtBuscar.textProperty().addListener((obs, old, newVal) -> buscarProduto());

        // Configura seleção na tabela
        tableProdutos.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, newVal) -> {
                produtoSelecionado = newVal;
                habilitarBotoes();
            }
        );

        // Inicia pronto para cadastrar novo produto
        setModoEdicao();
        modoEdicao = false;
    }

    /**
     * Configura as colunas da tabela
     */
    private void configurarTabela() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoriaNome"));
        colPrecoVenda.setCellValueFactory(new PropertyValueFactory<>("precoVenda"));
        colEstoque.setCellValueFactory(new PropertyValueFactory<>("quantidadeEstoque"));

        // Formata o preço de venda
        colPrecoVenda.setCellFactory(col -> new TableCell<Produto, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(FormatUtil.formatCurrency(item));
                }
            }
        });

        // Coluna de status (estoque baixo ou ok)
        colStatus.setCellValueFactory(new PropertyValueFactory<>("quantidadeEstoque"));
        colStatus.setCellFactory(col -> new TableCell<Produto, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Produto produto = getTableView().getItems().get(getIndex());
                    if (produto.isEstoqueBaixo()) {
                        setText("BAIXO");
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else {
                        setText("OK");
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    // ========== CARREGAMENTO DE DADOS ==========

    /**
     * Carrega todos os produtos do banco de dados
     */
    private void carregarProdutos() {
        listaProdutos = FXCollections.observableArrayList(produtoDAO.listarTodos());
        tableProdutos.setItems(listaProdutos);
    }

    /**
     * Carrega as categorias no ComboBox
     */
    private void carregarCategorias() {
        ObservableList<Categoria> categorias = FXCollections.observableArrayList(categoriaDAO.listarTodos());
        cmbCategoria.setItems(categorias);
    }

    /**
     * Carrega os fornecedores no ComboBox
     */
    private void carregarFornecedores() {
        ObservableList<Fornecedor> fornecedores = FXCollections.observableArrayList(fornecedorDAO.listarTodos());
        cmbFornecedor.setItems(fornecedores);
    }

    // ========== AÇÕES DOS BOTÕES ==========

    /**
     * Prepara o formulário para novo produto
     */
    @FXML
    private void handleNovo() {
        limparCampos();
        setModoEdicao();
        modoEdicao = false;
        txtNome.requestFocus();
    }

    /**
     * Salva o produto (novo ou editado)
     */
    @FXML
    private void handleSalvar() {
        // Valida os campos
        if (!validarCampos()) {
            return;
        }

        // Cria o produto com os dados do formulário
        Produto produto = modoEdicao ? produtoSelecionado : new Produto();
        preencherProdutoComDadosFormulario(produto);

        // Salva no banco
        boolean sucesso;
        if (modoEdicao) {
            sucesso = produtoDAO.atualizar(produto);
        } else {
            sucesso = produtoDAO.inserir(produto);
        }

        if (sucesso) {
            AlertUtil.showOperationSuccess(modoEdicao ? "Atualização" : "Cadastro");
            carregarProdutos();
            setModoVisualizacao();
            limparCampos();
        } else {
            AlertUtil.showError("Erro", "Não foi possível salvar o produto.");
        }
    }

    /**
     * Cancela a operação atual
     */
    @FXML
    private void handleCancelar() {
        limparCampos();
        setModoVisualizacao();
    }

    /**
     * Prepara o formulário para editar o produto selecionado
     */
    @FXML
    private void handleEditar() {
        if (produtoSelecionado == null) {
            AlertUtil.showWarning("Nenhuma seleção", "Selecione um produto para editar.");
            return;
        }

        preencherFormularioComProduto(produtoSelecionado);
        setModoEdicao();
        modoEdicao = true;
        txtNome.requestFocus();
    }

    /**
     * Exclui o produto selecionado
     */
    @FXML
    private void handleExcluir() {
        if (produtoSelecionado == null) {
            AlertUtil.showWarning("Nenhuma seleção", "Selecione um produto para excluir.");
            return;
        }

        boolean confirmacao = AlertUtil.showConfirmation(
            "Confirmar Exclusão",
            "Deseja realmente excluir o produto '" + produtoSelecionado.getNome() + "'?"
        );

        if (confirmacao) {
            if (produtoDAO.excluir(produtoSelecionado.getId())) {
                AlertUtil.showOperationSuccess("Exclusão");
                carregarProdutos();
                limparCampos();
            } else {
                AlertUtil.showError("Erro", "Não foi possível excluir o produto.");
            }
        }
    }

    // ========== BUSCA ==========

    /**
     * Busca produtos por nome
     */
    private void buscarProduto() {
        String termo = txtBuscar.getText().trim();

        if (termo.isEmpty()) {
            carregarProdutos();
        } else {
            listaProdutos = FXCollections.observableArrayList(produtoDAO.buscarPorNome(termo));
            tableProdutos.setItems(listaProdutos);
        }
    }

    // ========== MÉTODOS AUXILIARES ==========

    /**
     * Valida os campos do formulário
     */
    private boolean validarCampos() {
        if (txtNome.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Campo obrigatório", "Informe o nome do produto.");
            txtNome.requestFocus();
            return false;
        }

        if (txtPrecoCusto.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Campo obrigatório", "Informe o preço de custo.");
            txtPrecoCusto.requestFocus();
            return false;
        }

        if (txtPrecoVenda.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Campo obrigatório", "Informe o preço de venda.");
            txtPrecoVenda.requestFocus();
            return false;
        }

        if (txtQuantidade.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Campo obrigatório", "Informe a quantidade em estoque.");
            txtQuantidade.requestFocus();
            return false;
        }

        if (txtEstoqueMinimo.getText().trim().isEmpty()) {
            AlertUtil.showWarning("Campo obrigatório", "Informe o estoque mínimo.");
            txtEstoqueMinimo.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Preenche o objeto Produto com os dados do formulário
     */
    private void preencherProdutoComDadosFormulario(Produto produto) {
        produto.setNome(txtNome.getText().trim());
        produto.setDescricao(txtDescricao.getText().trim());
        produto.setPrecoCusto(FormatUtil.parseDouble(txtPrecoCusto.getText()));
        produto.setPrecoVenda(FormatUtil.parseDouble(txtPrecoVenda.getText()));
        produto.setQuantidadeEstoque(Integer.parseInt(txtQuantidade.getText().trim()));
        produto.setEstoqueMinimo(Integer.parseInt(txtEstoqueMinimo.getText().trim()));

        if (cmbCategoria.getValue() != null) {
            produto.setCategoriaId(cmbCategoria.getValue().getId());
        }

        if (cmbFornecedor.getValue() != null) {
            produto.setFornecedorId(cmbFornecedor.getValue().getId());
        }
    }

    /**
     * Preenche o formulário com os dados do produto
     */
    private void preencherFormularioComProduto(Produto produto) {
        txtNome.setText(produto.getNome());
        txtDescricao.setText(produto.getDescricao());
        txtPrecoCusto.setText(String.valueOf(produto.getPrecoCusto()));
        txtPrecoVenda.setText(String.valueOf(produto.getPrecoVenda()));
        txtQuantidade.setText(String.valueOf(produto.getQuantidadeEstoque()));
        txtEstoqueMinimo.setText(String.valueOf(produto.getEstoqueMinimo()));

        // Seleciona a categoria
        if (produto.getCategoriaId() != null) {
            cmbCategoria.getItems().stream()
                .filter(c -> c.getId() == produto.getCategoriaId())
                .findFirst()
                .ifPresent(cmbCategoria::setValue);
        }

        // Seleciona o fornecedor
        if (produto.getFornecedorId() != null) {
            cmbFornecedor.getItems().stream()
                .filter(f -> f.getId() == produto.getFornecedorId())
                .findFirst()
                .ifPresent(cmbFornecedor::setValue);
        }
    }

    /**
     * Limpa todos os campos do formulário
     */
    private void limparCampos() {
        txtNome.clear();
        txtDescricao.clear();
        txtPrecoCusto.clear();
        txtPrecoVenda.clear();
        txtQuantidade.clear();
        txtEstoqueMinimo.clear();
        cmbCategoria.setValue(null);
        cmbFornecedor.setValue(null);
        tableProdutos.getSelectionModel().clearSelection();
        produtoSelecionado = null;
    }

    /**
     * Habilita/desabilita botões conforme o contexto
     */
    private void habilitarBotoes() {
        boolean temSelecao = produtoSelecionado != null;
        btnEditar.setDisable(!temSelecao);
        btnExcluir.setDisable(!temSelecao);
    }

    /**
     * Ativa o modo de edição (habilita campos)
     */
    private void setModoEdicao() {
        txtNome.setDisable(false);
        txtDescricao.setDisable(false);
        txtPrecoCusto.setDisable(false);
        txtPrecoVenda.setDisable(false);
        txtQuantidade.setDisable(false);
        txtEstoqueMinimo.setDisable(false);
        cmbCategoria.setDisable(false);
        cmbFornecedor.setDisable(false);

        btnSalvar.setDisable(false);
        btnCancelar.setDisable(false);
        btnNovo.setDisable(true);
        btnEditar.setDisable(true);
        btnExcluir.setDisable(true);
    }

    /**
     * Ativa o modo de visualização (desabilita campos)
     */
    private void setModoVisualizacao() {
        txtNome.setDisable(true);
        txtDescricao.setDisable(true);
        txtPrecoCusto.setDisable(true);
        txtPrecoVenda.setDisable(true);
        txtQuantidade.setDisable(true);
        txtEstoqueMinimo.setDisable(true);
        cmbCategoria.setDisable(true);
        cmbFornecedor.setDisable(true);

        btnSalvar.setDisable(true);
        btnCancelar.setDisable(true);
        btnNovo.setDisable(false);
        habilitarBotoes();
    }
}

