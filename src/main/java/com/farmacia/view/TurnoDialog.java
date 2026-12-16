package com.farmacia.view;

import com.farmacia.model.Turno;
import com.farmacia.util.Alertas;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.time.LocalTime;

public class TurnoDialog extends Dialog<Turno> {

    private Turno resultado;

    public TurnoDialog(Turno existente) {
        setTitle(existente == null ? "Novo Turno" : "Editar Turno");
        setHeaderText(null);
        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(salvar, cancelar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        TextField nome = new TextField();
        TextField inicio = new TextField();
        inicio.setPromptText("HH:mm");
        TextField fim = new TextField();
        fim.setPromptText("HH:mm");
        TextField dias = new TextField();
        dias.setPromptText("Ex: SEG,TER,QUA,QUI,SEX");

        if (existente != null) {
            nome.setText(existente.getNome());
            if (existente.getHoraInicio() != null) inicio.setText(existente.getHoraInicio().toString());
            if (existente.getHoraFim() != null) fim.setText(existente.getHoraFim().toString());
            dias.setText(existente.getDiasSemana());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        int row = 0;
        grid.add(new Label("Nome:*"), 0, row); grid.add(nome, 1, row++);
        grid.add(new Label("Hora inicio:*"), 0, row); grid.add(inicio, 1, row++);
        grid.add(new Label("Hora fim:*"), 0, row); grid.add(fim, 1, row++);
        grid.add(new Label("Dias da semana:*"), 0, row); grid.add(dias, 1, row++);
        GridPane.setHgrow(nome, Priority.ALWAYS);
        getDialogPane().setContent(grid);

        getDialogPane().lookupButton(salvar).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            try {
                Turno t = new Turno();
                if (existente != null) t.setId(existente.getId());
                t.setNome(nome.getText());
                t.setHoraInicio(LocalTime.parse(inicio.getText().trim()));
                t.setHoraFim(LocalTime.parse(fim.getText().trim()));
                t.setDiasSemana(dias.getText());
                t.setAtivo(true);
                resultado = t;
            } catch (Exception ex) {
                Alertas.erro("Erro", "Horarios invalidos. Use o formato HH:mm.");
                ev.consume();
            }
        });
    }

    public Turno getResultado() { return resultado; }
}
