package com.vinicius.gui;

import com.vinicius.xadrez.PecaXadrez;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Point2D;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.List;

public class MoveAnimator {
    private ParallelTransition activeAnimation;
    public record Square(int row, int column) {
    }

    public record PieceMove(PecaXadrez piece, int fromRow, int fromColumn, int toRow, int toColumn) {
    }

    public void play(BoardView board, List<PieceMove> moves, List<Square> hiddenSquares, Runnable onFinished) {
        ParallelTransition animation = new ParallelTransition();
        for (PieceMove move : moves) {
            board.hidePieceAt(move.fromRow(), move.fromColumn());
            ImageView image = board.addAnimationPiece(move.piece(), move.fromRow(), move.fromColumn());
            Point2D delta = board.animationDelta(move.fromRow(), move.fromColumn(), move.toRow(), move.toColumn());
            TranslateTransition slide = new TranslateTransition(Duration.millis(200), image);
            slide.setByX(delta.getX());
            slide.setByY(delta.getY());
            slide.setInterpolator(Interpolator.EASE_BOTH);
            animation.getChildren().add(slide);
        }
        for (Square square : hiddenSquares) board.hidePieceAt(square.row(), square.column());
        animation.setOnFinished(event -> {
            board.finishAnimation();
            activeAnimation = null;
            onFinished.run();
        });
        activeAnimation = animation;
        animation.play();
    }

    public void stop(BoardView board) {
        if (activeAnimation != null) {
            activeAnimation.stop();
            activeAnimation = null;
        }
        board.finishAnimation();
    }
}
