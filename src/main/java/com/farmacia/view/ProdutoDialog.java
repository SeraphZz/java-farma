package com.farmacia.view;

import com.farmacia.dao.CategoriaDao;
import com.farmacia.model.Categoria;
import com.farmacia.model.Produto;
import com.farmacia.util.Alertas;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProdutoDialog extends Dialog<Produto> {

    private Produto resultado;

    public ProdutoDialog(Produto existente) {
        setTitle(existente == null ? "Novo Produto" : "Editar Produto");
        setHeaderText(null);
        ButtonType salvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(salvar, cancelar);
        getDialogPane().getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());

        TextField codigo = new TextField();
        TextField nome = new TextField();
        TextArea descricao = new TextArea();
        descricao.setPrefRowCount(2);
        ComboBox<Categoria> categoria = new ComboBox<>();
        categoria.getItems().setAll(new CategoriaDao().listarTodos());
        TextField codigoBarras = new TextField();
        TextField precoCusto = new TextField();
        TextField precoVenda = new TextField();
        TextField qtdEstoque = new TextField();
        TextField estoqueMinimo = new TextField();
        DatePicker validade = new DatePicker();
        ComboBox<String> status = new ComboBox<>();
        status.getItems().addAll("ATIVO", "INATIVO");
        status.setValue("ATIVO");

        if (existente != null) {
            codigo.setText(existente.getCodigo());
            nome.setText(existente.getNome());
            descricao.setText(existente.getDescricao());
            for (Categoria cat : categoria.getItems()) {
                if (cat.getId().equals(existente.getCategoriaId())) { categoria.setValue(cat); break; }
            }
            codigoBarras.setText(existente.getCodigoBarras());
            precoCusto.setText(existente.getPrecoCusto() != null ? existente.getPrecoCusto().toPlainString() : "");
            precoVenda.setText(existente.getPrecoVenda() != null ? existente.getPrecoVenda().toPlainString() : "");
            qtdEstoque.setText(String.valueOf(existente.getQuantidadeEstoque()));
            estoqueMinimo.setText(String.valueOf(existente.getEstoqueMinimo()));
            validade.setValue(existente.getDataValidade());
            status.setValue(existente.getStatus());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        int row = 0;
        grid.add(new Label("Codigo:*"), 0, row); grid.add(codigo, 1, row++);
        grid.add(new Label("Nome:*"), 0, row); grid.add(nome, 1, row++);
        grid.add(new Label("Descricao:"), 0, row); grid.add(descricao, 1, row++);
        grid.add(new Label("Categoria:"), 0, row); grid.add(categoria, 1, row++);
        grid.add(new Label("Codigo de barras:"), 0, row); grid.add(codigoBarras, 1, row++);
        grid.add(new Label("Preco de custo:*"), 0, row); grid.add(precoCusto, 1, row++);
        grid.add(new Label("Preco de venda:*"), 0, row); grid.add(precoVenda, 1, row++);
        grid.add(new Label("Quantidade em estoque:"), 0, row); grid.add(qtdEstoque, 1, row++);
        grid.add(new Label("Estoque minimo:"), 0, row); grid.add(estoqueMinimo, 1, row++);
        grid.add(new Label("Validade:"), 0, row); grid.add(validade, 1, row++);
        grid.add(new Label("Status:"), 0, row); grid.add(status, 1, row++);
        GridPane.setHgrow(codigo, Priority.ALWAYS);
        getDialogPane().setContent(grid);

        getDialogPane().lookupButton(salvar).addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {
            Produto p = new Produto();
            if (existente != null) p.setId(existente.getId());
            p.setCodigo(codigo.getText());
            p.setNome(nome.getText());
            p.setDescricao(descricao.getText());
            p.setCategoriaId(categoria.getValue() != null ? categoria.getValue().getId() : null);
            p.setCodigoBarras(codigoBarras.getText());
            try {
                p.setPrecoCusto(new BigDecimal(precoCusto.getText().trim().isEmpty() ? "0" : precoCusto.getText().trim().replace(",", ".")));
                p.setPrecoVenda(new BigDecimal(precoVenda.getText().trim().isEmpty() ? "0" : precoVenda.getText().trim().replace(",", ".")));
            } catch (NumberFormatException e) {
                Alertas.erro("Erro", "Precos devem ser numeros validos.");
                ev.consume();
                return;
            }
            try {
                p.setQuantidadeEstoque(Integer.parseInt(qtdEstoque.getText().trim().isEmpty() ? "0" : qtdEstoque.getText().trim()));
                p.setEstoqueMinimo(Integer.parseInt(estoqueMinimo.getText().trim().isEmpty() ? "0" : estoqueMinimo.getText().trim()));
            } catch (NumberFormatException e) {
                Alertas.erro("Erro", "Quantidades devem ser numeros inteiros.");
                ev.consume();
                return;
            }
            p.setDataValidade(validade.getValue());
            p.setStatus(status.getValue());
            resultado = p;
        });
    }

    public Produto getResultado() {
        return resultado != null ? resultado : getResult();
    }
}
