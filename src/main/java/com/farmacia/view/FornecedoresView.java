package com.farmacia.view;

import com.farmacia.model.Fornecedor;
import com.farmacia.service.FornecedorService;
import com.farmacia.service.ServiceException;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class FornecedoresView extends VBox {

    private final FornecedorService service = new FornecedorService();
    private final TableView<Fornecedor> tabela = new TableView<>();

    public FornecedoresView() {
        setSpacing(12);
        setPadding(new Insets(0));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Button btnNovo = new Button("+ Novo Fornecedor");
        btnNovo.getStyleClass().add("btn-primary");
        Button btnEditar = new Button("Editar");
        btnEditar.getStyleClass().add("btn-secondary");
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-light");
        toolbar.getChildren().addAll(btnNovo, btnEditar, btnAtualizar);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().addAll(
                TableUtil.colWidth("ID", 50, f -> String.valueOf(f.getId())),
                TableUtil.colWidth("Razao Social", 240, f -> f.getRazaoSocial()),
                TableUtil.colWidth("Nome Fantasia", 180, f -> f.getNomeFantasia() == null ? "-" : f.getNomeFantasia()),
                TableUtil.colWidth("CNPJ", 150, f -> f.getCnpj() == null ? "-" : f.getCnpj()),
                TableUtil.colWidth("Telefone", 130, f -> f.getTelefone() == null ? "-" : f.getTelefone()),
                TableUtil.colWidth("E-mail", 180, f -> f.getEmail() == null ? "-" : f.getEmail())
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
        FornecedorDialog dlg = new FornecedorDialog(null);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.cadastrar(dlg.getResultado());
                Alertas.info("Sucesso", "Fornecedor cadastrado.");
                carregar();
            } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
        }
    }

    private void editar() {
        Fornecedor sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um fornecedor."); return; }
        FornecedorDialog dlg = new FornecedorDialog(sel);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.atualizar(dlg.getResultado());
                Alertas.info("Sucesso", "Fornecedor atualizado.");
                carregar();
            } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
        }
    }
}
