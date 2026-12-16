package com.farmacia.view;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.function.Function;

public class TableUtil {
    private TableUtil() {}

    public static <T> TableColumn<T, String> col(String titulo, Function<T, String> getter) {
        TableColumn<T, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        return c;
    }

    public static <T> TableColumn<T, String> colWidth(String titulo, double w, Function<T, String> getter) {
        TableColumn<T, String> c = col(titulo, getter);
        c.setPrefWidth(w);
        return c;
    }
}
