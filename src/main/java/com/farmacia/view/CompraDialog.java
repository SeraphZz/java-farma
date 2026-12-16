package com.farmacia.view;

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

public class CompraDialog extends Dialog<PedidoFornecedor> {

    private final List<ItemPedidoFornecedor> itens = new ArrayList<>();
    private PedidoFornecedor resultado;

    public CompraDialog() {
        setTitle("Novo Pedido de Compra");
        setHeaderText(null);
        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(salvar, cancelar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        getDialogPane().setPrefWidth(760);

        ComboBox<Fornecedor> fornecedor = new ComboBox<>();
        fornecedor.getItems().setAll(new com.farmacia.dao.FornecedorDao().listarTodos());
        fornecedor.setPromptText("Selecione um fornecedor");
        TextArea obs = new TextArea();
        obs.setPrefRowCount(2);

        ComboBox<Produto> produtoCombo = new ComboBox<>();
        produtoCombo.getItems().setAll(new ProdutoDao().listarAtivos());
        produtoCombo.setPromptText("Selecione um produto");
        TextField qtdField = new TextField();
        qtdField.setPromptText("Qtd");
        qtdField.setPrefWidth(70);
        TextField valorField = new TextField();
        valorField.setPromptText("Valor unit.");
        valorField.setPrefWidth(100);
        Button btnAdd = new Button("Adicionar");
        btnAdd.getStyleClass().add("btn-secondary");

        TableView<ItemPedidoFornecedor> tabelaItens = new TableView<>();
        tabelaItens.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaItens.setPrefHeight(160);
        tabelaItens.getColumns().addAll(
                TableUtil.colWidth("Produto", 240, it -> it.getProdutoNome()),
                TableUtil.colWidth("Qtd", 60, it -> String.valueOf(it.getQuantidade())),
                TableUtil.colWidth("Unitario", 110, it -> "R$ " + it.getValorUnitario()),
                TableUtil.colWidth("Subtotal", 110, it -> "R$ " + it.getSubtotal())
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
            BigDecimal valor = p.getPrecoCusto();
            if (!valorField.getText().trim().isEmpty()) {
                try { valor = new BigDecimal(valorField.getText().trim().replace(",", ".")); }
                catch (NumberFormatException ex) { Alertas.erro("Erro", "Valor invalido."); return; }
            }
            ItemPedidoFornecedor it = new ItemPedidoFornecedor();
            it.setProdutoId(p.getId());
            it.setProdutoNome(p.getNome());
            it.setQuantidade(qtd);
            it.setValorUnitario(valor);
            it.setSubtotal(valor.multiply(BigDecimal.valueOf(qtd)));
            itens.add(it);
            atualizarTabela(tabelaItens, totalLabel);
            qtdField.clear(); valorField.clear();
        });

        btnRemover.setOnAction(e -> {
            ItemPedidoFornecedor sel = tabelaItens.getSelectionModel().getSelectedItem();
            if (sel != null) { itens.remove(sel); atualizarTabela(tabelaItens, totalLabel); }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.add(new Label("Fornecedor:*"), 0, 0); grid.add(fornecedor, 1, 0);
        grid.add(new Label("Observacoes:"), 0, 1); grid.add(obs, 1, 1);
        GridPane.setHgrow(fornecedor, Priority.ALWAYS);

        HBox addRow = new HBox(8);
        addRow.setAlignment(Pos.CENTER_LEFT);
        addRow.getChildren().addAll(produtoCombo, qtdField, valorField, btnAdd, btnRemover);
        HBox.setHgrow(produtoCombo, Priority.ALWAYS);

        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        content.getChildren().addAll(grid, new Label("Itens do pedido:"), addRow, tabelaItens, totalLabel);
        getDialogPane().setContent(content);

        getDialogPane().lookupButton(salvar).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            if (fornecedor.getValue() == null) { Alertas.erro("Atencao", "Selecione um fornecedor."); ev.consume(); return; }
            if (itens.isEmpty()) { Alertas.erro("Atencao", "Adicione ao menos um produto."); ev.consume(); return; }
            PedidoFornecedor p = new PedidoFornecedor();
            p.setFornecedorId(fornecedor.getValue().getId());
            p.setObservacoes(obs.getText());
            p.setStatus("PENDENTE");
            BigDecimal total = BigDecimal.ZERO;
            for (ItemPedidoFornecedor it : itens) total = total.add(it.getSubtotal());
            p.setValorTotal(total);
            resultado = p;
        });
    }

    private void atualizarTabela(TableView<ItemPedidoFornecedor> tabela, Label totalLabel) {
        tabela.setItems(FXCollections.observableArrayList(itens));
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedidoFornecedor it : itens) total = total.add(it.getSubtotal());
        totalLabel.setText("Total: R$ " + total);
    }

    public PedidoFornecedor getResultado() { return resultado; }
    public List<ItemPedidoFornecedor> getItens() { return itens; }
}
