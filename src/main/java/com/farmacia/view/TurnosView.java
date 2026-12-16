package com.farmacia.view;

import com.farmacia.model.Funcionario;
import com.farmacia.model.Turno;
import com.farmacia.service.ServiceException;
import com.farmacia.service.TurnoService;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class TurnosView extends VBox {

    private final TurnoService service = new TurnoService();
    private final TableView<Turno> tabela = new TableView<>();
    private final TableView<Funcionario> tabelaFunc = new TableView<>();

    public TurnosView() {
        setSpacing(12);
        setPadding(new Insets(0));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Button btnNovo = new Button("+ Novo Turno");
        btnNovo.getStyleClass().add("btn-primary");
        Button btnEditar = new Button("Editar");
        btnEditar.getStyleClass().add("btn-secondary");
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-light");
        toolbar.getChildren().addAll(btnNovo, btnEditar, btnAtualizar);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.setPrefHeight(240);
        tabela.getColumns().addAll(
                TableUtil.colWidth("ID", 50, t -> String.valueOf(t.getId())),
                TableUtil.colWidth("Nome", 180, t -> t.getNome()),
                TableUtil.colWidth("Inicio", 100, t -> t.getHoraInicio() != null ? t.getHoraInicio().toString() : "-"),
                TableUtil.colWidth("Fim", 100, t -> t.getHoraFim() != null ? t.getHoraFim().toString() : "-"),
                TableUtil.colWidth("Dias", 200, t -> t.getDiasSemana())
        );

        Label lblFunc = new Label("Funcionarios do turno selecionado:");
        lblFunc.getStyleClass().add("section-title");
        tabelaFunc.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabelaFunc.setPrefHeight(160);
        tabelaFunc.getColumns().addAll(
                TableUtil.colWidth("Nome", 240, f -> f.getNomeCompleto()),
                TableUtil.colWidth("Cargo", 160, f -> f.getCargo()),
                TableUtil.colWidth("Status", 100, f -> f.getStatus())
        );

        VBox.setVgrow(tabela, Priority.ALWAYS);
        getChildren().addAll(toolbar, tabela, lblFunc, tabelaFunc);

        btnNovo.setOnAction(e -> novo());
        btnEditar.setOnAction(e -> editar());
        btnAtualizar.setOnAction(e -> carregar());
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> carregarFuncionarios(b));
        carregar();
    }

    private void carregar() {
        try {
            tabela.setItems(FXCollections.observableArrayList(service.listar()));
        } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
    }

    private void carregarFuncionarios(Turno t) {
        if (t == null) { tabelaFunc.setItems(FXCollections.observableArrayList()); return; }
        try {
            tabelaFunc.setItems(FXCollections.observableArrayList(service.listarFuncionariosDoTurno(t.getId())));
        } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
    }

    private void novo() {
        TurnoDialog dlg = new TurnoDialog(null);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.cadastrar(dlg.getResultado());
                Alertas.info("Sucesso", "Turno cadastrado.");
                carregar();
            } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
        }
    }

    private void editar() {
        Turno sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um turno."); return; }
        TurnoDialog dlg = new TurnoDialog(sel);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.atualizar(dlg.getResultado());
                Alertas.info("Sucesso", "Turno atualizado.");
                carregar();
            } catch (ServiceException e) { Alertas.erro("Erro", e.getMessage()); }
        }
    }
}
