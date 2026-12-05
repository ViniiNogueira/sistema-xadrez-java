package com.vinicius.gui;

import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PartidaXadrez;
import com.vinicius.xadrez.PecaXadrez;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.List;

public class SidePanel extends VBox {
    private final Label turn = new Label();
    private final Label player = new Label();
    private final Label note = new Label();
    private final FlowPane whiteCaptured = new FlowPane(5, 5);
    private final FlowPane blackCaptured = new FlowPane(5, 5);
    private final Button restartButton = new Button("Reiniciar");
    private final PauseTransition restartTimeout = new PauseTransition(Duration.seconds(3));
    private Runnable onRestart;
    private boolean awaitingConfirmation;

    public SidePanel() {
        getStyleClass().add("side-panel");
        setMinWidth(260);
        setPrefWidth(292);
        setMaxWidth(320);
        setPadding(new Insets(26));
        setSpacing(22);

        Label sectionTitle = new Label("PARTIDA");
        sectionTitle.getStyleClass().add("section-label");
        turn.getStyleClass().add("turn-value");
        player.getStyleClass().add("player-value");
        VBox status = new VBox(7, turn, player);
        status.getStyleClass().add("status-block");

        Label capturedTitle = new Label("Peças capturadas");
        capturedTitle.getStyleClass().add("panel-heading");
        Label whiteTitle = new Label("Brancas");
        whiteTitle.getStyleClass().add("captured-label");
        Label blackTitle = new Label("Pretas");
        blackTitle.getStyleClass().add("captured-label");
        whiteCaptured.getStyleClass().add("captured-pieces");
        blackCaptured.getStyleClass().add("captured-pieces");
        VBox captured = new VBox(8, capturedTitle, whiteTitle, whiteCaptured, blackTitle, blackCaptured);
        captured.getStyleClass().add("captured-block");

        restartButton.getStyleClass().add("restart-button");
        restartButton.setMaxWidth(Double.MAX_VALUE);
        restartButton.setOnAction(event -> requestRestart());
        restartTimeout.setOnFinished(event -> resetRestartConfirmation());

        note.getStyleClass().add("panel-note");
        note.setWrapText(true);
        note.setMinHeight(34);
        setAlignment(Pos.TOP_LEFT);
        getChildren().addAll(sectionTitle, status, captured, restartButton, note);
    }

    public void setOnRestart(Runnable onRestart) {
        this.onRestart = onRestart;
    }

    public void resetRestartConfirmation() {
        restartTimeout.stop();
        awaitingConfirmation = false;
        restartButton.setText("Reiniciar");
    }

    private void requestRestart() {
        if (!awaitingConfirmation) {
            awaitingConfirmation = true;
            restartButton.setText("Confirmar?");
            restartTimeout.playFromStart();
            return;
        }
        resetRestartConfirmation();
        if (onRestart != null) onRestart.run();
    }

    public void update(PartidaXadrez game, List<PecaXadrez> capturedPieces, String message) {
        turn.setText("Turno " + game.getTurno());
        player.setText(game.getPlayerAtual() == Cores.BRANCO ? "Brancas jogam" : "Pretas jogam");
        note.setText(message == null || message.isBlank()
                ? "Selecione uma peça para ver os movimentos possíveis." : message);
        whiteCaptured.getChildren().clear();
        blackCaptured.getChildren().clear();
        for (PecaXadrez piece : capturedPieces) {
            FlowPane destination = piece.getCores() == Cores.BRANCO ? whiteCaptured : blackCaptured;
            ImageView image = new ImageView(PieceImages.image(piece));
            image.setFitWidth(32);
            image.setFitHeight(32);
            image.setPreserveRatio(true);
            image.setAccessibleText(piece.getCores() == Cores.BRANCO ? "Peça branca capturada" : "Peça preta capturada");
            destination.getChildren().add(image);
        }
    }
}
