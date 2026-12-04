package com.vinicius.xadrez.pecas;

import com.vinicius.jogoTabuleiro.Peca;
import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.Cores;
import com.vinicius.xadrez.PartidaXadrez;
import com.vinicius.xadrez.PecaXadrez;

public class Rei extends PecaXadrez {

    /*
     * O rei precisará ter acesso a partida,pois tem algumas jogadas especiais que precisam de algumas informacoes
     * como por exemplo o roque
     * que consiste na troca de posicao entre o rei e a torre
     * com algumas ressalvas: eles n podem ter sido mexidos, nao pode estar em xeque e tem que ter o espaco livre entre eles
     * */

    private PartidaXadrez partidaXadrez;

    public Rei(Tabuleiro tabuleiro, Cores cores, PartidaXadrez partidaXadrez) {
        super(tabuleiro, cores);
        this.partidaXadrez = partidaXadrez;
    }

    @Override
    public String toString() {
        return "R";
    }

    private boolean podeMover(Posicao posicao) {
        PecaXadrez p = (PecaXadrez) getTabuleiro().getPecas(posicao);
        return p == null || p.getCores() != getCores();
    }

    // teste se a torre esta apta para o roque
    private boolean testeTorreRoque(Posicao posicao) {
        PecaXadrez p = (PecaXadrez) getTabuleiro().getPecas(posicao);
        return p != null
                && p instanceof Torre
                && p.getCores() == getCores()
                && p.getContadorMovimentos() == 0;
    }

    @Override
    public boolean[][] movimentosPossiveis() {
        boolean[][] mat = new boolean[getTabuleiro().getLinhas()][getTabuleiro().getColunas()];

        Posicao p = new Posicao(getPosicao().getLinha(), getPosicao().getColuna());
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
        p.setValores(posicao.getLinha(), posicao.getColuna() - 1);
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        //direita
        p.setValores(posicao.getLinha(), posicao.getColuna() + 1);
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        //Diagonais
        p.setValores(posicao.getLinha() - 1, posicao.getColuna() - 1);
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() - 1, posicao.getColuna() + 1);
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 1, posicao.getColuna() - 1);
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        p.setValores(posicao.getLinha() + 1, posicao.getColuna() + 1);
        if (getTabuleiro().posicaoexiste(p) && podeMover(p)) {
            mat[p.getLinha()][p.getColuna()] = true;
        }

        // TODO Roque
        if (getContadorMovimentos() == 0 && !partidaXadrez.getCheck()) {

            /* TODO testa se tem uma torre a 3 casas do rei
                esse é chamado de roque do lado do rei
                pois apos 3 casas tem que ter um torre, a posicao da torre é tirada com base na posicao do rei
                e pra isso tudo acontecer o rei n pode ter se movido
             */
            Posicao posicaoTorre1 = new Posicao(getPosicao().getLinha(), getPosicao().getColuna() + 3);
            if (testeTorreRoque(posicaoTorre1)) {
                Posicao p1 = new Posicao(getPosicao().getLinha(), getPosicao().getColuna() + 1); // testa a casa a direita do rei esta livre
                Posicao p2 = new Posicao(getPosicao().getLinha(), getPosicao().getColuna() + 2); // testa a segunda casa a direita do rei
                if (getTabuleiro().getPecas(p1) == null && getTabuleiro().getPecas(p2) == null) {
                    mat[posicao.getLinha()][posicao.getColuna() + 2] = true;
                }
            }

            // TODO roque do lado da rainha\roque grande , ele vai ter as mesmas caracteristicas
            Posicao posicaoTorre2 = new Posicao(getPosicao().getLinha(), getPosicao().getColuna() - 4); // pois ele volta 4 casas
            if (testeTorreRoque(posicaoTorre2)) {
                Posicao p1 = new Posicao(getPosicao().getLinha(), getPosicao().getColuna() - 1); // testa a casa a esquerda do rei esta livre
                Posicao p2 = new Posicao(getPosicao().getLinha(), getPosicao().getColuna() - 2); // testa a segunda casa a esquerda do rei
                Posicao p3 = new Posicao(getPosicao().getLinha(), getPosicao().getColuna() - 3); // testa a terceira casa a esquerda do rei
                if (getTabuleiro().getPecas(p1) == null && getTabuleiro().getPecas(p2) == null && getTabuleiro().getPecas(p3) == null) {
                    mat[posicao.getLinha()][posicao.getColuna() - 2] = true;
                }
            }
        }
        return mat;
    }
}
