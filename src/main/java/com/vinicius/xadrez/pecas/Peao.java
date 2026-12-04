package com.vinicius.xadrez.pecas;

import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PartidaXadrez;
import com.vinicius.xadrez.PecaXadrez;

public class Peao extends PecaXadrez {

    private PartidaXadrez partidaXadrez;

    public Peao(Tabuleiro tabuleiro, Cores color, PartidaXadrez partidaXadrez) {
        super(tabuleiro, color);
        this.partidaXadrez = partidaXadrez;
    }

    @Override
    public boolean[][] movimentosPossiveis() {

        boolean[][] mat = new boolean[getTabuleiro().getLinhas()][getTabuleiro().getColunas()];
        Posicao p = new Posicao(0, 0);

        if (getCores() == Cores.BRANCO) {
            p.setValores(posicao.getLinha() - 1, posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() - 2, posicao.getColuna());
            Posicao p2 = new Posicao(posicao.getLinha() - 1, posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p)
                    && !getTabuleiro().AquiTemUmaPeca(p)
                    && getTabuleiro().posicaoexiste(p2)
                    && !getTabuleiro().AquiTemUmaPeca(p2)
                    && getContadorMovimentos() == 0) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() - 1, posicao.getColuna() - 1);
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() - 1, posicao.getColuna() + 1);
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            // en Passant peças Brancas
            if (posicao.getLinha() == 3) {
                // teste para o lado esquerdo
                Posicao posicaoEsquerda = new Posicao(posicao.getLinha(), posicao.getColuna() - 1);
                if (getTabuleiro().posicaoexiste(posicaoEsquerda)
                        && haPecaAdversariaAqui(posicaoEsquerda)
                        && getTabuleiro().getPecas(posicaoEsquerda) == partidaXadrez.getEnPassant()) {

                    mat[posicaoEsquerda.getLinha() - 1][posicaoEsquerda.getColuna()] = true; // linha 58
                }

                // teste para o lado direito
                Posicao posicaoDireita = new Posicao(posicao.getLinha(), posicao.getColuna() + 1);
                if (getTabuleiro().posicaoexiste(posicaoDireita)
                        && haPecaAdversariaAqui(posicaoDireita)
                        && getTabuleiro().getPecas(posicaoDireita) == partidaXadrez.getEnPassant()) {

                    mat[posicaoDireita.getLinha() - 1][posicaoDireita.getColuna()] = true;
                }
            }

        } else {
            p.setValores(posicao.getLinha() + 1, posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() + 2, posicao.getColuna());
            Posicao p2 = new Posicao(posicao.getLinha() + 1, posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p)
                    && !getTabuleiro().AquiTemUmaPeca(p)
                    && getTabuleiro().posicaoexiste(p2)
                    && !getTabuleiro().AquiTemUmaPeca(p2)
                    && getContadorMovimentos() == 0) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() + 1, posicao.getColuna() - 1);
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() + 1, posicao.getColuna() + 1);
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            // en Passant Peças pretas

            if (posicao.getLinha() == 4) {
                // teste para o lado esquerdo
                Posicao posicaoEsquerda = new Posicao(posicao.getLinha(), posicao.getColuna() - 1);
                if (getTabuleiro().posicaoexiste(posicaoEsquerda)
                        && haPecaAdversariaAqui(posicaoEsquerda)
                        && getTabuleiro().getPecas(posicaoEsquerda) == partidaXadrez.getEnPassant()) {

                    mat[posicaoEsquerda.getLinha() + 1][posicaoEsquerda.getColuna()] = true;
                }

                // teste para o lado direito
                Posicao posicaoDireita = new Posicao(posicao.getLinha(), posicao.getColuna() + 1);
                if (getTabuleiro().posicaoexiste(posicaoDireita)
                        && haPecaAdversariaAqui(posicaoDireita)
                        && getTabuleiro().getPecas(posicaoDireita) == partidaXadrez.getEnPassant()) {

                    mat[posicaoDireita.getLinha() + 1][posicaoDireita.getColuna()] = true;
                }
            }
        }
        return mat;
    }

    @Override
    public String toString() {
        return "P";
    }
}
