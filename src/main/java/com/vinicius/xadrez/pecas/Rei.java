package com.vinicius.xadrez.pecas;

import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PecaXadrez;

public class Rei extends PecaXadrez {
    public Rei(Tabuleiro tabuleiro, Cores cores) {
        super(tabuleiro, cores);
    }

    @Override
    public String toString() {
        return "R";
    }

    private boolean podeMover(Posicao posicao) {
        PecaXadrez p = (PecaXadrez)getTabuleiro().getPecas(posicao);
        return p == null || p.getCores() != getCores();
    }
    @Override
    public boolean[][] movimentosPossiveis() {
         boolean[][] mat = new boolean[getTabuleiro().getColunas()][getTabuleiro().getColunas()];

        Posicao p = new Posicao(getPosicao().getLinha(),  getPosicao().getColuna());
         // linha acima
         p.setValores(p.getLinha() - 1, p.getColuna());
         if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
             mat[p.getLinha()][p.getColuna()] = true;
         }


         //linha a baixo
        p.setValores(posicao.getLinha() + 1, posicao.getColuna());
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        // a esquerda
        p.setValores(posicao.getLinha(), posicao.getColuna() - 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        //direita
        p.setValores(posicao.getLinha(), posicao.getColuna() + 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        //Diagonais
        p.setValores(posicao.getLinha() - 1 , posicao.getColuna() - 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() - 1 , posicao.getColuna() + 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 1 , posicao.getColuna() - 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 1 , posicao.getColuna() + 1)  ;
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }


         return mat;
    }
}
