package com.vinicius.xadrez.pecas;

import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PecaXadrez;

public class Rainha extends PecaXadrez {

    /*
     * A rainha é a mistura da torre com o bispo
     * Entao é só copiar o cod das 2 pecas existentes
     *
     * */
    public Rainha(Tabuleiro tabuleiro, Cores color) {
        super(tabuleiro, color);
    }

    @Override
    public boolean[][] movimentosPossiveis() {
        boolean[][] mat = new boolean[getTabuleiro().getLinhas()][getTabuleiro().getColunas()];

        Posicao p = new  Posicao(0, 0);


        // para cima
        p.setValores(posicao.getLinha() -1, posicao.getColuna());
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setLinha(p.getLinha() -1);
        }

        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        // para esquerda
        p.setValores(posicao.getLinha(), posicao.getColuna() -1);
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setColuna(p.getColuna() -1);
        }
        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        //direita
        p.setValores(posicao.getLinha(), posicao.getColuna() +1);
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setColuna(p.getColuna() +1);
        }

        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        // para baixo
        p.setValores(posicao.getLinha() +1, posicao.getColuna());
        while (getTabuleiro().posicaoexiste(p) && !getTabuleiro().AquiTemUmaPeca(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
            p.setLinha(p.getLinha() +1);
        }

        if (getTabuleiro().posicaoexiste(p) && haPecaAdversariaAqui(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        // TODO diagonais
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
        return "Q";
    }
}
