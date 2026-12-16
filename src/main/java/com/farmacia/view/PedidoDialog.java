package com.farmacia.view;

import com.farmacia.dao.FuncionarioDao;
import com.farmacia.dao.ProdutoDao;
import com.farmacia.model.*;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PedidoDialog extends Dialog<Pedido> {

    private final Usuario usuario;
    private final List<ItemPedido> itens = new ArrayList<>();
    private Pedido resultado;

    public PedidoDialog(Usuario usuario) {
        this.usuario = usuario;
        setTitle("Novo Pedido");
        setHeaderText(null);
        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(salvar, cancelar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        getDialogPane().setPrefWidth(760);

        TextField clienteNome = new TextField();
        TextField clienteContato = new TextField();
        TextArea obs = new TextArea();
        obs.setPrefRowCount(2);

        ComboBox<Produto> produtoCombo = new ComboBox<>();
        produtoCombo.getItems().setAll(new ProdutoDao().listarAtivos());
        produtoCombo.setPromptText("Selecione um produto");
        TextField qtdField = new TextField();
        qtdField.setPromptText("Qtd");
        qtdField.setPrefWidth(70);
        Button btnAdd = new Button("Adicionar");
        btnAdd.getStyleClass().add("btn-secondary");

        TableView<ItemPedido> tabelaItens = new TableView<>();
        tabelaItens.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaItens.setPrefHeight(180);
        tabelaItens.getColumns().addAll(
                TableUtil.colWidth("Produto", 240, it -> it.getProdutoNome()),
                TableUtil.colWidth("Qtd", 60, it -> String.valueOf(it.getQuantidade())),
                TableUtil.colWidth("Unitario", 100, it -> "R$ " + it.getValorUnitario()),
                TableUtil.colWidth("Subtotal", 100, it -> "R$ " + it.getSubtotal())
        );
        tabelaItens.setItems(FXCollections.observableArrayList(itens));

        Label totalLabel = new Label("Total: R$ 0,00");
        totalLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #1b5e20;");

        Button btnRemover = new Button("Remover item");
        btnRemover.getStyleClass().add("btn-danger");

        btnAdd.setOnAction(e -> {
            Produto p = produtoCombo.getValue();
            if (p == null) { Alertas.erro("Atencao", "Selecione um produto."); return; }
            int qtd;
            try { qtd = Integer.parseInt(qtdField.getText().trim()); }
            catch (NumberFormatException ex) { Alertas.erro("Erro", "Quantidade invalida."); return; }
            if (qtd <= 0) { Alertas.erro("Erro", "Quantidade deve ser positiva."); return; }
            ItemPedido it = new ItemPedido();
            it.setProdutoId(p.getId());
            it.setProdutoNome(p.getNome());
            it.setQuantidade(qtd);
            it.setValorUnitario(p.getPrecoVenda());
            it.setSubtotal(p.getPrecoVenda().multiply(BigDecimal.valueOf(qtd)));
            itens.add(it);
            atualizarTabela(tabelaItens, totalLabel);
            qtdField.clear();
        });

        btnRemover.setOnAction(e -> {
            ItemPedido sel = tabelaItens.getSelectionModel().getSelectedItem();
            if (sel != null) { itens.remove(sel); atualizarTabela(tabelaItens, totalLabel); }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.add(new Label("Cliente:"), 0, 0); grid.add(clienteNome, 1, 0);
        grid.add(new Label("Contato:"), 0, 1); grid.add(clienteContato, 1, 1);
        grid.add(new Label("Observacoes:"), 0, 2); grid.add(obs, 1, 2);
        GridPane.setHgrow(clienteNome, Priority.ALWAYS);

        HBox addRow = new HBox(8);
        addRow.setAlignment(Pos.CENTER_LEFT);
        addRow.getChildren().addAll(produtoCombo, qtdField, btnAdd, btnRemover);
        HBox.setHgrow(produtoCombo, Priority.ALWAYS);

        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        content.getChildren().addAll(grid, new Label("Itens do pedido:"), addRow, tabelaItens, totalLabel);
        getDialogPane().setContent(content);

        getDialogPane().lookupButton(salvar).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            if (itens.isEmpty()) { Alertas.erro("Atencao", "Adicione ao menos um produto."); ev.consume(); return; }
            Funcionario f = new FuncionarioDao().buscarPorUsuarioId(usuario.getId());
            Pedido p = new Pedido();
            p.setClienteNome(clienteNome.getText());
            p.setClienteContato(clienteContato.getText());
            p.setObservacoes(obs.getText());
            p.setFuncionarioId(f != null ? f.getId() : null);
            p.setStatus("PENDENTE");
            BigDecimal total = BigDecimal.ZERO;
            for (ItemPedido it : itens) total = total.add(it.getSubtotal());
            p.setValorTotal(total);
            resultado = p;
        });
    }

    private void atualizarTabela(TableView<ItemPedido> tabela, Label totalLabel) {
        tabela.setItems(FXCollections.observableArrayList(itens));
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedido it : itens) total = total.add(it.getSubtotal());
        totalLabel.setText("Total: R$ " + total);
    }

    public Pedido getResultado() { return resultado; }
    public List<ItemPedido> getItens() { return itens; }
}
