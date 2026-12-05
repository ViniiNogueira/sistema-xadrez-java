package com.vinicius.gui;

import com.vinicius.xadrez.Cores;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.function.Consumer;

public class PromotionPopup extends StackPane {
    private final VBox card = new VBox(16);
    private ParallelTransition entranceAnimation;

    public PromotionPopup() {
        getStyleClass().add("promotion-overlay");
        setAccessibleRole(AccessibleRole.PARENT);
        setPickOnBounds(true);
        setVisible(false);
        setManaged(false);
        setOnMouseClicked(event -> event.consume());
        card.getStyleClass().add("promotion-card");
        card.setAlignment(Pos.CENTER);
        getChildren().add(card);
    }

    public void show(Cores color, Consumer<String> onChoice) {
        Label title = new Label("Promover peão");
        title.getStyleClass().add("promotion-title");
        GridPane options = new GridPane();
        options.setHgap(10);
        options.setVgap(10);
        options.setAlignment(Pos.CENTER);
        addOption(options, color, "Dama", "Q", "Q", 0, 0, onChoice);
        addOption(options, color, "Torre", "T", "R", 1, 0, onChoice);
        addOption(options, color, "Bispo", "B", "B", 0, 1, onChoice);
        addOption(options, color, "Cavalo", "C", "N", 1, 1, onChoice);
        card.getChildren().setAll(title, options);
        setOpacity(0);
        card.setScaleX(0.96);
        card.setScaleY(0.96);
        setManaged(true);
        setVisible(true);
        toFront();

        FadeTransition fade = new FadeTransition(Duration.millis(150), this);
        fade.setToValue(1);
        ScaleTransition scale = new ScaleTransition(Duration.millis(170), card);
        scale.setToX(1);
        scale.setToY(1);
        entranceAnimation = new ParallelTransition(fade, scale);
        entranceAnimation.play();
    }

    public void dismiss() {
        if (entranceAnimation != null) {
            entranceAnimation.stop();
            entranceAnimation = null;
        }
        setVisible(false);
        setManaged(false);
        setOpacity(0);
        card.setScaleX(1);
        card.setScaleY(1);
    }

    private void addOption(GridPane options, Cores color, String name, String choice, String imageType,
                           int column, int row, Consumer<String> onChoice) {
        ImageView image = new ImageView(PieceImages.image(color, imageType));
        image.setFitWidth(58);
        image.setFitHeight(58);
        image.setPreserveRatio(true);
        image.setMouseTransparent(true);
        Label label = new Label(name);
        label.getStyleClass().add("promotion-option-label");
        VBox content = new VBox(4, image, label);
        content.setAlignment(Pos.CENTER);
        Button button = new Button();
        button.setGraphic(content);
        button.setAccessibleRole(AccessibleRole.BUTTON);
        button.setAccessibleText("Promover para " + name);
        button.getStyleClass().add("promotion-option");
        button.setOnAction(event -> onChoice.accept(choice));
        options.add(button, column, row);
    }
}
