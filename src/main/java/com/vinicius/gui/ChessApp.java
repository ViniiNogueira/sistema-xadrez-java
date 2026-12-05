package com.vinicius.gui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ChessApp extends Application {

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(new GameScreen(), 1240, 760);
        scene.getStylesheets().add(getClass().getResource("/com/vinicius/gui/chess.css").toExternalForm());
        stage.setTitle("Xadrez");
        stage.setMinWidth(900);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
