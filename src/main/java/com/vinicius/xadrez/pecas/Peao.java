package com.vinicius.xadrez.pecas;

import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PecaXadrez;

public class Peao extends PecaXadrez {
    public Peao(Tabuleiro tabuleiro, Cores color) {
        super(tabuleiro, color);
    }

    @Override
    public boolean[][] movimentosPossiveis() {

        boolean[][] mat = new boolean[getTabuleiro().getLinhas()][getTabuleiro().getColunas()];
        Posicao p = new  Posicao(0, 0);

        if (getCores() == Cores.BRANCO) {
            p.setValores(posicao.getLinha() -1 ,  posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() - 2 ,  posicao.getColuna());
            Posicao p2 = new  Posicao(posicao.getLinha() - 1 ,  posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p)
                    && !getTabuleiro().AquiTemUmaPeca(p)
                    && getTabuleiro().posicaoexiste(p2)
                    && !getTabuleiro().AquiTemUmaPeca(p2)
                    && getContadorMovimentos() == 0) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() - 1 , posicao.getColuna() - 1 );
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() - 1 , posicao.getColuna() + 1 );
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

        } else {

            p.setValores(posicao.getLinha() + 1 ,  posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() + 2 ,  posicao.getColuna());
            Posicao p2 = new  Posicao(posicao.getLinha() + 1 ,  posicao.getColuna());
            if (getTabuleiro().posicaoexiste(p)
                    && !getTabuleiro().AquiTemUmaPeca(p)
                    && getTabuleiro().posicaoexiste(p2)
                    && !getTabuleiro().AquiTemUmaPeca(p2)
                    && getContadorMovimentos() == 0) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() + 1 , posicao.getColuna() - 1 );
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }

            p.setValores(posicao.getLinha() + 1 , posicao.getColuna() + 1 );
            if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
                mat[p.getLinha()][p.getColuna()] = true;
            }
        }
        return mat;
    }

    @Override
    public String toString() {
        return "P";
    }
}
