package com.vinicius.application;

import com.vinicius.Exceptions.XadrezException;
import com.vinicius.xadrez.PartidaXadrez;
import com.vinicius.xadrez.PecaXadrez;
import com.vinicius.xadrez.XadrezPosicao;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Program {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        PartidaXadrez partidaXadrez = new PartidaXadrez();
        List<PecaXadrez> capturada = new ArrayList<>();

        while (!partidaXadrez.getXequemate()) {
                try {
                    UI.clearScreen();
                    UI.printaPartida(partidaXadrez, capturada); // cria classe User Interface pra print do tabuleiro
                    System.out.println();
                    System.out.println("Digite a posicao de origem");
                    XadrezPosicao origem = UI.lePosicaoXadrez(sc);

                    boolean[][] movimentosPossiveis = partidaXadrez.movimentosPossiveis(origem);
                    UI.clearScreen();
                    UI.printTabuleiro(partidaXadrez.getPeca() , movimentosPossiveis);


                    System.out.println("Posicao de destino: ");
                    XadrezPosicao destino = UI.lePosicaoXadrez(sc);

                    PecaXadrez pecaCapturada = partidaXadrez.executadorDeMovimentos(origem, destino);

                    if (pecaCapturada != null) {
                        capturada.add(pecaCapturada);
                    }

                    if (partidaXadrez.getPromocao() != null) {
                        System.out.println("Entre com a peca (Bispo, Cavalo, Torre ou Rainha B/C/T/Q)");
                        String tipo = sc.nextLine().toUpperCase();
                        // verifica enquanto o jogador nao digitou a peca certa
                        while (!tipo.equals("B") && !tipo.equals("C") &&  !tipo.equals("T") && !tipo.equals("Q")){
                            System.out.println("Valor invalido! Entre com a peca (Bispo, Cavalo, Torre ou Rainha B/C/T/Q)");
                            tipo = sc.nextLine().toUpperCase();
                        }
                        partidaXadrez.alteraPecaPromovida(tipo);
                    }


                } catch (XadrezException | InputMismatchException e) {
                    System.out.println(e.getMessage());
                    sc.nextLine();
                }
        }
        UI.clearScreen();
        UI.printaPartida(partidaXadrez, capturada);


    }
}
