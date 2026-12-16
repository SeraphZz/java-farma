package com.farmacia.view;

import com.farmacia.dao.*;
import com.farmacia.model.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;

public class DashboardView extends ScrollPane {

    private final Usuario usuario;

    public DashboardView(Usuario usuario) {
        this.usuario = usuario;
        setFitToWidth(true);
        setStyle("-fx-background-color: transparent;");
        VBox root = new VBox(20);
        root.setPadding(new Insets(0));

        Label boasVindas = new Label("Bem-vindo(a), " + usuario.getNome() + "!");
        boasVindas.getStyleClass().add("section-title");

        FlowPane cards = new FlowPane(20, 20);

        PedidoDao pedidoDao = new PedidoDao();
        ProdutoDao produtoDao = new ProdutoDao();

        cards.getChildren().add(criarCard("Pedidos cadastrados", String.valueOf(pedidoDao.countTotal()), "\uD83D\uDCCB", false));
        cards.getChildren().add(criarCard("Produtos ativos", String.valueOf(produtoDao.countAtivos()), "\uD83D\uDC8A", false));
        cards.getChildren().add(criarCard("Estoque baixo", String.valueOf(produtoDao.listarEstoqueBaixo().size()), "\u26A0", true));
        cards.getChildren().add(criarCard("Proximos do vencimento", String.valueOf(produtoDao.listarProximosVencimento().size()), "\u23F3", true));

        if (usuario.getPerfil().podeGerenciarFuncionarios()) {
            FuncionarioDao funcDao = new FuncionarioDao();
            TurnoDao turnoDao = new TurnoDao();
            cards.getChildren().add(criarCard("Funcionarios ativos", String.valueOf(funcDao.countAtivos()), "\uD83D\uDC65", false));
            cards.getChildren().add(criarCard("Turnos cadastrados", String.valueOf(turnoDao.listarTodos().size()), "\uD83D\uDD52", false));
        }
        if (usuario.getPerfil().podeGerenciarFornecedores()) {
            PedidoFornecedorDao pfDao = new PedidoFornecedorDao();
            cards.getChildren().add(criarCard("Pedidos de compra", String.valueOf(pfDao.countTotal()), "\uD83D\uDCE6", false));
        }

        VBox recentesBox = new VBox(10);
        recentesBox.getStyleClass().add("card");
        Label tituloRec = new Label("Pedidos recentes");
        tituloRec.getStyleClass().add("section-title");
        recentesBox.getChildren().add(tituloRec);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        var recentes = pedidoDao.listarRecentes(8);
        if (recentes.isEmpty()) {
            Label vazio = new Label("Nenhum pedido cadastrado ainda.");
            vazio.setStyle("-fx-text-fill: #90a4ae;");
            recentesBox.getChildren().add(vazio);
        } else {
            for (Pedido p : recentes) {
                HBox linha = new HBox(12);
                linha.setAlignment(Pos.CENTER_LEFT);
                Label id = new Label("#" + p.getId());
                id.setStyle("-fx-font-weight: bold; -fx-text-fill: #1b5e20;");
                Label cliente = new Label(p.getClienteNome() == null ? "(sem nome)" : p.getClienteNome());
                Label data = new Label(p.getDataPedido() != null ? p.getDataPedido().format(fmt) : "");
                data.setStyle("-fx-text-fill: #78909c;");
                Label total = new Label("R$ " + p.getValorTotal());
                total.setStyle("-fx-font-weight: bold;");
                Label status = new Label(p.getStatus());
                status.getStyleClass().add("badge-ativo");
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);
                linha.getChildren().addAll(id, cliente, sp, data, total, status);
                recentesBox.getChildren().add(linha);
            }
        }

        root.getChildren().addAll(boasVindas, cards, recentesBox);
        setContent(root);
    }

    private VBox criarCard(String titulo, String valor, String icone, boolean alerta) {
        VBox card = new VBox(6);
        card.getStyleClass().add("card");
        card.setPrefWidth(210);
        HBox topo = new HBox(8);
        topo.setAlignment(Pos.CENTER_LEFT);
        Label ic = new Label(icone);
        ic.getStyleClass().add("card-icon");
        Label t = new Label(titulo);
        t.getStyleClass().add("card-title");
        topo.getChildren().addAll(ic, t);
        Label v = new Label(valor);
        v.getStyleClass().add("card-value");
        if (alerta) v.getStyleClass().add("card-value-warn");
        card.getChildren().addAll(topo, v);
        return card;
    }
}
