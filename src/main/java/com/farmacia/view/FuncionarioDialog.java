package com.farmacia.view;

import com.farmacia.dao.TurnoDao;
import com.farmacia.model.Funcionario;
import com.farmacia.model.Turno;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.time.LocalDate;

public class FuncionarioDialog extends Dialog<Funcionario> {

    private Funcionario resultado;
    private String senha;

    public FuncionarioDialog(Funcionario existente) {
        setTitle(existente == null ? "Novo Funcionario" : "Editar Funcionario");
        setHeaderText(null);
        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(salvar, cancelar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        TextField nome = new TextField();
        TextField cpf = new TextField();
        TextField telefone = new TextField();
        TextField email = new TextField();
        DatePicker admissao = new DatePicker(LocalDate.now());
        TextField cargo = new TextField();
        ComboBox<Turno> turno = new ComboBox<>();
        turno.getItems().setAll(new TurnoDao().listarTodos());
        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("ATIVO", "INATIVO");
        status.setValue("ATIVO");
        PasswordField senhaField = new PasswordField();
        senhaField.setPromptText("Minimo 6 caracteres");

        if (existente != null) {
            nome.setText(existente.getNomeCompleto());
            cpf.setText(existente.getCpf());
            telefone.setText(existente.getTelefone());
            email.setText(existente.getEmail());
            if (existente.getDataAdmissao() != null) admissao.setValue(existente.getDataAdmissao());
            cargo.setText(existente.getCargo());
            for (Turno t : turno.getItems()) {
                if (t.getId().equals(existente.getTurnoId())) { turno.setValue(t); break; }
            }
            status.setValue(existente.getStatus());
            senhaField.setVisible(false);
            senhaField.setManaged(false);
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        int row = 0;
        grid.add(new Label("Nome completo:*"), 0, row); grid.add(nome, 1, row++);
        grid.add(new Label("CPF:*"), 0, row); grid.add(cpf, 1, row++);
        grid.add(new Label("Telefone:"), 0, row); grid.add(telefone, 1, row++);
        grid.add(new Label("E-mail:*"), 0, row); grid.add(email, 1, row++);
        grid.add(new Label("Data admissao:*"), 0, row); grid.add(admissao, 1, row++);
        grid.add(new Label("Cargo:*"), 0, row); grid.add(cargo, 1, row++);
        grid.add(new Label("Turno:"), 0, row); grid.add(turno, 1, row++);
        grid.add(new Label("Status:"), 0, row); grid.add(status, 1, row++);
        if (existente == null) {
            grid.add(new Label("Senha inicial:*"), 0, row); grid.add(senhaField, 1, row++);
        }
        GridPane.setHgrow(nome, Priority.ALWAYS);
        getDialogPane().setContent(grid);

        getDialogPane().lookupButton(salvar).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            Funcionario f = new Funcionario();
            if (existente != null) { f.setId(existente.getId()); f.setUsuarioId(existente.getUsuarioId()); }
            f.setNomeCompleto(nome.getText());
            f.setCpf(cpf.getText());
            f.setTelefone(telefone.getText());
            f.setEmail(email.getText());
            f.setDataAdmissao(admissao.getValue());
            f.setCargo(cargo.getText());
            f.setTurnoId(turno.getValue() != null ? turno.getValue().getId() : null);
            f.setStatus(status.getValue());
            senha = senhaField.getText();
            resultado = f;
        });
    }

    public Funcionario getResultado() { return resultado; }
    public String getSenha() { return senha; }
}
