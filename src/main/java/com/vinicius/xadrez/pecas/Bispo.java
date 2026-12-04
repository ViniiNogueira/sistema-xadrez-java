package com.vinicius.xadrez.pecas;

import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PecaXadrez;

public class Bispo extends PecaXadrez {

    /*
    * Bispo anda somente nas diagonais
    *  dps quero tentar fazer a mov. de uma forma mais simples
    *  talvez percorrer e verificar se as posicoes sao iguas
    * */
    public Bispo(Tabuleiro tabuleiro, Cores color) {
        super(tabuleiro, color);
    }

    @Override
    public boolean[][] movimentosPossiveis() {
        boolean[][] mat = new boolean[getTabuleiro().getLinhas()][getTabuleiro().getColunas()];

        Posicao p = new  Posicao(0, 0);


        // noroeste
        p.setValores(posicao.getLinha() -1, posicao.getColuna() - 1);
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setValores(p.getLinha() - 1, p.getColuna() - 1);
        }
        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        // nordeste
        p.setValores(posicao.getLinha() - 1 , posicao.getColuna() + 1);
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setValores(p.getLinha() - 1, p.getColuna() + 1);
        }
        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        //sudeste
        p.setValores(posicao.getLinha() + 1 , posicao.getColuna() + 1);
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setValores(p.getLinha() + 1, p.getColuna() + 1);
        }
        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        // sudoeste
        p.setValores(posicao.getLinha() + 1, posicao.getColuna() - 1 );
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setValores(p.getLinha() + 1, p.getColuna() - 1);
        }
        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        return mat;
    }

    @Override
    public String toString() {
        return "B";
    }
}
