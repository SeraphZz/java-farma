package com.farmacia.view;

import com.farmacia.model.ItemPedidoFornecedor;
import com.farmacia.model.PedidoFornecedor;
import com.farmacia.service.PedidoFornecedorService;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

public class DetalhesCompraDialog extends Dialog<Void> {

    public DetalhesCompraDialog(PedidoFornecedor pedido) {
        setTitle("Detalhes do Pedido de Compra #" + pedido.getId());
        setHeaderText(null);
        ButtonType fechar = new ButtonType("Fechar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().add(fechar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        getDialogPane().setPrefWidth(600);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        VBox content = new VBox(12);
        content.setPadding(new Insets(16));

        content.getChildren().add(new Label("Fornecedor: " + (pedido.getFornecedorNome() == null ? "-" : pedido.getFornecedorNome())));
        content.getChildren().add(new Label("Data: " + (pedido.getDataPedido() != null ? pedido.getDataPedido().format(fmt) : "-")));
        if (pedido.getObservacoes() != null && !pedido.getObservacoes().isBlank()) {
            content.getChildren().add(new Label("Observacoes: " + pedido.getObservacoes()));
        }

        TableView<ItemPedidoFornecedor> tabela = new TableView<>();
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().addAll(
                TableUtil.colWidth("Produto", 220, it -> it.getProdutoNome()),
                TableUtil.colWidth("Qtd", 60, it -> String.valueOf(it.getQuantidade())),
                TableUtil.colWidth("Unitario", 100, it -> "R$ " + it.getValorUnitario()),
                TableUtil.colWidth("Subtotal", 100, it -> "R$ " + it.getSubtotal())
        );
        tabela.setItems(FXCollections.observableArrayList(pedido.getItens()));
        content.getChildren().add(tabela);

        Label total = new Label("Total: R$ " + pedido.getValorTotal());
        total.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #1b5e20;");
        content.getChildren().add(total);

        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("PENDENTE", "ENVIADO", "RECEBIDO", "CANCELADO");
        status.setValue(pedido.getStatus());
        Button btnAtualizar = new Button("Atualizar Status");
        btnAtualizar.getStyleClass().add("btn-primary");
        HBox statusBox = new HBox(10);
        statusBox.getChildren().addAll(new Label("Status:"), status, btnAtualizar);
        content.getChildren().add(statusBox);

        btnAtualizar.setOnAction(e -> {
            try {
                new PedidoFornecedorService().atualizarStatus(pedido.getId(), status.getValue());
                Alertas.info("Sucesso", "Status atualizado. Estoque reposto se RECEBIDO.");
            } catch (Exception ex) {
                Alertas.erro("Erro", ex.getMessage());
            }
        });

        getDialogPane().setContent(content);
    }
}
