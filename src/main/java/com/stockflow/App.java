package com.stockflow;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class App extends Application {

    private BorderPane root;
    private VBox sidebar;

    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final VendaDAO vendaDAO = new VendaDAO();

    private TableView<Produto> tabela;
    private TextField pesquisa;

    private final NumberFormat formatoMoeda =
        NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    @Override
    public void start(Stage stage) {

        try {
            Database.inicializar();
        } catch (RuntimeException e) {
            mostrarErro("Erro no banco de dados", e.getMessage());
            return;
        }

        root = new BorderPane();
        root.getStyleClass().add("app-background");

        sidebar = criarSidebar();

        root.setLeft(sidebar);
        root.setTop(criarCabecalho());
        root.setCenter(criarDashboard());

        Scene scene = new Scene(root, 1200, 750);

        var css = getClass().getResource("/styles/style.css");

        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("StockFlow | Gestão de Estoque");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    // MENU LATERAL

    private VBox criarSidebar() {

        VBox menu = new VBox(12);
        menu.getStyleClass().add("sidebar");
        menu.setPadding(new Insets(28, 18, 25, 18));
        menu.setPrefWidth(235);

        Label logo = new Label("StockFlow");
        logo.getStyleClass().add("logo");

        Label subtitulo = new Label("GESTÃO INTELIGENTE");
        subtitulo.getStyleClass().add("sidebar-subtitle");

        VBox marca = new VBox(5, logo, subtitulo);
        marca.setPadding(new Insets(0, 0, 35, 8));

        Label secao = new Label("MENU PRINCIPAL");
        secao.getStyleClass().add("menu-section");

        Button dashboard = criarBotaoMenu("⌂   Dashboard");
        Button produtos = criarBotaoMenu("▦   Produtos");
        Button estoque = criarBotaoMenu("▤   Estoque");
        Button vendas = criarBotaoMenu("↗   Vendas");
        Button relatorios = criarBotaoMenu("▥   Relatórios");

        dashboard.getStyleClass().add("menu-button-active");

        dashboard.setOnAction(e -> {
            root.setCenter(criarDashboard());
            atualizarMenu(dashboard);
        });

        produtos.setOnAction(e -> {
            root.setCenter(criarTelaProdutos());
            atualizarMenu(produtos);
        });

        estoque.setOnAction(e -> {
            root.setCenter(criarTelaEstoque());
            atualizarMenu(estoque);
        });

        vendas.setOnAction(e -> {
            root.setCenter(criarTelaVendas());
            atualizarMenu(vendas);
        });

        relatorios.setOnAction(e -> {
            root.setCenter(criarTelaRelatorios());
            atualizarMenu(relatorios);
        });

        Region espaco = new Region();
        VBox.setVgrow(espaco, Priority.ALWAYS);

        Label versao = new Label("StockFlow v1.0.0");
        versao.getStyleClass().add("sidebar-version");

        menu.getChildren().addAll(
            marca, secao, dashboard, produtos,
            estoque, vendas, relatorios, espaco, versao
        );

        return menu;
    }

    private Button criarBotaoMenu(String texto) {
        Button botao = new Button(texto);
        botao.getStyleClass().add("menu-button");
        botao.setMaxWidth(Double.MAX_VALUE);
        botao.setAlignment(Pos.CENTER_LEFT);
        return botao;
    }

    private void atualizarMenu(Button selecionado) {
        for (var node : sidebar.getChildren()) {
            if (node instanceof Button botao) {
                botao.getStyleClass().remove("menu-button-active");
            }
        }
        selecionado.getStyleClass().add("menu-button-active");
    }

    private HBox criarCabecalho() {

        HBox header = new HBox();
        header.getStyleClass().add("header");
        header.setPadding(new Insets(20, 35, 20, 35));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titulo = new VBox(4);

        Label nome = new Label("Painel de controle");
        nome.getStyleClass().add("header-title");

        Label descricao = new Label("Bem-vinda ao StockFlow");
        descricao.getStyleClass().add("header-subtitle");

        titulo.getChildren().addAll(nome, descricao);

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Label usuario = new Label("● Administrador");
        usuario.getStyleClass().add("user-label");

        header.getChildren().addAll(titulo, espaco, usuario);

        return header;
    }

    // DASHBOARD

    private VBox criarDashboard() {

        VBox dashboard = new VBox(25);
        dashboard.setPadding(new Insets(35));
        dashboard.getStyleClass().add("content");

        Label titulo = new Label("Visão geral");
        titulo.getStyleClass().add("page-title");

        Label descricao = new Label(
            "Acompanhe as principais informações do seu negócio."
        );
        descricao.getStyleClass().add("page-description");

        GridPane indicadores = new GridPane();
        indicadores.setHgap(18);
        indicadores.setVgap(18);

        indicadores.add(criarCartao(
            "PRODUTOS CADASTRADOS", consultarTotalProdutos()), 0, 0);

        indicadores.add(criarCartao(
            "VENDAS REALIZADAS", consultarTotalVendas()), 1, 0);

        indicadores.add(criarCartao(
            "ITENS EM ESTOQUE", consultarTotalUnidades()), 2, 0);

        indicadores.add(criarCartao(
            "FATURAMENTO", consultarFaturamento()), 0, 1);

        indicadores.add(criarCartao(
            "VALOR DO ESTOQUE", consultarValorEstoque()), 1, 1);

        VBox atividade = new VBox(12);
        atividade.getStyleClass().add("activity-card");
        atividade.setPadding(new Insets(25));

        Label mensagem = new Label("Bem-vinda ao StockFlow!");
        mensagem.getStyleClass().add("card-title");

        Label texto = new Label(
            "Os indicadores são atualizados com os dados do banco SQLite.\n\n"
            + "Utilize o menu lateral para cadastrar produtos, "
            + "controlar o estoque e registrar vendas."
        );
        texto.getStyleClass().add("card-description");
        texto.setWrapText(true);

        atividade.getChildren().addAll(mensagem, texto);

        dashboard.getChildren().addAll(
            titulo, descricao, indicadores, atividade
        );

        ScrollPane scroll = new ScrollPane(dashboard);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("transparent-scroll");

        VBox container = new VBox(scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        return container;
    }

    private String consultarTotalProdutos() {
        try {
            return String.valueOf(dashboardDAO.getTotalProdutos());
        } catch (SQLException e) {
            return "—";
        }
    }

    private String consultarTotalVendas() {
        try {
            return String.valueOf(dashboardDAO.getTotalVendas());
        } catch (SQLException e) {
            return "—";
        }
    }

    private String consultarTotalUnidades() {
        try {
            return String.valueOf(dashboardDAO.getTotalUnidades());
        } catch (SQLException e) {
            return "—";
        }
    }

    private String consultarFaturamento() {
        try {
            return formatoMoeda.format(dashboardDAO.getFaturamento());
        } catch (SQLException e) {
            return "—";
        }
    }

    private String consultarValorEstoque() {
        try {
            return formatoMoeda.format(dashboardDAO.getValorEstoque());
        } catch (SQLException e) {
            return "—";
        }
    }

    private VBox criarCartao(String titulo, String valor) {

        VBox cartao = new VBox(14);
        cartao.getStyleClass().add("metric-card");
        cartao.setPadding(new Insets(22));
        cartao.setPrefWidth(250);
        cartao.setMinHeight(135);

        Label nome = new Label(titulo);
        nome.getStyleClass().add("metric-title");

        Label numero = new Label(valor);
        numero.getStyleClass().add("metric-value");

        cartao.getChildren().addAll(nome, numero);

        return cartao;
    }

    // PRODUTOS

    private VBox criarTelaProdutos() {

        VBox pagina = new VBox(22);
        pagina.setPadding(new Insets(35));
        pagina.getStyleClass().add("content");

        Label titulo = new Label("Produtos");
        titulo.getStyleClass().add("page-title");

        Label descricao = new Label(
            "Cadastre, pesquise e gerencie os produtos do seu estoque."
        );
        descricao.getStyleClass().add("page-description");

        pesquisa = new TextField();
        pesquisa.setPromptText("Pesquisar produto...");
        pesquisa.setPrefWidth(300);

        Button cadastrar = new Button("+ Novo produto");
        cadastrar.setStyle(
            "-fx-background-color: #2563EB; "
            + "-fx-text-fill: white; "
            + "-fx-padding: 11 18; "
            + "-fx-cursor: hand;"
        );

        Button editar = new Button("Editar");
        Button excluir = new Button("Excluir");

        HBox acoes = new HBox(10, pesquisa, cadastrar, editar, excluir);
        acoes.setAlignment(Pos.CENTER_LEFT);

        tabela = new TableView<>();
        tabela.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        VBox.setVgrow(tabela, Priority.ALWAYS);

        TableColumn<Produto, String> nomeColuna =
            new TableColumn<>("Produto");

        nomeColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(dado.getValue().getNome()));

        TableColumn<Produto, String> precoColuna =
            new TableColumn<>("Preço");

        precoColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(
                formatoMoeda.format(dado.getValue().getPreco())));

        TableColumn<Produto, String> quantidadeColuna =
            new TableColumn<>("Quantidade");

        quantidadeColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(
                String.valueOf(dado.getValue().getQuantidade())));

        tabela.getColumns().addAll(
            nomeColuna, precoColuna, quantidadeColuna
        );

        cadastrar.setOnAction(e -> cadastrarProduto());
        editar.setOnAction(e -> editarProduto());
        excluir.setOnAction(e -> excluirProduto());

        pesquisa.textProperty().addListener((obs, anterior, atual) ->
            filtrarProdutos(atual));

        pagina.getChildren().addAll(
            titulo, descricao, acoes, tabela
        );

        carregarProdutos();

        return pagina;
    }

    private void carregarProdutos() {
        try {
            tabela.setItems(
                FXCollections.observableArrayList(produtoDAO.listarTodos())
            );
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar produtos", e.getMessage());
        }
    }

    private void filtrarProdutos(String termo) {
        try {
            List<Produto> produtos = produtoDAO.listarTodos();

            List<Produto> filtrados = produtos.stream()
                .filter(p -> p.getNome().toLowerCase()
                    .contains(termo.toLowerCase()))
                .toList();

            tabela.setItems(
                FXCollections.observableArrayList(filtrados)
            );
        } catch (SQLException e) {
            mostrarErro("Erro na pesquisa", e.getMessage());
        }
    }

    private void cadastrarProduto() {

        Produto produto = abrirFormulario(null);
        if (produto == null) return;

        try {
            produtoDAO.cadastrar(produto);
            carregarProdutos();
            mostrarSucesso("Produto cadastrado com sucesso!");
        } catch (SQLException e) {
            mostrarErro("Não foi possível cadastrar o produto", e.getMessage());
        }
    }

    private void editarProduto() {

        Produto selecionado = tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            mostrarAviso("Selecione um produto para editar.");
            return;
        }

        Produto atualizado = abrirFormulario(selecionado);
        if (atualizado == null) return;

        try {
            produtoDAO.atualizar(selecionado.getNome(), atualizado);
            carregarProdutos();
            mostrarSucesso("Produto atualizado com sucesso!");
        } catch (SQLException e) {
            mostrarErro("Não foi possível atualizar o produto", e.getMessage());
        }
    }

    private void excluirProduto() {

        Produto selecionado = tabela.getSelectionModel().getSelectedItem();

        if (selecionado == null) {
            mostrarAviso("Selecione um produto para excluir.");
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Excluir produto");
        confirmacao.setHeaderText(
            "Deseja excluir " + selecionado.getNome() + "?"
        );
        confirmacao.setContentText("Essa operação não poderá ser desfeita.");

        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        try {
            produtoDAO.excluir(selecionado.getNome());
            carregarProdutos();
            mostrarSucesso("Produto excluído com sucesso!");
        } catch (SQLException e) {
            mostrarErro("Não foi possível excluir o produto", e.getMessage());
        }
    }

    private Produto abrirFormulario(Produto existente) {

        Dialog<Produto> dialog = new Dialog<>();

        dialog.setTitle(
            existente == null ? "Novo produto" : "Editar produto"
        );
        dialog.setHeaderText("Informações do produto");

        ButtonType salvar = new ButtonType(
            "Salvar", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
            salvar, ButtonType.CANCEL
        );

        TextField nome = new TextField();
        TextField preco = new TextField();
        TextField quantidade = new TextField();

        nome.setPromptText("Nome do produto");
        preco.setPromptText("Ex.: 29,90");
        quantidade.setPromptText("Ex.: 50");

        if (existente != null) {
            nome.setText(existente.getNome());
            preco.setText(String.valueOf(existente.getPreco()));
            quantidade.setText(String.valueOf(existente.getQuantidade()));
        }

        GridPane campos = new GridPane();
        campos.setHgap(12);
        campos.setVgap(15);
        campos.setPadding(new Insets(20));

        campos.add(new Label("Nome:"), 0, 0);
        campos.add(nome, 1, 0);
        campos.add(new Label("Preço:"), 0, 1);
        campos.add(preco, 1, 1);
        campos.add(new Label("Quantidade:"), 0, 2);
        campos.add(quantidade, 1, 2);

        dialog.getDialogPane().setContent(campos);

        dialog.setResultConverter(botao -> {
            if (botao == salvar) {
                try {
                    String nomeProduto = nome.getText().trim();

                    double valor = Double.parseDouble(
                        preco.getText().trim().replace(",", ".")
                    );

                    int qtd = Integer.parseInt(quantidade.getText().trim());

                    return new Produto(nomeProduto, valor, qtd);

                } catch (IllegalArgumentException e) {
                    mostrarAviso(
                        "Informe nome, preço válido e quantidade inteira "
                        + "não negativa."
                    );
                    return null;
                }
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    // VENDAS

    private VBox criarTelaVendas() {

        VBox pagina = new VBox(22);
        pagina.setPadding(new Insets(35));
        pagina.getStyleClass().add("content");

        Label titulo = new Label("Vendas");
        titulo.getStyleClass().add("page-title");

        Label descricao = new Label(
            "Registre vendas e acompanhe o histórico de movimentações."
        );
        descricao.getStyleClass().add("page-description");

        VBox formulario = new VBox(15);
        formulario.getStyleClass().add("activity-card");
        formulario.setPadding(new Insets(22));

        Label tituloFormulario = new Label("Registrar nova venda");
        tituloFormulario.getStyleClass().add("card-title");

        ComboBox<Produto> produtoCombo = new ComboBox<>();
        produtoCombo.setPromptText("Selecione um produto");
        produtoCombo.setPrefWidth(280);

        produtoCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Produto produto) {
                return produto == null ? "" : produto.getNome();
            }

            @Override
            public Produto fromString(String texto) {
                return null;
            }
        });

        TextField quantidade = new TextField();
        quantidade.setPromptText("Quantidade");
        quantidade.setPrefWidth(130);

        Button registrar = new Button("Registrar venda");
        registrar.setStyle(
            "-fx-background-color: #2563EB; "
            + "-fx-text-fill: white; "
            + "-fx-padding: 11 18; "
            + "-fx-cursor: hand;"
        );

        HBox campos = new HBox(12, produtoCombo, quantidade, registrar);
        campos.setAlignment(Pos.CENTER_LEFT);

        Label disponibilidade = new Label(
            "Selecione um produto para consultar o estoque disponível."
        );
        disponibilidade.getStyleClass().add("card-description");

        produtoCombo.setOnAction(e -> {
            Produto selecionado = produtoCombo.getValue();

            if (selecionado != null) {
                disponibilidade.setText(
                    "Estoque disponível: " + selecionado.getQuantidade()
                    + " unidades | Preço: "
                    + formatoMoeda.format(selecionado.getPreco())
                );
            }
        });

        carregarProdutosCombo(produtoCombo);

        TableView<VendaRegistro> historico = new TableView<>();

        registrar.setOnAction(e -> {

            Produto selecionado = produtoCombo.getValue();

            if (selecionado == null) {
                mostrarAviso("Selecione um produto.");
                return;
            }

            try {
                int qtd = Integer.parseInt(quantidade.getText().trim());

                if (qtd <= 0) {
                    mostrarAviso("A quantidade deve ser maior que zero.");
                    return;
                }

                vendaDAO.registrarVenda(selecionado.getNome(), qtd);

                mostrarSucesso("Venda registrada com sucesso!");

                quantidade.clear();
                carregarProdutosCombo(produtoCombo);
                atualizarDisponibilidade(produtoCombo, disponibilidade);
                carregarHistoricoVendas(historico);

            } catch (NumberFormatException erro) {
                mostrarAviso("Informe uma quantidade inteira válida.");
            } catch (SQLException erro) {
                mostrarErro("Não foi possível registrar a venda", erro.getMessage());
                carregarProdutosCombo(produtoCombo);
                atualizarDisponibilidade(produtoCombo, disponibilidade);
            }
        });

        formulario.getChildren().addAll(
            tituloFormulario, campos, disponibilidade
        );

        Label tituloHistorico = new Label("Histórico de vendas");
        tituloHistorico.getStyleClass().add("card-title");

        historico.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        TableColumn<VendaRegistro, String> produtoColuna =
            new TableColumn<>("Produto");

        produtoColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(dado.getValue().nomeProduto()));

        TableColumn<VendaRegistro, String> quantidadeColuna =
            new TableColumn<>("Quantidade");

        quantidadeColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(
                String.valueOf(dado.getValue().quantidade())));

        TableColumn<VendaRegistro, String> unitarioColuna =
            new TableColumn<>("Preço unitário");

        unitarioColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(
                formatoMoeda.format(dado.getValue().precoUnitario())));

        TableColumn<VendaRegistro, String> totalColuna =
            new TableColumn<>("Total");

        totalColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(
                formatoMoeda.format(dado.getValue().valorTotal())));

        TableColumn<VendaRegistro, String> dataColuna =
            new TableColumn<>("Data");

        dataColuna.setCellValueFactory(dado ->
            new SimpleStringProperty(dado.getValue().data()));

        historico.getColumns().addAll(
            produtoColuna,
            quantidadeColuna,
            unitarioColuna,
            totalColuna,
            dataColuna
        );

        VBox.setVgrow(historico, Priority.ALWAYS);

        carregarHistoricoVendas(historico);

        pagina.getChildren().addAll(
            titulo,
            descricao,
            formulario,
            tituloHistorico,
            historico
        );

        return pagina;
    }

    private void carregarProdutosCombo(ComboBox<Produto> combo) {
        try {
            List<Produto> produtos = produtoDAO.listarTodos()
                .stream()
                .filter(p -> p.getQuantidade() > 0)
                .toList();

            combo.setItems(FXCollections.observableArrayList(produtos));
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar produtos", e.getMessage());
        }
    }

    private void atualizarDisponibilidade(
            ComboBox<Produto> combo, Label disponibilidade) {

        Produto selecionado = combo.getValue();

        if (selecionado == null) {
            disponibilidade.setText(
                "Selecione um produto para consultar o estoque disponível."
            );
            return;
        }

        try {
            Produto atualizado = produtoDAO.listarTodos().stream()
                .filter(p -> p.getNome().equalsIgnoreCase(selecionado.getNome()))
                .findFirst()
                .orElse(null);

            if (atualizado == null) {
                disponibilidade.setText("Produto não encontrado.");
            } else {
                combo.setValue(atualizado);
                disponibilidade.setText(
                    "Estoque disponível: " + atualizado.getQuantidade()
                    + " unidades | Preço: "
                    + formatoMoeda.format(atualizado.getPreco())
                );
            }
        } catch (SQLException e) {
            mostrarErro("Erro ao consultar estoque", e.getMessage());
        }
    }

    private void carregarHistoricoVendas(TableView<VendaRegistro> tabela) {
        try {
            tabela.setItems(
                FXCollections.observableArrayList(vendaDAO.listarVendas())
            );
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar vendas", e.getMessage());
        }
    }

    // ESTOQUE

    private VBox criarTelaEstoque() {

        VBox pagina = new VBox(22);
        pagina.setPadding(new Insets(35));
        pagina.getStyleClass().add("content");

        Label titulo = new Label("Estoque");
        titulo.getStyleClass().add("page-title");

        Label descricao = new Label(
            "Consulte as quantidades disponíveis de cada produto."
        );
        descricao.getStyleClass().add("page-description");

        TableView<Produto> tabelaEstoque = new TableView<>();
        tabelaEstoque.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        TableColumn<Produto, String> nome = new TableColumn<>("Produto");
        nome.setCellValueFactory(dado ->
            new SimpleStringProperty(dado.getValue().getNome()));

        TableColumn<Produto, String> quantidade =
            new TableColumn<>("Quantidade disponível");

        quantidade.setCellValueFactory(dado ->
            new SimpleStringProperty(
                String.valueOf(dado.getValue().getQuantidade())));

        TableColumn<Produto, String> valor =
            new TableColumn<>("Valor em estoque");

        valor.setCellValueFactory(dado ->
            new SimpleStringProperty(
                formatoMoeda.format(
                    dado.getValue().getPreco() * dado.getValue().getQuantidade()
                )));

        tabelaEstoque.getColumns().addAll(nome, quantidade, valor);

        try {
            tabelaEstoque.setItems(
                FXCollections.observableArrayList(produtoDAO.listarTodos())
            );
        } catch (SQLException e) {
            mostrarErro("Erro ao carregar estoque", e.getMessage());
        }

        VBox.setVgrow(tabelaEstoque, Priority.ALWAYS);

        pagina.getChildren().addAll(titulo, descricao, tabelaEstoque);

        return pagina;
    }

    // RELATÓRIOS

    private VBox criarTelaRelatorios() {

        VBox pagina = new VBox(22);
        pagina.setPadding(new Insets(35));
        pagina.getStyleClass().add("content");

        Label titulo = new Label("Relatórios");
        titulo.getStyleClass().add("page-title");

        Label descricao = new Label(
            "Resumo financeiro e operacional do StockFlow."
        );
        descricao.getStyleClass().add("page-description");

        VBox cartao = new VBox(15);
        cartao.getStyleClass().add("activity-card");
        cartao.setPadding(new Insets(25));

        try {
            Label produtos = new Label(
                "Produtos cadastrados: " + dashboardDAO.getTotalProdutos()
            );

            Label unidades = new Label(
                "Unidades em estoque: " + dashboardDAO.getTotalUnidades()
            );

            Label vendas = new Label(
                "Vendas realizadas: " + dashboardDAO.getTotalVendas()
            );

            Label faturamento = new Label(
                "Faturamento total: "
                + formatoMoeda.format(dashboardDAO.getFaturamento())
            );

            Label valorEstoque = new Label(
                "Valor atual do estoque: "
                + formatoMoeda.format(dashboardDAO.getValorEstoque())
            );

            cartao.getChildren().addAll(
                produtos, unidades, vendas, faturamento, valorEstoque
            );

        } catch (SQLException e) {
            mostrarErro("Erro ao gerar relatório", e.getMessage());
        }

        pagina.getChildren().addAll(titulo, descricao, cartao);

        return pagina;
    }

    // ALERTAS

    private void mostrarSucesso(String mensagem) {
        new Alert(Alert.AlertType.INFORMATION, mensagem).showAndWait();
    }

    private void mostrarAviso(String mensagem) {
        new Alert(Alert.AlertType.WARNING, mensagem).showAndWait();
    }

    private void mostrarErro(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
