package com.vinicius.xadrez;

import com.vinicius.jogoTabuleiro.Peca;
import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;

public abstract class PecaXadrez extends Peca {

    private Cores cores;
    private int contadorMovimentos = 0;

    public PecaXadrez(Tabuleiro tabuleiro, Cores color) {
        super(tabuleiro);
        this.cores = color;
    }

    public Cores getCores() {
        return cores;
    }

    public int getContadorMovimentos() {
        return contadorMovimentos;
    }

    // contagem de movimentos comeca em zero e vai adicionando movimentos
    public void incrementarMovimento() {
        contadorMovimentos++;
    }

    // contagem de movimentos comeca em zero e subtrai movimento caso seja algo errado
    public void subtraiMovimento() {
        contadorMovimentos--;
    }

    public XadrezPosicao getXadrezPosicao() {
        return XadrezPosicao.dePosicao(posicao);
    }

    // verifica se tem peca adversaria na posicao informada
    public boolean haPecaAdversariaAqui(Posicao posicao) {
        PecaXadrez p = (PecaXadrez) getTabuleiro().getPecas(posicao);
        return p != null &&p.getCores() != cores;


    }

}
