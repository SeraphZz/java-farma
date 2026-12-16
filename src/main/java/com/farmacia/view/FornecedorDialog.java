package com.farmacia.view;

import com.farmacia.model.Fornecedor;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

public class FornecedorDialog extends Dialog<Fornecedor> {

    private Fornecedor resultado;

    public FornecedorDialog(Fornecedor existente) {
        setTitle(existente == null ? "Novo Fornecedor" : "Editar Fornecedor");
        setHeaderText(null);
        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(salvar, cancelar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        TextField razao = new TextField();
        TextField fantasia = new TextField();
        TextField cnpj = new TextField();
        TextField telefone = new TextField();
        TextField email = new TextField();
        TextField endereco = new TextField();

        if (existente != null) {
            razao.setText(existente.getRazaoSocial());
            fantasia.setText(existente.getNomeFantasia());
            cnpj.setText(existente.getCnpj());
            telefone.setText(existente.getTelefone());
            email.setText(existente.getEmail());
            endereco.setText(existente.getEndereco());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(16));
        int row = 0;
        grid.add(new Label("Razao social:*"), 0, row); grid.add(razao, 1, row++);
        grid.add(new Label("Nome fantasia:"), 0, row); grid.add(fantasia, 1, row++);
        grid.add(new Label("CNPJ:"), 0, row); grid.add(cnpj, 1, row++);
        grid.add(new Label("Telefone:"), 0, row); grid.add(telefone, 1, row++);
        grid.add(new Label("E-mail:"), 0, row); grid.add(email, 1, row++);
        grid.add(new Label("Endereco:"), 0, row); grid.add(endereco, 1, row++);
        GridPane.setHgrow(razao, Priority.ALWAYS);
        getDialogPane().setContent(grid);

        getDialogPane().lookupButton(salvar).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            Fornecedor f = new Fornecedor();
            if (existente != null) f.setId(existente.getId());
            f.setRazaoSocial(razao.getText());
            f.setNomeFantasia(fantasia.getText());
            f.setCnpj(cnpj.getText().trim().isEmpty() ? null : cnpj.getText().trim());
            f.setTelefone(telefone.getText());
            f.setEmail(email.getText());
            f.setEndereco(endereco.getText());
            f.setAtivo(true);
            resultado = f;
        });
    }

    public Fornecedor getResultado() { return resultado; }
}
