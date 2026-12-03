package com.vinicius.application;


import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PartidaXadrez;
import com.vinicius.xadrez.PecaXadrez;
import com.vinicius.xadrez.XadrezPosicao;

import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

//Classe de interaface com metodo de print do tabuleiro
public class UI {

    // https://stackoverflow.com/questions/5762491/how-to-print-color-in-console-using-system-out-println

    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";

    public static final String ANSI_BLACK_BACKGROUND = "\u001B[40m";
    public static final String ANSI_RED_BACKGROUND = "\u001B[41m";
    public static final String ANSI_GREEN_BACKGROUND = "\u001B[42m";
    public static final String ANSI_YELLOW_BACKGROUND = "\u001B[43m";
    public static final String ANSI_BLUE_BACKGROUND = "\u001B[44m";
    public static final String ANSI_PURPLE_BACKGROUND = "\u001B[45m";
    public static final String ANSI_CYAN_BACKGROUND = "\u001B[46m";
    public static final String ANSI_WHITE_BACKGROUND = "\u001B[47m";

    // https://stackoverflow.com/questions/2979383/java-clear-the-console
    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }


    public static void printaPartida(PartidaXadrez partidaXadrez, List<PecaXadrez> capturada) {
        printTabuleiro(partidaXadrez.getPeca());
        System.out.println();
        printaPecasCapturadas(capturada);
        System.out.println("Turno:" +  partidaXadrez.getTurno());
        if (!partidaXadrez.getXequemate()) {


            System.out.println("Aguardando jogador: " + partidaXadrez.getPlayerAtual());
            if (partidaXadrez.getCheck()) {
                System.out.println("XEQUE!");
            }


        } else {
            System.out.println("XEQUEMATE!");
            System.out.println("vencedor: " + partidaXadrez.getPlayerAtual());
        }



    }

    public static XadrezPosicao lePosicaoXadrez(Scanner sc) {
        try {
            String s = sc.nextLine();
            char coluna = s.charAt(0);
            int linha = Integer.parseInt(s.substring(1));
            return new XadrezPosicao(coluna, linha);
        } catch (RuntimeException e) {
            throw new InputMismatchException("Erro lendo a posicao, valores validos de a1 até h8");
        }
    }

    public static void printTabuleiro(PecaXadrez[][] pecas) {
        for (int i = 0; i < pecas.length; i++) {
            System.out.print( 8 - i + " ");
            for (int j = 0; j < pecas.length; j++) {
                printPeca(pecas[i][j] , false);
            }
            System.out.println();
        }
        System.out.println("  a b c d e f g h ");
    }

    public static void printTabuleiro(PecaXadrez[][] pecas , boolean[][] movimentosPossiveis) {
        for (int i = 0; i < pecas.length; i++) {
            System.out.print( 8 - i + " ");
            for (int j = 0; j < pecas.length; j++) {
                printPeca(pecas[i][j] , movimentosPossiveis[i][j]);
            }
            System.out.println();
        }
        System.out.println("  a b c d e f g h ");
    }


    //metodo interno auxiliar
    private static void printPeca(PecaXadrez peca, boolean backGround) {
        if (backGround == true) {
            System.out.print(ANSI_BLUE_BACKGROUND);
        }
        if (peca == null) {
            System.out.print("-" + ANSI_RESET);
        }
        else {
            if (peca.getCores()== Cores.BRANCO) {
                System.out.print(ANSI_WHITE + peca + ANSI_RESET);
            }
            else {
                System.out.print(ANSI_YELLOW + peca + ANSI_RESET);
            }
        }
        System.out.print(" ");
    }

    private static void printaPecasCapturadas (List<PecaXadrez> pecasCapturadas) {
        List<PecaXadrez> brancasCapturaddas = pecasCapturadas.stream().filter( x -> x.getCores() == Cores.BRANCO).toList();
        List<PecaXadrez> pretasCapturaddas = pecasCapturadas.stream().filter( x -> x.getCores() == Cores.PRETO).toList();
        System.out.println("pecas capturadas:");
        System.out.print("pecas brancas:");
        System.out.println(ANSI_WHITE);
        System.out.print(Arrays.toString(brancasCapturaddas.toArray()));
        System.out.println(ANSI_RESET);
        System.out.print("pecas pretas:");
        System.out.println(ANSI_YELLOW);
        System.out.print(Arrays.toString(pretasCapturaddas.toArray()));
        System.out.println(ANSI_RESET);
    }

}
