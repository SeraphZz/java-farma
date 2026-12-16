package com.farmacia.view;

import com.farmacia.model.Perfil;
import com.farmacia.model.Usuario;
import com.farmacia.service.AuthService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class MainView extends BorderPane {

    private final Stage stage;
    private final Usuario usuario;
    private final AuthService authService = new AuthService();
    private final StackPane contentArea = new StackPane();
    private final Label topTitle = new Label();
    private final Map<String, Button> navButtons = new HashMap<>();

    public MainView(Stage stage, Usuario usuario) {
        this.stage = stage;
        this.usuario = usuario;
        setLeft(criarSidebar());
        setCenter(criarCentro());
        abrirDashboard();
    }

    private VBox criarSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(230);

        Label titulo = new Label("Farmacia");
        titulo.getStyleClass().add("sidebar-title");
        Label sub = new Label("Gestao Farmaceutica");
        sub.getStyleClass().add("sidebar-subtitle");

        sidebar.getChildren().addAll(titulo, sub);

        addNav(sidebar, "Dashboard", "\uD83D\uDCCA", this::abrirDashboard);
        addNav(sidebar, "Produtos", "\uD83D\uDC8A", this::abrirProdutos);
        addNav(sidebar, "Pedidos", "\uD83D\uDCCB", this::abrirPedidos);
        addNav(sidebar, "Meu Perfil", "\uD83D\uDC64", this::abrirPerfil);

        if (usuario.getPerfil().podeGerenciarFuncionarios()) {
            addNav(sidebar, "Funcionarios", "\uD83D\uDC65", this::abrirFuncionarios);
            addNav(sidebar, "Turnos", "\uD83D\uDD52", this::abrirTurnos);
        }
        if (usuario.getPerfil().podeGerenciarGerentes()) {
            addNav(sidebar, "Gerentes", "\uD83D\uDC54", this::abrirGerentes);
        }
        if (usuario.getPerfil().podeGerenciarFornecedores()) {
            addNav(sidebar, "Fornecedores", "\uD83C\uDFE2", this::abrirFornecedores);
            addNav(sidebar, "Compras", "\uD83D\uDCE6", this::abrirCompras);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);

        Button logout = new Button("\u23FB  Sair");
        logout.getStyleClass().add("nav-button");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> logout());
        sidebar.getChildren().add(logout);

        return sidebar;
    }

    private void addNav(VBox sidebar, String nome, String icone, Runnable acao) {
        Button b = new Button(icone + "  " + nome);
        b.getStyleClass().add("nav-button");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> {
            acao.run();
            destacar(nome);
        });
        navButtons.put(nome, b);
        sidebar.getChildren().add(b);
    }

    private void destacar(String nome) {
        navButtons.forEach((k, b) -> b.getStyleClass().remove("nav-button-active"));
        Button b = navButtons.get(nome);
        if (b != null && !b.getStyleClass().contains("nav-button-active")) {
            b.getStyleClass().add("nav-button-active");
        }
    }

    private BorderPane criarCentro() {
        BorderPane centro = new BorderPane();

        HBox topbar = new HBox(12);
        topbar.getStyleClass().add("topbar");
        topbar.setAlignment(Pos.CENTER_LEFT);
        topbar.setPadding(new Insets(12, 20, 12, 20));
        topTitle.getStyleClass().add("topbar-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label userInfo = new Label(usuario.getNome() + "  |  " + usuario.getPerfil());
        userInfo.getStyleClass().add("topbar-user");
        topbar.getChildren().addAll(topTitle, spacer, userInfo);

        centro.setTop(topbar);
        contentArea.setPadding(new Insets(20));
        centro.setCenter(contentArea);
        return centro;
    }

    private void setContent(String titulo, javafx.scene.Node node) {
        topTitle.setText(titulo);
        contentArea.getChildren().setAll(node);
    }

    private void abrirDashboard() {
        destacar("Dashboard");
        setContent("Dashboard", new DashboardView(usuario));
    }
    private void abrirProdutos() {
        destacar("Produtos");
        setContent("Produtos", new ProdutosView(usuario));
    }
    private void abrirPedidos() {
        destacar("Pedidos");
        setContent("Pedidos", new PedidosView(usuario));
    }
    private void abrirPerfil() {
        destacar("Meu Perfil");
        setContent("Meu Perfil", new PerfilView(usuario));
    }
    private void abrirFuncionarios() {
        destacar("Funcionarios");
        setContent("Funcionarios", new FuncionariosView());
    }
    private void abrirTurnos() {
        destacar("Turnos");
        setContent("Turnos", new TurnosView());
    }
    private void abrirGerentes() {
        destacar("Gerentes");
        setContent("Gerentes", new GerentesView());
    }
    private void abrirFornecedores() {
        destacar("Fornecedores");
        setContent("Fornecedores", new FornecedoresView());
    }
    private void abrirCompras() {
        destacar("Compras");
        setContent("Pedidos de Fornecedores", new ComprasView());
    }

    private void logout() {
        authService.logout();
        LoginView login = new LoginView(stage);
        Scene scene = new Scene(login, 480, 560);
        scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        stage.setTitle("Farmacia - Acesso");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
    }
}
