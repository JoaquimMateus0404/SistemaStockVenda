package org.cleansoft.sistemastockvenda.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.cleansoft.sistemastockvenda.dao.ProdutoDAO;
import org.cleansoft.sistemastockvenda.dao.VendaDAO;
import org.cleansoft.sistemastockvenda.model.Produto;
import org.cleansoft.sistemastockvenda.model.Venda;
import org.cleansoft.sistemastockvenda.util.AlertUtil;
import org.cleansoft.sistemastockvenda.util.FormatUtil;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller para gerenciar Relatórios e Análises
 * Gera relatórios de vendas, produtos, estoque e gráficos
 *
 * @author Sistema de Gestão de Vendas
 */
public class RelatoriosController {

    // ========== COMPONENTES FXML - FILTROS ==========

    @FXML private DatePicker dtInicio;
    @FXML private DatePicker dtFim;
    @FXML private Button btnGerar;
    @FXML private Button btnExportar;

    // ========== COMPONENTES FXML - CARDS DE RESUMO ==========

    @FXML private Label lblTotalVendas;
    @FXML private Label lblTicketMedio;
    @FXML private Label lblProdutosMaisVendidos;
    @FXML private Label lblLucroEstimado;

    // ========== COMPONENTES FXML - GRÁFICOS ==========

    @FXML private LineChart<String, Number> chartVendasPeriodo;
    @FXML private BarChart<String, Number> chartProdutosMaisVendidos;
    @FXML private PieChart chartVendasPorFormaPagamento;
    @FXML private AreaChart<String, Number> chartLucroPeriodo;

    // ========== COMPONENTES FXML - TABELAS ==========

    @FXML private TableView<VendaResumo> tableVendas;
    @FXML private TableColumn<VendaResumo, String> colData;
    @FXML private TableColumn<VendaResumo, Integer> colNumVendas;
    @FXML private TableColumn<VendaResumo, Double> colValorTotal;
    @FXML private TableColumn<VendaResumo, Double> colTicketMedio;

    @FXML private VBox painelRelatorio;

    // ========== ATRIBUTOS ==========

    private VendaDAO vendaDAO;
    private ProdutoDAO produtoDAO;
    private List<Venda> vendasPeriodo;

    // ========== INICIALIZAÇÃO ==========

    /**
     * Inicializa o controller
     */
    @FXML
    private void initialize() {
        vendaDAO = new VendaDAO();
        produtoDAO = new ProdutoDAO();

        configurarFiltros();
        configurarTabelas();
        configurarGraficos();

        // Gera relatório do mês atual por padrão
        gerarRelatorio();
    }

    /**
     * Configura os filtros de período
     */
    private void configurarFiltros() {
        // Define período padrão: mês atual
        LocalDate hoje = LocalDate.now();
        LocalDate inicioDomes = hoje.withDayOfMonth(1);

        dtInicio.setValue(inicioDomes);
        dtFim.setValue(hoje);

        // Listener para habilitar botão apenas com período válido
        dtInicio.valueProperty().addListener((obs, old, newVal) -> validarPeriodo());
        dtFim.valueProperty().addListener((obs, old, newVal) -> validarPeriodo());
    }

    /**
     * Valida o período selecionado
     */
    private void validarPeriodo() {
        boolean valido = dtInicio.getValue() != null &&
                        dtFim.getValue() != null &&
                        !dtInicio.getValue().isAfter(dtFim.getValue());
        btnGerar.setDisable(!valido);
    }

    /**
     * Configura as tabelas
     */
    private void configurarTabelas() {
        // Configuração da tabela de vendas
        colData.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(data.getValue().getData()));
        colNumVendas.setCellValueFactory(data ->
            new javafx.beans.property.SimpleIntegerProperty(data.getValue().getNumeroVendas()).asObject());
        colValorTotal.setCellValueFactory(data ->
            new javafx.beans.property.SimpleDoubleProperty(data.getValue().getValorTotal()).asObject());
        colTicketMedio.setCellValueFactory(data ->
            new javafx.beans.property.SimpleDoubleProperty(data.getValue().getTicketMedio()).asObject());

        // Formatação de valores monetários
        colValorTotal.setCellFactory(col -> new TableCell<>() {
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

        colTicketMedio.setCellFactory(col -> new TableCell<>() {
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
    }

    /**
     * Configura os gráficos
     */
    private void configurarGraficos() {
        // Configuração do gráfico de linha (Vendas por período)
        chartVendasPeriodo.setTitle("Evolução de Vendas");
        chartVendasPeriodo.setLegendVisible(true);

        // Configuração do gráfico de barras (Produtos mais vendidos)
        chartProdutosMaisVendidos.setTitle("Top 10 Produtos Mais Vendidos");
        chartProdutosMaisVendidos.setLegendVisible(false);

        // Configuração do gráfico de pizza (Formas de pagamento)
        chartVendasPorFormaPagamento.setTitle("Vendas por Forma de Pagamento");
        chartVendasPorFormaPagamento.setLegendVisible(true);

        // Configuração do gráfico de área (Lucro)
        chartLucroPeriodo.setTitle("Evolução do Lucro Estimado");
        chartLucroPeriodo.setLegendVisible(true);
    }

    // ========== GERAÇÃO DE RELATÓRIOS ==========

    /**
     * Gera o relatório completo
     */
    @FXML
    private void gerarRelatorio() {
        if (dtInicio.getValue() == null || dtFim.getValue() == null) {
            AlertUtil.showWarning("Período Inválido", "Selecione o período para gerar o relatório.");
            return;
        }

        // Carrega vendas do período
        Date dataInicio = Date.valueOf(dtInicio.getValue());
        Date dataFim = Date.valueOf(dtFim.getValue());
        vendasPeriodo = vendaDAO.listarPorPeriodo(dataInicio, dataFim);

        // Atualiza todos os componentes
        atualizarCards();
        atualizarGraficoVendasPeriodo();
        atualizarGraficoProdutosMaisVendidos();
        atualizarGraficoFormasPagamento();
        atualizarGraficoLucro();
        atualizarTabelaVendas();

        // Mostra painel de relatório
        painelRelatorio.setVisible(true);

        AlertUtil.showSuccess("Relatório gerado com sucesso!");
    }

    /**
     * Atualiza os cards de resumo
     */
    private void atualizarCards() {
        if (vendasPeriodo.isEmpty()) {
            lblTotalVendas.setText("R$ 0,00");
            lblTicketMedio.setText("R$ 0,00");
            lblProdutosMaisVendidos.setText("0");
            lblLucroEstimado.setText("R$ 0,00");
            return;
        }

        // Total de vendas
        double totalVendas = vendasPeriodo.stream()
            .mapToDouble(Venda::getValorFinal)
            .sum();
        lblTotalVendas.setText(FormatUtil.formatCurrency(totalVendas));

        // Ticket médio
        double ticketMedio = totalVendas / vendasPeriodo.size();
        lblTicketMedio.setText(FormatUtil.formatCurrency(ticketMedio));

        // Quantidade de produtos diferentes vendidos
        Set<Integer> produtosUnicos = new HashSet<>();
        for (Venda venda : vendasPeriodo) {
            venda.getItens().forEach(item -> produtosUnicos.add(item.getProdutoId()));
        }
        lblProdutosMaisVendidos.setText(String.valueOf(produtosUnicos.size()));

        // Lucro estimado (preço de venda - preço de custo)
        double lucroEstimado = calcularLucroEstimado();
        lblLucroEstimado.setText(FormatUtil.formatCurrency(lucroEstimado));
    }

    /**
     * Calcula o lucro estimado
     */
    private double calcularLucroEstimado() {
        double lucro = 0.0;
        Map<Integer, Produto> cacheProdutos = new HashMap<>();

        for (Venda venda : vendasPeriodo) {
            for (var item : venda.getItens()) {
                // Busca produto (com cache)
                Produto produto = cacheProdutos.get(item.getProdutoId());
                if (produto == null) {
                    produto = produtoDAO.buscarPorId(item.getProdutoId());
                    if (produto != null) {
                        cacheProdutos.put(item.getProdutoId(), produto);
                    }
                }

                if (produto != null) {
                    double lucroItem = (item.getPrecoUnitario() - produto.getPrecoCusto()) * item.getQuantidade();
                    lucro += lucroItem;
                }
            }
        }

        return lucro;
    }

    /**
     * Atualiza gráfico de vendas por período
     */
    private void atualizarGraficoVendasPeriodo() {
        chartVendasPeriodo.getData().clear();

        if (vendasPeriodo.isEmpty()) return;

        XYChart.Series<String, Number> serieVendas = new XYChart.Series<>();
        serieVendas.setName("Valor de Vendas");

        XYChart.Series<String, Number> serieQuantidade = new XYChart.Series<>();
        serieQuantidade.setName("Número de Vendas");

        // Agrupa vendas por dia
        Map<LocalDate, List<Venda>> vendasPorDia = vendasPeriodo.stream()
            .collect(Collectors.groupingBy(v -> v.getDataVenda().toLocalDate()));

        // Ordena por data
        vendasPorDia.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                String dia = entry.getKey().format(DateTimeFormatter.ofPattern("dd/MM"));
                double valorDia = entry.getValue().stream()
                    .mapToDouble(Venda::getValorFinal)
                    .sum();
                int qtdVendas = entry.getValue().size();

                serieVendas.getData().add(new XYChart.Data<>(dia, valorDia));
                serieQuantidade.getData().add(new XYChart.Data<>(dia, qtdVendas));
            });

        chartVendasPeriodo.getData().addAll(serieVendas, serieQuantidade);
    }

    /**
     * Atualiza gráfico de produtos mais vendidos
     */
    private void atualizarGraficoProdutosMaisVendidos() {
        chartProdutosMaisVendidos.getData().clear();

        if (vendasPeriodo.isEmpty()) return;

        // Contabiliza quantidade vendida por produto
        Map<String, Integer> produtosVendidos = new HashMap<>();

        for (Venda venda : vendasPeriodo) {
            for (var item : venda.getItens()) {
                produtosVendidos.merge(item.getProdutoNome(),
                    item.getQuantidade(), Integer::sum);
            }
        }

        // Ordena e pega top 10
        List<Map.Entry<String, Integer>> top10 = produtosVendidos.entrySet().stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(10)
            .collect(Collectors.toList());

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Map.Entry<String, Integer> entry : top10) {
            String nomeCurto = entry.getKey().length() > 20
                ? entry.getKey().substring(0, 17) + "..."
                : entry.getKey();
            serie.getData().add(new XYChart.Data<>(nomeCurto, entry.getValue()));
        }

        chartProdutosMaisVendidos.getData().add(serie);
    }

    /**
     * Atualiza gráfico de formas de pagamento
     */
    private void atualizarGraficoFormasPagamento() {
        chartVendasPorFormaPagamento.getData().clear();

        if (vendasPeriodo.isEmpty()) return;

        // Agrupa por forma de pagamento
        Map<String, Double> vendasPorFormaPagamento = vendasPeriodo.stream()
            .collect(Collectors.groupingBy(
                Venda::getFormaPagamento,
                Collectors.summingDouble(Venda::getValorFinal)
            ));

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        vendasPorFormaPagamento.forEach((forma, valor) -> {
            PieChart.Data data = new PieChart.Data(
                forma + " - " + FormatUtil.formatCurrency(valor),
                valor
            );
            pieData.add(data);
        });

        chartVendasPorFormaPagamento.setData(pieData);
    }

    /**
     * Atualiza gráfico de lucro
     */
    private void atualizarGraficoLucro() {
        chartLucroPeriodo.getData().clear();

        if (vendasPeriodo.isEmpty()) return;

        XYChart.Series<String, Number> serieLucro = new XYChart.Series<>();
        serieLucro.setName("Lucro Estimado");

        Map<Integer, Produto> cacheProdutos = new HashMap<>();

        // Agrupa vendas por dia
        Map<LocalDate, List<Venda>> vendasPorDia = vendasPeriodo.stream()
            .collect(Collectors.groupingBy(v -> v.getDataVenda().toLocalDate()));

        // Calcula lucro por dia
        vendasPorDia.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                String dia = entry.getKey().format(DateTimeFormatter.ofPattern("dd/MM"));
                double lucroDia = 0.0;

                for (Venda venda : entry.getValue()) {
                    for (var item : venda.getItens()) {
                        Produto produto = cacheProdutos.get(item.getProdutoId());
                        if (produto == null) {
                            produto = produtoDAO.buscarPorId(item.getProdutoId());
                            if (produto != null) {
                                cacheProdutos.put(item.getProdutoId(), produto);
                            }
                        }

                        if (produto != null) {
                            double lucroItem = (item.getPrecoUnitario() - produto.getPrecoCusto())
                                * item.getQuantidade();
                            lucroDia += lucroItem;
                        }
                    }
                }

                serieLucro.getData().add(new XYChart.Data<>(dia, lucroDia));
            });

        chartLucroPeriodo.getData().add(serieLucro);
    }

    /**
     * Atualiza tabela de vendas resumidas
     */
    private void atualizarTabelaVendas() {
        if (vendasPeriodo.isEmpty()) {
            tableVendas.setItems(FXCollections.observableArrayList());
            return;
        }

        // Agrupa vendas por dia
        Map<LocalDate, List<Venda>> vendasPorDia = vendasPeriodo.stream()
            .collect(Collectors.groupingBy(v -> v.getDataVenda().toLocalDate()));

        // Cria resumos
        List<VendaResumo> resumos = vendasPorDia.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> {
                String data = entry.getKey().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                int numVendas = entry.getValue().size();
                double valorTotal = entry.getValue().stream()
                    .mapToDouble(Venda::getValorFinal)
                    .sum();
                double ticketMedio = valorTotal / numVendas;

                return new VendaResumo(data, numVendas, valorTotal, ticketMedio);
            })
            .collect(Collectors.toList());

        tableVendas.setItems(FXCollections.observableArrayList(resumos));
    }

    // ========== AÇÕES ==========

    /**
     * Exporta relatório
     */
    @FXML
    private void exportarRelatorio() {
        AlertUtil.showInfo("Em Desenvolvimento",
            "Funcionalidade de exportação em desenvolvimento.\n\n" +
            "Em breve você poderá exportar para:\n" +
            "• PDF\n" +
            "• Excel\n" +
            "• CSV");
    }

    /**
     * Atalhos para períodos predefinidos
     */
    @FXML
    private void setHoje() {
        LocalDate hoje = LocalDate.now();
        dtInicio.setValue(hoje);
        dtFim.setValue(hoje);
        gerarRelatorio();
    }

    @FXML
    private void setOntem() {
        LocalDate ontem = LocalDate.now().minusDays(1);
        dtInicio.setValue(ontem);
        dtFim.setValue(ontem);
        gerarRelatorio();
    }

    @FXML
    private void setUltimos7Dias() {
        LocalDate hoje = LocalDate.now();
        dtInicio.setValue(hoje.minusDays(6));
        dtFim.setValue(hoje);
        gerarRelatorio();
    }

    @FXML
    private void setUltimos30Dias() {
        LocalDate hoje = LocalDate.now();
        dtInicio.setValue(hoje.minusDays(29));
        dtFim.setValue(hoje);
        gerarRelatorio();
    }

    @FXML
    private void setMesAtual() {
        LocalDate hoje = LocalDate.now();
        dtInicio.setValue(hoje.withDayOfMonth(1));
        dtFim.setValue(hoje);
        gerarRelatorio();
    }

    // ========== CLASSE AUXILIAR ==========

    /**
     * Classe para representar resumo de vendas por dia
     */
    public static class VendaResumo {
        private final String data;
        private final int numeroVendas;
        private final double valorTotal;
        private final double ticketMedio;

        public VendaResumo(String data, int numeroVendas, double valorTotal, double ticketMedio) {
            this.data = data;
            this.numeroVendas = numeroVendas;
            this.valorTotal = valorTotal;
            this.ticketMedio = ticketMedio;
        }

        public String getData() { return data; }
        public int getNumeroVendas() { return numeroVendas; }
        public double getValorTotal() { return valorTotal; }
        public double getTicketMedio() { return ticketMedio; }
    }
}

