package com.vinicius.gui;

import com.vinicius.Exceptions.XadrezException;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PartidaXadrez;
import com.vinicius.xadrez.PecaXadrez;
import com.vinicius.xadrez.XadrezPosicao;
import com.vinicius.xadrez.pecas.Peao;
import com.vinicius.xadrez.pecas.Rei;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class GameScreen extends StackPane {
    private PartidaXadrez game = new PartidaXadrez();
    private final List<PecaXadrez> captured = new ArrayList<>();
    private final BoardView board = new BoardView(this::handleSquareClick);
    private final MoveAnimator moveAnimator = new MoveAnimator();
    private final PromotionPopup promotionPopup = new PromotionPopup();
    private final SidePanel sidePanel = new SidePanel();
    private final Label checkBanner = new Label();
    private final VBox finalOverlay = new VBox(16);
    private final Label winnerLabel = new Label();
    private boolean[][] legalMoves;
    private int selectedRow = -1;
    private int selectedColumn = -1;
    private String feedback;
    private boolean moveAnimating;

    public GameScreen() {
        getStyleClass().add("app-shell");
        BorderPane layout = new BorderPane();
        Label title = new Label("Xadrez");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Uma partida, no seu ritmo.");
        subtitle.getStyleClass().add("app-subtitle");
        VBox heading = new VBox(5, title, subtitle);
        heading.setAlignment(Pos.CENTER_LEFT);
        layout.setTop(heading);
        BorderPane.setMargin(heading, new Insets(34, 48, 0, 48));

        checkBanner.getStyleClass().add("check-banner");
        checkBanner.setVisible(false);
        checkBanner.setManaged(false);
        StackPane boardLayer = new StackPane(board, promotionPopup);
        VBox boardArea = new VBox(14, checkBanner, boardLayer);
        boardArea.setAlignment(Pos.CENTER);
        HBox content = new HBox(36, boardArea, sidePanel);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(24, 42, 34, 42));
        HBox.setHgrow(boardArea, Priority.ALWAYS);
        layout.setCenter(content);
        getChildren().add(layout);
        buildFinalOverlay();
        refresh();
    }

    private void buildFinalOverlay() {
        Label title = new Label("Xeque-mate");
        title.getStyleClass().add("final-title");
        winnerLabel.getStyleClass().add("final-winner");
        Label detail = new Label("A partida terminou.");
        detail.getStyleClass().add("final-detail");
        Button restart = new Button("Jogar novamente");
        restart.getStyleClass().add("primary-button");
        restart.setOnAction(event -> restart());
        finalOverlay.getChildren().setAll(title, winnerLabel, detail, restart);
        finalOverlay.setAlignment(Pos.CENTER);
        finalOverlay.getStyleClass().add("game-over-overlay");
        finalOverlay.setVisible(false);
        finalOverlay.setManaged(false);
        getChildren().add(finalOverlay);
    }

    private void handleSquareClick(int row, int column) {
        if (moveAnimating || promotionPopup.isVisible() || game.getXequemate()) return;
        PecaXadrez piece = game.getPeca()[row][column];
        if (selectedRow < 0) {
            selectPiece(row, column, piece);
            return;
        }
        if (row == selectedRow && column == selectedColumn) {
            clearSelection();
            feedback = null;
            refresh();
            return;
        }
        if (legalMoves != null && legalMoves[row][column]) {
            executeMove(row, column);
            return;
        }
        if (piece != null && piece.getCores() == game.getPlayerAtual()) {
            selectPiece(row, column, piece);
        } else {
            clearSelection();
            feedback = null;
            refresh();
        }
    }

    private void selectPiece(int row, int column, PecaXadrez piece) {
        if (piece == null || piece.getCores() != game.getPlayerAtual()) return;
        try {
            legalMoves = game.movimentosPossiveis(position(row, column));
            selectedRow = row;
            selectedColumn = column;
            feedback = null;
        } catch (XadrezException exception) {
            clearSelection();
            feedback = exception.getMessage();
        }
        refresh();
    }

    private void executeMove(int row, int column) {
        PecaXadrez[][] pieces = game.getPeca();
        PecaXadrez movingPiece = pieces[selectedRow][selectedColumn];
        List<MoveAnimator.PieceMove> moves = new ArrayList<>();
        moves.add(new MoveAnimator.PieceMove(movingPiece, selectedRow, selectedColumn, row, column));
        List<MoveAnimator.Square> hidden = new ArrayList<>();
        if (pieces[row][column] != null) hidden.add(new MoveAnimator.Square(row, column));

        if (movingPiece instanceof Peao && selectedColumn != column && pieces[row][column] == null) {
            hidden.add(new MoveAnimator.Square(selectedRow, column));
        }
        if (movingPiece instanceof Rei && Math.abs(column - selectedColumn) == 2) {
            int rookFromColumn = column > selectedColumn ? selectedColumn + 3 : selectedColumn - 4;
            int rookToColumn = column > selectedColumn ? selectedColumn + 1 : selectedColumn - 1;
            PecaXadrez rook = pieces[selectedRow][rookFromColumn];
            moves.add(new MoveAnimator.PieceMove(rook, selectedRow, rookFromColumn, selectedRow, rookToColumn));
        }

        boolean wasFlipped = board.isFlipped();
        moveAnimating = true;
        moveAnimator.play(board, moves, hidden, () -> {
            moveAnimating = false;
            completeMove(row, column, wasFlipped);
        });
    }

    private void completeMove(int row, int column, boolean wasFlipped) {
        try {
            PecaXadrez taken = game.executadorDeMovimentos(
                    position(selectedRow, selectedColumn), position(row, column));
            if (taken != null) captured.add(taken);
            if (game.getPromocao() != null) {
                promotionPopup.show(game.getPromocao().getCores(), type -> {
                    game.alteraPecaPromovida(type);
                    promotionPopup.dismiss();
                    finishMove(wasFlipped);
                });
                return;
            }
            finishMove(wasFlipped);
        } catch (XadrezException exception) {
            clearSelection();
            feedback = exception.getMessage();
            refresh();
        }
    }

    private void finishMove(boolean wasFlipped) {
        clearSelection();
        feedback = null;
        refresh();
        boolean shouldFlip = game.getPlayerAtual() == Cores.PRETO;
        if (!game.getXequemate() && shouldFlip != wasFlipped) animateOrientation(shouldFlip);
        if (game.getXequemate()) showWinner();
    }

    private void animateOrientation(boolean flipped) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(135), board);
        fadeOut.setToValue(0.42);
        fadeOut.setOnFinished(event -> {
            board.setFlipped(flipped);
            refreshBoard();
            FadeTransition fadeIn = new FadeTransition(Duration.millis(185), board);
            fadeIn.setFromValue(0.42);
            fadeIn.setToValue(1);
            fadeIn.play();
        });
        fadeOut.play();
    }

    private void restart() {
        game = new PartidaXadrez();
        captured.clear();
        clearSelection();
        feedback = null;
        board.setFlipped(false);
        board.setOpacity(1);
        finalOverlay.setVisible(false);
        finalOverlay.setManaged(false);
        refresh();
    }

    private void refresh() {
        refreshBoard();
        sidePanel.update(game, captured, feedback);
        boolean checked = game.getCheck() && !game.getXequemate();
        checkBanner.setText(checked ? "XEQUE  ·  Rei das " + playerName(game.getPlayerAtual()) + " em perigo" : "");
        checkBanner.setVisible(checked);
        checkBanner.setManaged(checked);
    }

    private void refreshBoard() {
        int kingRow = -1;
        int kingColumn = -1;
        if (game.getCheck()) {
            PecaXadrez[][] pieces = game.getPeca();
            for (int row = 0; row < 8; row++) {
                for (int column = 0; column < 8; column++) {
                    PecaXadrez piece = pieces[row][column];
                    if (piece instanceof Rei && piece.getCores() == game.getPlayerAtual()) {
                        kingRow = row;
                        kingColumn = column;
                    }
                }
            }
        }
        board.render(game.getPeca(), selectedRow, selectedColumn, legalMoves, kingRow, kingColumn);
    }

    private void showWinner() {
        winnerLabel.setText("Vitória das " + playerName(game.getPlayerAtual()));
        finalOverlay.setVisible(true);
        finalOverlay.setManaged(true);
        finalOverlay.toFront();
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedColumn = -1;
        legalMoves = null;
    }

    private XadrezPosicao position(int row, int column) {
        return new XadrezPosicao((char) ('a' + column), 8 - row);
    }

    private String playerName(Cores color) {
        return color == Cores.BRANCO ? "brancas" : "pretas";
    }
}
