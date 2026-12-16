package com.farmacia.view;

import com.farmacia.model.Gerente;
import com.farmacia.service.GerenteService;
import com.farmacia.service.ServiceException;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class GerentesView extends VBox {

    private final GerenteService service = new GerenteService();
    private final TableView<Gerente> tabela = new TableView<>();

    public GerentesView() {
        setSpacing(12);
        setPadding(new Insets(0));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Button btnNovo = new Button("+ Novo Gerente");
        btnNovo.getStyleClass().add("btn-primary");
        Button btnEditar = new Button("Editar");
        btnEditar.getStyleClass().add("btn-secondary");
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-light");
        toolbar.getChildren().addAll(btnNovo, btnEditar, btnAtualizar);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().addAll(
                TableUtil.colWidth("ID", 50, g -> String.valueOf(g.getId())),
                TableUtil.colWidth("Nome", 220, g -> g.getNomeCompleto()),
                TableUtil.colWidth("CPF", 130, g -> g.getCpf()),
                TableUtil.colWidth("Telefone", 130, g -> g.getTelefone() == null ? "-" : g.getTelefone()),
                TableUtil.colWidth("E-mail", 200, g -> g.getEmail()),
                TableUtil.colWidth("Admissao", 110, g -> g.getDataAdmissao() != null ? g.getDataAdmissao().toString() : "-"),
                TableUtil.colWidth("Status", 90, g -> g.getStatus())
        );
        VBox.setVgrow(tabela, Priority.ALWAYS);
        getChildren().addAll(toolbar, tabela);

        btnNovo.setOnAction(e -> novo());
        btnEditar.setOnAction(e -> editar());
        btnAtualizar.setOnAction(e -> carregar());
        carregar();
    }

    private void carregar() {
        try { tabela.setItems(FXCollections.observableArrayList(service.listar())); }
        catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
    }

    private void novo() {
        GerenteDialog dlg = new GerenteDialog(null);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.cadastrar(dlg.getResultado(), dlg.getSenha());
                Alertas.info("Sucesso", "Gerente cadastrado.");
                carregar();
            } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
        }
    }

    private void editar() {
        Gerente sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um gerente."); return; }
        GerenteDialog dlg = new GerenteDialog(sel);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.atualizar(dlg.getResultado());
                Alertas.info("Sucesso", "Gerente atualizado.");
                carregar();
            } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
        }
    }
}
