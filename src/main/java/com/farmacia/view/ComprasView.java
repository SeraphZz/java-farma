package com.farmacia.view;

import com.farmacia.model.PedidoFornecedor;
import com.farmacia.service.PedidoFornecedorService;
import com.farmacia.service.ServiceException;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;

public class ComprasView extends VBox {

    private final PedidoFornecedorService service = new PedidoFornecedorService();
    private final TableView<PedidoFornecedor> tabela = new TableView<>();

    public ComprasView() {
        setSpacing(12);
        setPadding(new Insets(0));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Button btnNovo = new Button("+ Novo Pedido de Compra");
        btnNovo.getStyleClass().add("btn-primary");
        Button btnDetalhes = new Button("Ver Detalhes");
        btnDetalhes.getStyleClass().add("btn-secondary");
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-light");
        toolbar.getChildren().addAll(btnNovo, btnDetalhes, btnAtualizar);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().addAll(
                TableUtil.colWidth("ID", 60, p -> "#" + p.getId()),
                TableUtil.colWidth("Data", 140, p -> p.getDataPedido() != null ? p.getDataPedido().format(fmt) : ""),
                TableUtil.colWidth("Fornecedor", 240, p -> p.getFornecedorNome() == null ? "-" : p.getFornecedorNome()),
                TableUtil.colWidth("Total", 120, p -> "R$ " + p.getValorTotal()),
                TableUtil.colWidth("Status", 120, p -> p.getStatus())
        );
        VBox.setVgrow(tabela, Priority.ALWAYS);
        getChildren().addAll(toolbar, tabela);

        btnNovo.setOnAction(e -> novo());
        btnDetalhes.setOnAction(e -> detalhes());
        btnAtualizar.setOnAction(e -> carregar());
        carregar();
    }

    private void carregar() {
        try { tabela.setItems(FXCollections.observableArrayList(service.listarTodos())); }
        catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
    }

    private void novo() {
        CompraDialog dlg = new CompraDialog();
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.cadastrar(dlg.getResultado(), dlg.getItens());
                Alertas.info("Sucesso", "Pedido de compra cadastrado.");
                carregar();
            } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
        }
    }

    private void detalhes() {
        PedidoFornecedor sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um pedido."); return; }
        PedidoFornecedor full = service.buscarPorId(sel.getId());
        DetalhesCompraDialog dlg = new DetalhesCompraDialog(full);
        dlg.showAndWait();
        carregar();
    }
}
