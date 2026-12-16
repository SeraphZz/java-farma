package com.farmacia.view;

import com.farmacia.model.Usuario;
import com.farmacia.service.AuthService;
import com.farmacia.service.ServiceException;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginView extends StackPane {

    private final Stage stage;
    private final AuthService authService = new AuthService();

    public LoginView(Stage stage) {
        this.stage = stage;
        getStyleClass().add("login-bg");

        VBox card = new VBox(12);
        card.getStyleClass().add("login-card");
        card.setMaxWidth(360);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        Label titulo = new Label("Farmacia");
        titulo.getStyleClass().add("login-title");
        Label sub = new Label("Sistema de Gerenciamento");
        sub.getStyleClass().add("login-subtitle");

        TextField emailField = new TextField();
        emailField.setPromptText("E-mail");
        PasswordField senhaField = new PasswordField();
        senhaField.setPromptText("Senha");

        Button entrar = new Button("Entrar");
        entrar.getStyleClass().add("btn-primary");
        entrar.setMaxWidth(Double.MAX_VALUE);
        entrar.setPrefHeight(38);

        Label erro = new Label();
        erro.setStyle("-fx-text-fill: #c62828;");
        erro.setWrapText(true);
        erro.setVisible(false);

        Runnable acao = () -> {
            try {
                Usuario u = authService.login(emailField.getText(), senhaField.getText());
                abrirMain(u);
            } catch (ServiceException ex) {
                erro.setText(ex.getMessage());
                erro.setVisible(true);
            } catch (Exception ex) {
                erro.setText("Erro ao conectar ao sistema. Verifique o banco de dados.");
                erro.setVisible(true);
            }
        };
        entrar.setOnAction(e -> acao.run());
        senhaField.setOnAction(e -> acao.run());

        card.getChildren().addAll(titulo, sub, new Separator(), emailField, senhaField, entrar, erro);
        card.setAlignment(Pos.TOP_LEFT);
        getChildren().add(card);
        StackPane.setAlignment(card, Pos.CENTER);
        StackPane.setMargin(card, new Insets(20));
    }

    private void abrirMain(Usuario u) {
        MainView mainView = new MainView(stage, u);
        Scene scene = new Scene(mainView, 1200, 720);
        scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
        stage.setTitle("Farmacia - " + u.getNome() + " (" + u.getPerfil() + ")");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.centerOnScreen();
    }
}
