package org.cleansoft.sistemastockvenda.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.cleansoft.sistemastockvenda.dao.ClienteDAO;
import org.cleansoft.sistemastockvenda.dao.ProdutoDAO;
import org.cleansoft.sistemastockvenda.dao.VendaDAO;
import org.cleansoft.sistemastockvenda.model.Cliente;
import org.cleansoft.sistemastockvenda.model.ItemVenda;
import org.cleansoft.sistemastockvenda.model.Produto;
import org.cleansoft.sistemastockvenda.model.Venda;
import org.cleansoft.sistemastockvenda.util.AlertUtil;
import org.cleansoft.sistemastockvenda.util.FormatUtil;

import java.util.ArrayList;
import java.util.Optional;

/**
 * Controller para gerenciar Nova Venda (PDV - Ponto de Venda)
 * Interface moderna de ponto de venda com modal para busca de produtos
 *
 * @author Sistema de Gestão de Vendas
 */
public class NovaVendaController {

    // ========== COMPONENTES FXML - BOTÃO DE BUSCA ==========

    @FXML private Button btnBuscarProduto;

    // ========== COMPONENTES FXML - CARRINHO ==========

    @FXML private TableView<ItemVenda> tableCarrinho;
    @FXML private TableColumn<ItemVenda, String> colItemNome;
    @FXML private TableColumn<ItemVenda, Integer> colItemQtd;
    @FXML private TableColumn<ItemVenda, Double> colItemPreco;
    @FXML private TableColumn<ItemVenda, Double> colItemSubtotal;
    @FXML private Label lblItensCarrinho;

    // ========== COMPONENTES FXML - CLIENTE ==========

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private Button btnNovoCliente;

    // ========== COMPONENTES FXML - PAGAMENTO ==========

    @FXML private Label lblSubtotal;
    @FXML private TextField txtDesconto;
    @FXML private Label lblDesconto;
    @FXML private Label lblTotal;
    @FXML private ComboBox<String> cmbFormaPagamento;
    @FXML private TextArea txtObservacoes;

    // ========== COMPONENTES FXML - AÇÕES ==========

    @FXML private Button btnRemover;
    @FXML private Button btnLimpar;
    @FXML private Button btnFinalizar;

    // ========== ATRIBUTOS ==========

    private ProdutoDAO produtoDAO;
    private ClienteDAO clienteDAO;
    private VendaDAO vendaDAO;
    private ObservableList<ItemVenda> listaItensCarrinho;
    private ItemVenda itemSelecionado;

    private double subtotal = 0.0;
    private double desconto = 0.0;
    private double total = 0.0;

    // ========== INICIALIZAÇÃO ==========

    /**
     * Inicializa o controller
     */
    @FXML
    private void initialize() {
        // Inicializa os DAOs
        produtoDAO = new ProdutoDAO();
        clienteDAO = new ClienteDAO();
        vendaDAO = new VendaDAO();

        // Inicializa as listas
        listaItensCarrinho = FXCollections.observableArrayList();

        // Configura a tabela do carrinho
        configurarTabelaCarrinho();

        // Configura os comboboxes
        configurarComboBoxes();

        // Carrega dados iniciais
        carregarClientes();

        // Configura listeners
        configurarListeners();

        // Configura seleção na tabela do carrinho
        tableCarrinho.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, newVal) -> {
                itemSelecionado = newVal;
                btnRemover.setDisable(itemSelecionado == null);
            }
        );

        // Inicia com botões desabilitados
        btnRemover.setDisable(true);
        btnFinalizar.setDisable(true);

        atualizarContadorItens();
    }

    /**
     * Configura a tabela do carrinho
     */
    private void configurarTabelaCarrinho() {
        colItemNome.setCellValueFactory(new PropertyValueFactory<>("produtoNome"));
        colItemQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colItemPreco.setCellValueFactory(new PropertyValueFactory<>("precoUnitario"));
        colItemSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        // Formata os valores monetários
        colItemPreco.setCellFactory(col -> new TableCell<>() {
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

        colItemSubtotal.setCellFactory(col -> new TableCell<>() {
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

        tableCarrinho.setItems(listaItensCarrinho);
    }

    /**
     * Configura os ComboBoxes
     */
    private void configurarComboBoxes() {
        // ComboBox de forma de pagamento
        cmbFormaPagamento.setItems(FXCollections.observableArrayList(
            "Dinheiro", "Cartão Débito", "Cartão Crédito", "PIX", "Transferência"
        ));
        cmbFormaPagamento.setValue("Dinheiro");

        // ComboBox de clientes
        cmbCliente.setPromptText("Selecione um cliente (opcional)");
        cmbCliente.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Cliente item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Selecione um cliente (opcional)");
                } else {
                    setText(item.getNome());
                }
            }
        });
        cmbCliente.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Cliente item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getNome() + " - " + item.getTelefone());
                }
            }
        });
    }

    /**
     * Configura os listeners
     */
    private void configurarListeners() {
        // Listener para desconto
        txtDesconto.textProperty().addListener((obs, old, newVal) -> calcularTotais());

        // Double click para editar quantidade do item
        tableCarrinho.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && itemSelecionado != null) {
                editarQuantidadeItem();
            }
        });
    }

    // ========== CARREGAMENTO DE DADOS ==========

    /**
     * Carrega todos os clientes
     */
    private void carregarClientes() {
        cmbCliente.setItems(FXCollections.observableArrayList(clienteDAO.listarTodos()));
    }

    // ========== AÇÕES DO CARRINHO ==========

    /**
     * Abre modal para buscar e adicionar produto ao carrinho
     */
    @FXML
    private void abrirBuscaProduto() {
        BuscarProdutoDialog dialog = new BuscarProdutoDialog();
        Optional<Produto> result = dialog.showAndWait();

        result.ifPresent(produto -> {
            int quantidade = produto.getQuantidadeEstoque(); // Quantidade foi passada neste campo

            // Verifica se o produto já está no carrinho
            ItemVenda itemExistente = null;
            for (ItemVenda item : listaItensCarrinho) {
                if (item.getProdutoId().equals(produto.getId())) {
                    itemExistente = item;
                    break;
                }
            }

            if (itemExistente != null) {
                // Atualiza a quantidade do item existente
                itemExistente.setQuantidade(itemExistente.getQuantidade() + quantidade);
                tableCarrinho.refresh();
            } else {
                // Adiciona novo item ao carrinho
                ItemVenda novoItem = new ItemVenda(
                    produto.getId(),
                    produto.getNome(),
                    quantidade,
                    produto.getPrecoVenda()
                );
                listaItensCarrinho.add(novoItem);
            }

            calcularTotais();
            atualizarContadorItens();
        });
    }

    /**
     * Remove item do carrinho
     */
    @FXML
    private void removerDoCarrinho() {
        if (itemSelecionado == null) {
            AlertUtil.showWarning("Atenção", "Selecione um item para remover.");
            return;
        }

        boolean confirmado = AlertUtil.showConfirmation(
            "Confirmar Remoção",
            "Deseja remover este item do carrinho?"
        );

        if (confirmado) {
            listaItensCarrinho.remove(itemSelecionado);
            calcularTotais();
            atualizarContadorItens();
        }
    }

    /**
     * Edita a quantidade de um item
     */
    private void editarQuantidadeItem() {
        if (itemSelecionado == null) {
            return;
        }

        // Busca o produto para verificar estoque
        Produto produto = produtoDAO.buscarPorId(itemSelecionado.getProdutoId());
        if (produto == null) {
            AlertUtil.showError("Erro", "Produto não encontrado.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.valueOf(itemSelecionado.getQuantidade()));
        dialog.setTitle("Editar Quantidade");
        dialog.setHeaderText("Produto: " + itemSelecionado.getProdutoNome());
        dialog.setContentText("Nova quantidade:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int novaQuantidade = Integer.parseInt(result.get());

                if (novaQuantidade <= 0) {
                    AlertUtil.showWarning("Atenção", "Quantidade deve ser maior que zero.");
                    return;
                }

                if (novaQuantidade > produto.getQuantidadeEstoque()) {
                    AlertUtil.showWarning("Estoque Insuficiente",
                        "Estoque disponível: " + produto.getQuantidadeEstoque());
                    return;
                }

                itemSelecionado.setQuantidade(novaQuantidade);
                tableCarrinho.refresh();
                calcularTotais();

            } catch (NumberFormatException e) {
                AlertUtil.showError("Erro", "Quantidade inválida.");
            }
        }
    }

    /**
     * Limpa o carrinho
     */
    @FXML
    private void limparCarrinho() {
        if (listaItensCarrinho.isEmpty()) {
            return;
        }

        boolean confirmado = AlertUtil.showConfirmation(
            "Limpar Carrinho",
            "Deseja remover todos os itens do carrinho?"
        );

        if (confirmado) {
            listaItensCarrinho.clear();
            calcularTotais();
            atualizarContadorItens();
            txtDesconto.clear();
            cmbCliente.setValue(null);
            txtObservacoes.clear();
        }
    }

    // ========== CÁLCULOS ==========

    /**
     * Calcula os totais da venda
     */
    private void calcularTotais() {
        subtotal = 0.0;
        for (ItemVenda item : listaItensCarrinho) {
            subtotal += item.getSubtotal();
        }

        // Calcula desconto
        String descontoStr = txtDesconto.getText().trim();
        try {
            if (!descontoStr.isEmpty()) {
                desconto = Double.parseDouble(descontoStr.replace(",", "."));
                if (desconto < 0) {
                    desconto = 0;
                } else if (desconto > subtotal) {
                    desconto = subtotal;
                    txtDesconto.setText(String.format("%.2f", desconto));
                }
            } else {
                desconto = 0;
            }
        } catch (NumberFormatException e) {
            desconto = 0;
            txtDesconto.setText("0.00");
        }

        total = subtotal - desconto;

        // Atualiza labels
        lblSubtotal.setText(FormatUtil.formatCurrency(subtotal));
        lblDesconto.setText(FormatUtil.formatCurrency(desconto));
        lblTotal.setText(FormatUtil.formatCurrency(total));

        // Habilita/desabilita botão finalizar
        btnFinalizar.setDisable(listaItensCarrinho.isEmpty());
    }

    /**
     * Atualiza o contador de itens no carrinho
     */
    private void atualizarContadorItens() {
        int totalItens = listaItensCarrinho.size();
        int totalQuantidade = listaItensCarrinho.stream()
            .mapToInt(ItemVenda::getQuantidade)
            .sum();

        if (lblItensCarrinho != null) {
            lblItensCarrinho.setText(totalItens + " item(ns) • " + totalQuantidade + " unidade(s)");
        }
    }

    // ========== FINALIZAÇÃO DA VENDA ==========

    /**
     * Finaliza a venda
     */
    @FXML
    private void finalizarVenda() {
        if (listaItensCarrinho.isEmpty()) {
            AlertUtil.showWarning("Carrinho Vazio", "Adicione produtos ao carrinho antes de finalizar.");
            return;
        }

        if (cmbFormaPagamento.getValue() == null) {
            AlertUtil.showWarning("Forma de Pagamento", "Selecione a forma de pagamento.");
            return;
        }

        // Confirma a venda
        boolean confirmado = AlertUtil.showConfirmation(
            "Finalizar Venda",
            "Confirma a finalização da venda no valor de " + FormatUtil.formatCurrency(total) + "?"
        );

        if (!confirmado) {
            return;
        }

        try {
            // Cria a venda
            Venda venda = new Venda();

            // Define o cliente (opcional)
            Cliente clienteSelecionado = cmbCliente.getValue();
            if (clienteSelecionado != null) {
                venda.setClienteId(clienteSelecionado.getId());
                venda.setClienteNome(clienteSelecionado.getNome());
            }

            venda.setValorTotal(subtotal);
            venda.setDesconto(desconto);
            venda.setValorFinal(total);
            venda.setFormaPagamento(cmbFormaPagamento.getValue());
            venda.setObservacoes(txtObservacoes.getText());
            venda.setItens(new ArrayList<>(listaItensCarrinho));

            // Salva a venda no banco de dados
            boolean sucesso = vendaDAO.inserir(venda);

            if (sucesso) {
                AlertUtil.showInfo(
                    "Venda Realizada",
                    "Venda #" + venda.getId() + " finalizada com sucesso!\n\n" +
                    "Total: " + FormatUtil.formatCurrency(total)
                );

                // Limpa o formulário
                limparFormulario();
            } else {
                AlertUtil.showError("Erro", "Erro ao finalizar a venda. Tente novamente.");
            }

        } catch (Exception e) {
            AlertUtil.showError("Erro", "Erro ao processar a venda: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Limpa o formulário
     */
    private void limparFormulario() {
        listaItensCarrinho.clear();
        txtDesconto.clear();
        txtObservacoes.clear();
        cmbCliente.setValue(null);
        cmbFormaPagamento.setValue("Dinheiro");
        calcularTotais();
        atualizarContadorItens();
    }

    // ========== AÇÕES ADICIONAIS ==========

    /**
     * Abre tela para cadastrar novo cliente
     */
    @FXML
    private void cadastrarNovoCliente() {
        // Diálogo simples para cadastro rápido de cliente
        Dialog<Cliente> dialog = new Dialog<>();
        dialog.setTitle("Novo Cliente");
        dialog.setHeaderText("Cadastro Rápido de Cliente");

        ButtonType btnSalvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

        // Campos do formulário
        TextField txtNome = new TextField();
        txtNome.setPromptText("Nome completo");
        TextField txtTelefone = new TextField();
        txtTelefone.setPromptText("Telefone");
        TextField txtEmail = new TextField();
        txtEmail.setPromptText("E-mail (opcional)");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Nome:"), 0, 0);
        grid.add(txtNome, 1, 0);
        grid.add(new Label("Telefone:"), 0, 1);
        grid.add(txtTelefone, 1, 1);
        grid.add(new Label("E-mail:"), 0, 2);
        grid.add(txtEmail, 1, 2);

        dialog.getDialogPane().setContent(grid);

        // Converte o resultado
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == btnSalvar) {
                if (txtNome.getText().trim().isEmpty()) {
                    AlertUtil.showWarning("Campo Obrigatório", "Informe o nome do cliente.");
                    return null;
                }
                if (txtTelefone.getText().trim().isEmpty()) {
                    AlertUtil.showWarning("Campo Obrigatório", "Informe o telefone do cliente.");
                    return null;
                }

                Cliente novoCliente = new Cliente();
                novoCliente.setNome(txtNome.getText().trim());
                novoCliente.setTelefone(txtTelefone.getText().trim());
                novoCliente.setEmail(txtEmail.getText().trim());

                return novoCliente;
            }
            return null;
        });

        Optional<Cliente> result = dialog.showAndWait();
        result.ifPresent(cliente -> {
            if (clienteDAO.inserir(cliente)) {
                AlertUtil.showSuccess("Cliente cadastrado com sucesso!");
                carregarClientes();
                cmbCliente.setValue(cliente);
            } else {
                AlertUtil.showError("Erro", "Erro ao cadastrar cliente.");
            }
        });
    }
}

