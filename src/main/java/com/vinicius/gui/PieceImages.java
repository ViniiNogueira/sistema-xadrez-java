package com.vinicius.gui;

import com.vinicius.xadrez.PecaXadrez;
import com.vinicius.xadrez.pecas.Bispo;
import com.vinicius.xadrez.pecas.Cavalo;
import com.vinicius.xadrez.pecas.Peao;
import com.vinicius.xadrez.pecas.Rainha;
import com.vinicius.xadrez.pecas.Rei;
import com.vinicius.xadrez.pecas.Torre;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;

public final class PieceImages {
    private static final Map<String, Image> CACHE = new HashMap<>();

    private PieceImages() {
    }

    public static Image image(PecaXadrez piece) {
        String type;
        if (piece instanceof Rei) type = "K";
        else if (piece instanceof Rainha) type = "Q";
        else if (piece instanceof Torre) type = "R";
        else if (piece instanceof Bispo) type = "B";
        else if (piece instanceof Cavalo) type = "N";
        else if (piece instanceof Peao) type = "P";
        else throw new IllegalArgumentException("Tipo de peça desconhecido: " + piece.getClass().getName());

        return image(piece.getCores(), type);
    }

    public static Image image(com.vinicius.xadrez.Cores color, String type) {
        String colorCode = color.name().equals("BRANCO") ? "w" : "b";
        String path = "/pecas/" + colorCode + type + ".png";
        return CACHE.computeIfAbsent(path,
                key -> new Image(PieceImages.class.getResourceAsStream(key)));
    }
}
