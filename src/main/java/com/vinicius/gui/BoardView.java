package com.vinicius.gui;

import com.vinicius.xadrez.PecaXadrez;
import javafx.geometry.VPos;
import javafx.geometry.Point2D;
import javafx.scene.image.ImageView;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.function.BiConsumer;
import java.util.ArrayList;
import java.util.List;

public class BoardView extends Region {
    private static final double LABEL_GUTTER = 24;
    private final SquareView[][] squares = new SquareView[8][8];
    private final Text[] rankLabels = new Text[8];
    private final Text[] fileLabels = new Text[8];
    private final Pane animationLayer = new Pane();
    private PecaXadrez[][] pieces = new PecaXadrez[8][8];
    private boolean[][] legalMoves;
    private int selectedRow = -1;
    private int selectedColumn = -1;
    private int checkedKingRow = -1;
    private int checkedKingColumn = -1;
    private boolean flipped;

    public BoardView(BiConsumer<Integer, Integer> onSquareSelected) {
        getStyleClass().add("board-frame");
        for (int index = 0; index < 8; index++) {
            rankLabels[index] = coordinate("8");
            fileLabels[index] = coordinate("a");
            getChildren().add(rankLabels[index]);
            getChildren().add(fileLabels[index]);
        }
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                SquareView square = new SquareView(row, column);
                squares[row][column] = square;
                square.setOnMouseClicked(event -> onSquareSelected.accept(square.row(), square.column()));
                getChildren().add(square);
            }
        }
        animationLayer.setMouseTransparent(true);
        getChildren().add(animationLayer);
    }

    private Text coordinate(String value) {
        Text text = new Text(value);
        text.getStyleClass().add("coordinate");
        text.setTextAlignment(TextAlignment.CENTER);
        text.setTextOrigin(VPos.CENTER);
        text.setMouseTransparent(true);
        return text;
    }

    public void render(PecaXadrez[][] pieces, int selectedRow, int selectedColumn,
                       boolean[][] legalMoves, int checkedKingRow, int checkedKingColumn) {
        this.pieces = pieces;
        this.selectedRow = selectedRow;
        this.selectedColumn = selectedColumn;
        this.legalMoves = legalMoves;
        this.checkedKingRow = checkedKingRow;
        this.checkedKingColumn = checkedKingColumn;
        refreshSquares();
    }

    private void refreshSquares() {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                SquareView square = squares[row][column];
                square.setPiece(pieces[row][column]);
                square.setSelected(row == selectedRow && column == selectedColumn);
                boolean target = legalMoves != null && legalMoves[row][column];
                square.setMoveTarget(target, target && pieces[row][column] != null);
                square.setCheckedKing(row == checkedKingRow && column == checkedKingColumn);
            }
        }
        requestLayout();
    }

    public boolean isFlipped() {
        return flipped;
    }

    public void setFlipped(boolean flipped) {
        this.flipped = flipped;
        requestLayout();
    }

    public List<Node> counterRotationNodes() {
        List<Node> nodes = new ArrayList<>(80);
        for (SquareView[] row : squares) {
            for (SquareView square : row) nodes.add(square.pieceImageNode());
        }
        nodes.addAll(List.of(rankLabels));
        nodes.addAll(List.of(fileLabels));
        return nodes;
    }

    public void hidePieceAt(int row, int column) {
        squares[row][column].setPieceVisible(false);
    }

    public ImageView addAnimationPiece(PecaXadrez piece, int row, int column) {
        double cell = cellSize();
        int displayRow = flipped ? 7 - row : row;
        int displayColumn = flipped ? 7 - column : column;
        ImageView image = new ImageView(PieceImages.image(piece));
        image.setPreserveRatio(true);
        image.setFitWidth(cell * 0.82);
        image.setFitHeight(cell * 0.82);
        image.setMouseTransparent(true);
        animationLayer.getChildren().add(image);
        image.relocate(displayColumn * cell + cell * 0.09, displayRow * cell + cell * 0.09);
        return image;
    }

    public Point2D animationDelta(int fromRow, int fromColumn, int toRow, int toColumn) {
        int displayFromRow = flipped ? 7 - fromRow : fromRow;
        int displayFromColumn = flipped ? 7 - fromColumn : fromColumn;
        int displayToRow = flipped ? 7 - toRow : toRow;
        int displayToColumn = flipped ? 7 - toColumn : toColumn;
        double cell = cellSize();
        return new Point2D((displayToColumn - displayFromColumn) * cell,
                (displayToRow - displayFromRow) * cell);
    }

    public void finishAnimation() {
        animationLayer.getChildren().clear();
        for (SquareView[] row : squares) {
            for (SquareView square : row) square.setPieceVisible(true);
        }
    }

    private double cellSize() {
        double available = Math.max(0, Math.min(getWidth(), getHeight()) - LABEL_GUTTER * 2);
        return available / 8;
    }

    @Override
    protected double computePrefWidth(double height) {
        return 760;
    }

    @Override
    protected double computePrefHeight(double width) {
        return 760;
    }

    @Override
    protected void layoutChildren() {
        double cell = cellSize();
        double boardSize = cell * 8;
        double left = (getWidth() - boardSize) / 2;
        double top = (getHeight() - boardSize) / 2;

        for (int displayed = 0; displayed < 8; displayed++) {
            int rank = flipped ? 7 - displayed : displayed;
            int file = flipped ? 7 - displayed : displayed;
            int labelIndex = flipped ? 7 - displayed : displayed;
            Text rankLabel = rankLabels[labelIndex];
            rankLabel.setText(Integer.toString(8 - rank));
            double rankX = flipped ? left + boardSize + 5 : left - LABEL_GUTTER;
            rankLabel.resizeRelocate(rankX, top + displayed * cell + cell / 2 - 8,
                    LABEL_GUTTER - 5, 16);
            Text fileLabel = fileLabels[labelIndex];
            fileLabel.setText(Character.toString((char) ('a' + file)));
            double fileY = flipped ? top - LABEL_GUTTER : top + boardSize + 5;
            fileLabel.resizeRelocate(left + displayed * cell + cell / 2 - 8,
                    fileY, 16, LABEL_GUTTER - 5);

            for (int displayedColumn = 0; displayedColumn < 8; displayedColumn++) {
                int row = flipped ? 7 - displayed : displayed;
                int column = flipped ? 7 - displayedColumn : displayedColumn;
                squares[row][column].resizeRelocate(left + displayedColumn * cell,
                        top + displayed * cell, cell, cell);
            }
        }
        animationLayer.resizeRelocate(left, top, boardSize, boardSize);
    }
}
