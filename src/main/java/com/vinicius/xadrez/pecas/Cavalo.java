package com.vinicius.xadrez.pecas;

import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PecaXadrez;

public class Cavalo extends PecaXadrez {

    public Cavalo(Tabuleiro tabuleiro, Cores color) {
        super(tabuleiro, color);
    }

    @Override
    public String toString() {
        return "C";
    }

    private boolean podeMover(Posicao posicao) {
        PecaXadrez p = (PecaXadrez)getTabuleiro().getPecas(posicao);
        return p == null || p.getCores() != getCores();
    }

    @Override
    public boolean[][] movimentosPossiveis() {
        boolean[][] mat = new boolean[getTabuleiro().getLinhas()][getTabuleiro().getColunas()];
        Posicao p = new Posicao(getPosicao().getLinha(),  getPosicao().getColuna());

        p.setValores(posicao.getLinha() - 2 , posicao.getColuna() - 1 );
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() - 2 , posicao.getColuna() + 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() - 1, posicao.getColuna() + 2)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() - 1 , posicao.getColuna() - 2)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 1 , posicao.getColuna() + 2 )  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 2 , posicao.getColuna() + 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 2 , posicao.getColuna() - 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 1 , posicao.getColuna() - 2)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        return mat;
    }

}
