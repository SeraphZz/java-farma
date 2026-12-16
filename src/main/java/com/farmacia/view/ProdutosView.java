package com.farmacia.view;

import com.farmacia.model.Categoria;
import com.farmacia.model.Perfil;
import com.farmacia.model.Produto;
import com.farmacia.model.Usuario;
import com.farmacia.service.ProdutoService;
import com.farmacia.service.ServiceException;
import com.farmacia.util.Alertas;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;

public class ProdutosView extends VBox {

    private final Usuario usuario;
    private final ProdutoService service = new ProdutoService();
    private final TableView<Produto> tabela = new TableView<>();
    private final boolean isDono;

    public ProdutosView(Usuario usuario) {
        this.usuario = usuario;
        this.isDono = usuario.getPerfil().podeGerenciarProdutos();
        setSpacing(12);
        setPadding(new Insets(0));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        TextField busca = new TextField();
        busca.setPromptText("Buscar por nome ou codigo...");
        busca.setPrefWidth(280);
        Button btnNovo = new Button("+ Novo Produto");
        btnNovo.getStyleClass().add("btn-primary");
        btnNovo.setVisible(isDono);
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-light");
        toolbar.getChildren().addAll(busca, btnNovo, btnAtualizar);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().addAll(
                TableUtil.colWidth("Codigo", 90, p -> p.getCodigo()),
                TableUtil.colWidth("Nome", 220, p -> p.getNome()),
                TableUtil.colWidth("Categoria", 120, p -> p.getCategoriaNome() == null ? "-" : p.getCategoriaNome()),
                TableUtil.colWidth("Custo", 90, p -> "R$ " + p.getPrecoCusto()),
                TableUtil.colWidth("Venda", 90, p -> "R$ " + p.getPrecoVenda()),
                TableUtil.colWidth("Estoque", 80, p -> String.valueOf(p.getQuantidadeEstoque())),
                TableUtil.colWidth("Min", 60, p -> String.valueOf(p.getEstoqueMinimo())),
                TableUtil.colWidth("Validade", 100, p -> p.getDataValidade() == null ? "-" : p.getDataValidade().toString()),
                TableUtil.colWidth("Status", 80, p -> p.getStatus())
        );
        VBox.setVgrow(tabela, Priority.ALWAYS);

        HBox acoes = new HBox(10);
        acoes.setAlignment(Pos.CENTER_LEFT);
        if (isDono) {
            Button btnEditar = new Button("Editar");
            btnEditar.getStyleClass().add("btn-secondary");
            Button btnDesativar = new Button("Ativar/Desativar");
            btnDesativar.getStyleClass().add("btn-danger");
            acoes.getChildren().addAll(btnEditar, btnDesativar);
            btnEditar.setOnAction(e -> editar());
            btnDesativar.setOnAction(e -> alternarStatus());
        }
        Label info = new Label("Produtos com estoque baixo ou proximos do vencimento sao destacados.");
        info.setStyle("-fx-text-fill: #90a4ae; -fx-font-size: 11px;");
        acoes.getChildren().add(info);

        getChildren().addAll(toolbar, tabela, acoes);

        btnNovo.setOnAction(e -> novo());
        btnAtualizar.setOnAction(e -> carregar());
        busca.textProperty().addListener((o, a, b) -> carregar(busca.getText()));
        carregar();
    }

    private void carregar() { carregar(null); }

    private void carregar(String filtro) {
        var lista = service.listarParaConsulta();
        if (filtro != null && !filtro.isBlank()) {
            String f = filtro.toLowerCase();
            lista = lista.stream().filter(p ->
                    p.getNome().toLowerCase().contains(f) || p.getCodigo().toLowerCase().contains(f)).toList();
        }
        tabela.setItems(FXCollections.observableArrayList(lista));
        tabela.setRowFactory(tv -> new TableRow<Produto>() {
            @Override protected void updateItem(Produto item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-baixo", "badge-venc");
                if (!empty && item != null) {
                    if (item.isEstoqueBaixo()) setStyle("-fx-background-color: #ffebee;");
                    else if (item.isProximoVencimento()) setStyle("-fx-background-color: #fff3e0;");
                    else setStyle("");
                } else setStyle("");
            }
        });
    }

    private void novo() {
        ProdutoDialog dlg = new ProdutoDialog(null);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.cadastrar(dlg.getResultado());
                Alertas.info("Sucesso", "Produto cadastrado com sucesso.");
                carregar();
            } catch (ServiceException e) {
                Alertas.erro("Erro", e.getMessage());
            }
        }
    }

    private void editar() {
        Produto sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um produto."); return; }
        ProdutoDialog dlg = new ProdutoDialog(sel);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.atualizar(dlg.getResultado());
                Alertas.info("Sucesso", "Produto atualizado.");
                carregar();
            } catch (ServiceException e) {
                Alertas.erro("Erro", e.getMessage());
            }
        }
    }

    private void alternarStatus() {
        Produto sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um produto."); return; }
        boolean ativo = "ATIVO".equals(sel.getStatus());
        String acao = ativo ? "desativar" : "reativar";
        if (!Alertas.confirmar("Confirmar", "Deseja " + acao + " o produto " + sel.getNome() + "?")) return;
        try {
            if (ativo) service.desativar(sel.getId()); else service.reativar(sel.getId());
            Alertas.info("Sucesso", "Status atualizado.");
            carregar();
        } catch (ServiceException e) {
            Alertas.erro("Erro", e.getMessage());
        }
    }
}
