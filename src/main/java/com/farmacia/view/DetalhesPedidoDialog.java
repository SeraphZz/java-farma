package com.farmacia.view;

import com.farmacia.model.ItemPedido;
import com.farmacia.model.Pedido;
import com.farmacia.service.PedidoService;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;

public class DetalhesPedidoDialog extends Dialog<Void> {

    public DetalhesPedidoDialog(Pedido pedido) {
        setTitle("Detalhes do Pedido #" + pedido.getId());
        setHeaderText(null);
        ButtonType fechar = new ButtonType("Fechar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().add(fechar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        getDialogPane().setPrefWidth(600);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        VBox content = new VBox(12);
        content.setPadding(new Insets(16));

        content.getChildren().add(new Label("Cliente: " + (pedido.getClienteNome() == null ? "-" : pedido.getClienteNome())));
        content.getChildren().add(new Label("Contato: " + (pedido.getClienteContato() == null ? "-" : pedido.getClienteContato())));
        content.getChildren().add(new Label("Data: " + (pedido.getDataPedido() != null ? pedido.getDataPedido().format(fmt) : "-")));
        content.getChildren().add(new Label("Funcionario: " + (pedido.getFuncionarioNome() == null ? "-" : pedido.getFuncionarioNome())));
        if (pedido.getObservacoes() != null && !pedido.getObservacoes().isBlank()) {
            content.getChildren().add(new Label("Observacoes: " + pedido.getObservacoes()));
        }

        TableView<ItemPedido> tabela = new TableView<>();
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
        status.getItems().addAll("PENDENTE", "PROCESSANDO", "CONCLUIDO", "CANCELADO");
        status.setValue(pedido.getStatus());
        Button btnAtualizar = new Button("Atualizar Status");
        btnAtualizar.getStyleClass().add("btn-primary");
        HBox statusBox = new HBox(10);
        statusBox.getChildren().addAll(new Label("Status:"), status, btnAtualizar);
        content.getChildren().add(statusBox);

        btnAtualizar.setOnAction(e -> {
            try {
                new PedidoService().atualizarStatus(pedido.getId(), status.getValue());
                Alertas.info("Sucesso", "Status atualizado.");
            } catch (Exception ex) {
                Alertas.erro("Erro", ex.getMessage());
            }
        });

        getDialogPane().setContent(content);
    }
}
