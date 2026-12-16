package com.farmacia.view;

import com.farmacia.dao.PedidoDao;
import com.farmacia.model.Pedido;
import com.farmacia.model.Usuario;
import com.farmacia.service.PedidoService;
import com.farmacia.service.ServiceException;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.format.DateTimeFormatter;

public class PedidosView extends VBox {

    private final Usuario usuario;
    private final PedidoService service = new PedidoService();
    private final PedidoDao dao = new PedidoDao();
    private final TableView<Pedido> tabela = new TableView<>();

    public PedidosView(Usuario usuario) {
        this.usuario = usuario;
        setSpacing(12);
        setPadding(new Insets(0));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Button btnNovo = new Button("+ Novo Pedido");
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
                TableUtil.colWidth("Data", 130, p -> p.getDataPedido() != null ? p.getDataPedido().format(fmt) : ""),
                TableUtil.colWidth("Cliente", 180, p -> p.getClienteNome() == null ? "-" : p.getClienteNome()),
                TableUtil.colWidth("Funcionario", 160, p -> p.getFuncionarioNome() == null ? "-" : p.getFuncionarioNome()),
                TableUtil.colWidth("Total", 110, p -> "R$ " + p.getValorTotal()),
                TableUtil.colWidth("Status", 110, p -> p.getStatus())
        );
        VBox.setVgrow(tabela, Priority.ALWAYS);

        getChildren().addAll(toolbar, tabela);

        btnNovo.setOnAction(e -> novo());
        btnDetalhes.setOnAction(e -> detalhes());
        btnAtualizar.setOnAction(e -> carregar());
        carregar();
    }

    private void carregar() {
        tabela.setItems(FXCollections.observableArrayList(service.listarTodos()));
    }

    private void novo() {
        PedidoDialog dlg = new PedidoDialog(usuario);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.cadastrar(dlg.getResultado(), dlg.getItens());
                Alertas.info("Sucesso", "Pedido cadastrado com sucesso.");
                carregar();
            } catch (ServiceException e) {
                Alertas.erro("Erro", e.getMessage());
            }
        }
    }

    private void detalhes() {
        Pedido sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um pedido."); return; }
        Pedido full = service.buscarPorId(sel.getId());
        DetalhesPedidoDialog dlg = new DetalhesPedidoDialog(full);
        dlg.showAndWait();
        carregar();
    }
}
