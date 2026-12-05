package com.vinicius.gui;

import com.vinicius.xadrez.PecaXadrez;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

public class SquareView extends StackPane {
    private final int row;
    private final int column;
    private final ImageView pieceView = new ImageView();
    private final Circle targetMarker = new Circle();

    public SquareView(int row, int column) {
        this.row = row;
        this.column = column;
        getStyleClass().add(((row + column) % 2 == 0) ? "square-light" : "square-dark");
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFocusTraversable(true);
        setAccessibleRole(AccessibleRole.BUTTON);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        pieceView.setPreserveRatio(true);
        pieceView.fitWidthProperty().bind(widthProperty().multiply(0.82));
        pieceView.fitHeightProperty().bind(heightProperty().multiply(0.82));
        pieceView.setMouseTransparent(true);
        targetMarker.getStyleClass().add("move-marker");
        targetMarker.radiusProperty().bind(widthProperty().multiply(0.13));
        targetMarker.setVisible(false);
        targetMarker.setMouseTransparent(true);
        StackPane.setAlignment(pieceView, Pos.CENTER);
        StackPane.setAlignment(targetMarker, Pos.CENTER);
        getChildren().addAll(targetMarker, pieceView);
        setAccessibleText("Casa " + (char) ('a' + column) + (8 - row));
    }

    public int row() {
        return row;
    }

    public int column() {
        return column;
    }

    public void setPiece(PecaXadrez piece) {
        pieceView.setImage(piece == null ? null : PieceImages.image(piece));
    }

    public void setPieceVisible(boolean visible) {
        pieceView.setVisible(visible);
    }

    public Node pieceImageNode() {
        return pieceView;
    }

    public void setSelected(boolean selected) {
        toggleStyle("square-selected", selected);
    }

    public void setMoveTarget(boolean target, boolean capture) {
        targetMarker.setVisible(target && !capture);
        toggleStyle("square-capture", target && capture);
    }

    public void setCheckedKing(boolean checked) {
        toggleStyle("square-check", checked);
    }

    private void toggleStyle(String style, boolean enabled) {
        if (enabled && !getStyleClass().contains(style)) getStyleClass().add(style);
        else if (!enabled) getStyleClass().remove(style);
    }
}
