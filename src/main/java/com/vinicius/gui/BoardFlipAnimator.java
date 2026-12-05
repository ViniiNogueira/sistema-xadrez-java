package com.vinicius.gui;

import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.scene.Node;
import javafx.util.Duration;

public class BoardFlipAnimator {
    private ParallelTransition activeAnimation;

    public void play(BoardView board, boolean flipped, Runnable onFinished) {
        stop(board);
        RotateTransition boardRotation = rotation(board, 180);
        activeAnimation = new ParallelTransition(boardRotation);
        for (Node node : board.counterRotationNodes()) {
            activeAnimation.getChildren().add(rotation(node, -180));
        }
        activeAnimation.setOnFinished(event -> {
            board.setFlipped(flipped);
            board.applyCss();
            board.layout();
            board.setRotate(0);
            board.counterRotationNodes().forEach(node -> node.setRotate(0));
            activeAnimation = null;
            onFinished.run();
        });
        activeAnimation.play();
    }

    public void stop(BoardView board) {
        if (activeAnimation != null) {
            activeAnimation.stop();
            activeAnimation = null;
        }
        board.setRotate(0);
        board.counterRotationNodes().forEach(node -> node.setRotate(0));
    }

    private RotateTransition rotation(Node node, double angle) {
        RotateTransition transition = new RotateTransition(Duration.millis(500), node);
        transition.setFromAngle(0);
        transition.setToAngle(angle);
        transition.setInterpolator(Interpolator.EASE_BOTH);
        return transition;
    }
}
