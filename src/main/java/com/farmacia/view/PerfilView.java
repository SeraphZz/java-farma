package com.farmacia.view;

import com.farmacia.dao.FuncionarioDao;
import com.farmacia.dao.GerenteDao;
import com.farmacia.model.Funcionario;
import com.farmacia.model.Gerente;
import com.farmacia.model.Usuario;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

public class PerfilView extends VBox {

    public PerfilView(Usuario usuario) {
        setSpacing(12);
        setPadding(new Insets(0));

        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(24));

        Label titulo = new Label("Dados do Perfil");
        titulo.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(12);
        int row = 0;
        addRow(grid, row++, "Nome", usuario.getNome());
        addRow(grid, row++, "E-mail", usuario.getEmail());
        addRow(grid, row++, "Perfil de acesso", usuario.getPerfil().name());
        addRow(grid, row++, "Status", usuario.isAtivo() ? "Ativo" : "Inativo");
        if (usuario.getCriadoEm() != null) {
            addRow(grid, row++, "Cadastrado em", usuario.getCriadoEm().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        }

        if (usuario.getPerfil() == com.farmacia.model.Perfil.FUNCIONARIO) {
            Funcionario f = new FuncionarioDao().buscarPorUsuarioId(usuario.getId());
            if (f != null) {
                addRow(grid, row++, "CPF", f.getCpf());
                addRow(grid, row++, "Telefone", f.getTelefone() != null ? f.getTelefone() : "-");
                addRow(grid, row++, "Cargo", f.getCargo());
                addRow(grid, row++, "Admissao", f.getDataAdmissao() != null ? f.getDataAdmissao().toString() : "-");
                addRow(grid, row++, "Turno", f.getTurnoNome() != null ? f.getTurnoNome() : "-");
            }
        } else if (usuario.getPerfil() == com.farmacia.model.Perfil.GERENTE) {
            Gerente g = new GerenteDao().listarTodos().stream()
                    .filter(x -> usuario.getId().equals(x.getUsuarioId())).findFirst().orElse(null);
            if (g != null) {
                addRow(grid, row++, "CPF", g.getCpf());
                addRow(grid, row++, "Telefone", g.getTelefone() != null ? g.getTelefone() : "-");
                addRow(grid, row++, "Admissao", g.getDataAdmissao() != null ? g.getDataAdmissao().toString() : "-");
            }
        }

        card.getChildren().addAll(titulo, grid);
        getChildren().add(card);
    }

    private void addRow(GridPane grid, int row, String label, String value) {
        Label l = new Label(label + ":");
        l.setStyle("-fx-text-fill: #78909c; -fx-font-weight: bold;");
        Label v = new Label(value == null ? "-" : value);
        v.setStyle("-fx-text-fill: #263238;");
        grid.add(l, 0, row);
        grid.add(v, 1, row);
    }
}
