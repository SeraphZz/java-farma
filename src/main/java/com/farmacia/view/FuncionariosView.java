package com.farmacia.view;

import com.farmacia.model.Funcionario;
import com.farmacia.service.FuncionarioService;
import com.farmacia.service.ServiceException;
import com.farmacia.util.Alertas;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class FuncionariosView extends VBox {

    private final FuncionarioService service = new FuncionarioService();
    private final TableView<Funcionario> tabela = new TableView<>();

    public FuncionariosView() {
        setSpacing(12);
        setPadding(new Insets(0));

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        Button btnNovo = new Button("+ Novo Funcionario");
        btnNovo.getStyleClass().add("btn-primary");
        Button btnEditar = new Button("Editar");
        btnEditar.getStyleClass().add("btn-secondary");
        Button btnStatus = new Button("Ativar/Desativar");
        btnStatus.getStyleClass().add("btn-danger");
        Button btnAtualizar = new Button("Atualizar");
        btnAtualizar.getStyleClass().add("btn-light");
        toolbar.getChildren().addAll(btnNovo, btnEditar, btnStatus, btnAtualizar);

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabela.getColumns().addAll(
                TableUtil.colWidth("ID", 50, f -> String.valueOf(f.getId())),
                TableUtil.colWidth("Nome", 200, f -> f.getNomeCompleto()),
                TableUtil.colWidth("CPF", 120, f -> f.getCpf()),
                TableUtil.colWidth("Telefone", 120, f -> f.getTelefone() == null ? "-" : f.getTelefone()),
                TableUtil.colWidth("E-mail", 180, f -> f.getEmail()),
                TableUtil.colWidth("Cargo", 130, f -> f.getCargo()),
                TableUtil.colWidth("Turno", 110, f -> f.getTurnoNome() == null ? "-" : f.getTurnoNome()),
                TableUtil.colWidth("Status", 80, f -> f.getStatus())
        );
        VBox.setVgrow(tabela, Priority.ALWAYS);

        getChildren().addAll(toolbar, tabela);

        btnNovo.setOnAction(e -> novo());
        btnEditar.setOnAction(e -> editar());
        btnStatus.setOnAction(e -> alternarStatus());
        btnAtualizar.setOnAction(e -> carregar());
        carregar();
    }

    private void carregar() {
        try {
            tabela.setItems(FXCollections.observableArrayList(service.listar()));
        } catch (ServiceException e) {
            Alertas.erro("Erro", e.getMessage());
        }
    }

    private void novo() {
        FuncionarioDialog dlg = new FuncionarioDialog(null);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.cadastrar(dlg.getResultado(), dlg.getSenha());
                Alertas.info("Sucesso", "Funcionario cadastrado com sucesso.");
                carregar();
            } catch (ServiceException e) {
                Alertas.erro("Erro", e.getMessage());
            }
        }
    }

    private void editar() {
        Funcionario sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um funcionario."); return; }
        FuncionarioDialog dlg = new FuncionarioDialog(sel);
        dlg.showAndWait();
        if (dlg.getResultado() != null) {
            try {
                service.atualizar(dlg.getResultado());
                Alertas.info("Sucesso", "Funcionario atualizado.");
                carregar();
            } catch (ServiceException e) {
                Alertas.erro("Erro", e.getMessage());
            }
        }
    }

    private void alternarStatus() {
        Funcionario sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) { Alertas.erro("Atencao", "Selecione um funcionario."); return; }
        String novoStatus = "ATIVO".equals(sel.getStatus()) ? "INATIVO" : "ATIVO";
        if (!Alertas.confirmar("Confirmar", "Alterar status de " + sel.getNomeCompleto() + " para " + novoStatus + "?")) return;
        try {
            service.definirStatus(sel.getId(), novoStatus);
            Alertas.info("Sucesso", "Status atualizado.");
            carregar();
        } catch (ServiceException e) {
            Alertas.erro("Erro", e.getMessage());
        }
    }
}
