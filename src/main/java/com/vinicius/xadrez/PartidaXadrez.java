package com.vinicius.xadrez;

import com.vinicius.Exceptions.XadrezException;
import com.vinicius.jogoTabuleiro.Peca;
import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.pecas.*;

import java.util.ArrayList;
import java.util.List;

public class PartidaXadrez {

    private Cores playerAtual;
    private int turno;
    private Tabuleiro tabuleiro;

    private boolean check; // padrao comecar com false
    private boolean xequemate;

    private List<Peca> pecaNoTabuleiro;
    private List<Peca> pecasCapturadas;

    public PartidaXadrez() {
        tabuleiro = new Tabuleiro(8, 8);
        turno = 1;
        playerAtual = Cores.BRANCO;
        pecaNoTabuleiro = new ArrayList<Peca>();
        pecasCapturadas = new ArrayList<Peca>();
        inicializaPecas();
    }

    public Cores getPlayerAtual() {
        return playerAtual;
    }

    public int getTurno() {
        return turno;
    }

    public boolean getCheck() {
        return check;
    }

    public  boolean getXequemate() {
        return xequemate;
    }

    // print tabuleiro
    public PecaXadrez[][] getPeca() {
        PecaXadrez[][] matriz = new PecaXadrez[tabuleiro.getLinhas()][tabuleiro.getColunas()];
        for (int i = 0; i < tabuleiro.getLinhas(); i++) {
            for (int j = 0; j < tabuleiro.getColunas(); j++) {
                matriz[i][j] = (PecaXadrez) tabuleiro.getPecas(i,j);
            }
        }
        return matriz;
    }

    public boolean[][] movimentosPossiveis(XadrezPosicao posicaoOrigem) {
        Posicao posicao = posicaoOrigem.paraPosicao();
        validaPosicaoDeOrigem(posicao);

        return tabuleiro.getPecas(posicao).movimentosPossiveis();
    }

    public PecaXadrez executadorDeMovimentos( XadrezPosicao posicaoOrigem , XadrezPosicao posicaoFinal) {
        Posicao origem = posicaoOrigem.paraPosicao();
        Posicao finall = posicaoFinal.paraPosicao();
        //serve pra validar se a posicao de origem existe
        validaPosicaoDeOrigem(origem);
        validaPosicaoFinal(origem, finall);
        Peca pecaCapturada = realizaMovimento(origem, finall);

        if (testeCheck(playerAtual)) {
            desfazerMovimento(origem, finall, pecaCapturada);
            throw new XadrezException("vc nao pode se colocar em xeque");
        }

        check = (testeCheck(oponente(playerAtual))) ? true : false;


        if (testeXequeMate(oponente(playerAtual))) {
            xequemate = true;
        }
        proximoTurno();
        return (PecaXadrez) pecaCapturada;
    }

    //metodo auxiliar
    private void validaPosicaoDeOrigem(Posicao posicao) {
        if (!tabuleiro.AquiTemUmaPeca(posicao)) {
            throw new XadrezException("nao tem uma peça nessa posicao de origem");
        }

        if (!tabuleiro.getPecas(posicao).haMovimentosPossiveis()) {
            throw new XadrezException("nao existe movimentos possiveis para a peça escolhida");
        }

        if (playerAtual != ((PecaXadrez) tabuleiro.getPecas(posicao)).getCores()) {
            throw  new XadrezException("A peca escolhida nao é sua!");
        }
    }

    private void validaPosicaoFinal(Posicao origem , Posicao finall) {
        if (!tabuleiro.getPecas(origem).movimentosPossiveis(finall)) {
            throw new XadrezException("A peça escolhida nao pode se mover para a posicao de destino");
        }
    }

    private Peca realizaMovimento(Posicao origem, Posicao finall) {
        PecaXadrez p = (PecaXadrez) tabuleiro.removePeca(origem);
        p.incrementarMovimento();
        Peca pecaCapturada = tabuleiro.removePeca(finall);

        tabuleiro.lugarPeca(p ,finall);

        if (pecaCapturada != null) {
            pecaNoTabuleiro.remove(pecaCapturada);
            pecasCapturadas.add(pecaCapturada);
        }


        // Roque pequeno
        if (p instanceof Rei && finall.getColuna() == origem.getColuna() + 2 ) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() + 3);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() + 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(origemTorre);
            tabuleiro.lugarPeca(torre, destinoTorre);
            torre.incrementarMovimento();
        }

        // Roque grande
        if (p instanceof Rei && finall.getColuna() == origem.getColuna() - 2 ) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() - 4);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() - 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(origemTorre);
            tabuleiro.lugarPeca(torre, destinoTorre);
            torre.incrementarMovimento();
        }

        return pecaCapturada;
    }

    private void desfazerMovimento(Posicao origem, Posicao finall, Peca pecaCapturada) {
        PecaXadrez p = (PecaXadrez) tabuleiro.removePeca(finall);
        p.subtraiMovimento();
        tabuleiro.lugarPeca(p, origem);

        if (pecaCapturada != null) {
            tabuleiro.lugarPeca(pecaCapturada, finall);
            pecasCapturadas.remove(pecaCapturada);
            pecaNoTabuleiro.remove(pecaCapturada);
        }

        if (p instanceof Rei && finall.getColuna() == origem.getColuna() + 2 ) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() + 3);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() + 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(destinoTorre);
            tabuleiro.lugarPeca(torre, origemTorre);
            torre.subtraiMovimento();
        }

        // Roque grande
        if (p instanceof Rei && finall.getColuna() == origem.getColuna() - 2 ) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() - 4);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() - 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(destinoTorre);
            tabuleiro.lugarPeca(torre, origemTorre);
            torre.subtraiMovimento();
        }

    }

    private void proximoTurno() {
        turno++;
        playerAtual = (playerAtual == Cores.BRANCO ) ? Cores.PRETO : Cores.BRANCO; // ternario pra alterar a cor ao passar os turnos
                                                                                   // é simples mas funciona e é facil de implementar e alterar
    }

    private Cores oponente(Cores c) {
        return (c == Cores.BRANCO) ? Cores.PRETO : Cores.BRANCO;
    }

    private PecaXadrez rei(Cores c) {
        List<Peca> list = pecaNoTabuleiro.stream().filter( x -> ( (PecaXadrez)x).getCores() == c).toList();
        for (Peca p : list) {
            if (p instanceof Rei) {
                return (PecaXadrez) p;
            }
        }
        throw new IllegalStateException("Nao tem" + c + " rei no tabuleiro");
    }

    private boolean testeCheck(Cores c) {
        Posicao posicaoRei = rei(c).getXadrezPosicao().paraPosicao();
        List<Peca> pecasOponentes = pecaNoTabuleiro.stream().filter( x -> ( (PecaXadrez)x).getCores() == oponente(c)).toList();
        for (Peca p : pecasOponentes) {
            boolean[][] mat = p.movimentosPossiveis();
            if (mat[posicaoRei.getLinha()][posicaoRei.getColuna()] == true) {
                return true;
            }
        }
        return false;
    }

    private boolean testeXequeMate(Cores c) {
        if (!testeCheck(c)) {
            return false;
        }

        List<Peca> lista = pecaNoTabuleiro.stream().filter( x -> ( (PecaXadrez)x).getCores() == oponente(c)).toList();
        for (Peca p : lista) {
            boolean[][] mat = p.movimentosPossiveis();
            for (int i = 0; i< tabuleiro.getLinhas(); i++){
                for (int j = 0; j< tabuleiro.getColunas(); j++){
                    if (mat[i][j] == true) {
                        Posicao origem = ((PecaXadrez) p).getXadrezPosicao().paraPosicao();
                        Posicao destino = new Posicao(i,j);
                        Peca pecaCapturada = realizaMovimento(origem,destino);
                        boolean testecheck  = testeCheck(c);
                        desfazerMovimento(origem,destino, pecaCapturada);
                        if (!testecheck) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;


    }

    private void conversorDePosicao(char coluna, int linha , PecaXadrez peca ) {
        tabuleiro.lugarPeca(peca , new XadrezPosicao(coluna, linha).paraPosicao());
        pecaNoTabuleiro.add(peca);
    }

    private void inicializaPecas(){
        conversorDePosicao('a', 1, new Torre(tabuleiro, Cores.BRANCO));
//        conversorDePosicao('b', 1, new Cavalo(tabuleiro, Cores.BRANCO));
//        conversorDePosicao('c', 1, new Bispo(tabuleiro, Cores.BRANCO));
//        conversorDePosicao('d', 1, new Rainha(tabuleiro, Cores.BRANCO));
        conversorDePosicao('e', 1, new Rei(tabuleiro, Cores.BRANCO, this));
//        conversorDePosicao('f', 1, new Bispo(tabuleiro, Cores.BRANCO));
//        conversorDePosicao('g', 1, new Cavalo(tabuleiro, Cores.BRANCO));
        conversorDePosicao('h', 1, new Torre(tabuleiro, Cores.BRANCO));
        conversorDePosicao('a', 2, new Peao(tabuleiro, Cores.BRANCO));
        conversorDePosicao('b', 2, new Peao(tabuleiro, Cores.BRANCO));
        conversorDePosicao('c', 2, new Peao(tabuleiro, Cores.BRANCO));
        conversorDePosicao('d', 2, new Peao(tabuleiro, Cores.BRANCO));
        conversorDePosicao('e', 2, new Peao(tabuleiro, Cores.BRANCO));
        conversorDePosicao('f', 2, new Peao(tabuleiro, Cores.BRANCO));
        conversorDePosicao('g', 2, new Peao(tabuleiro, Cores.BRANCO));
        conversorDePosicao('h', 2, new Peao(tabuleiro, Cores.BRANCO));

        conversorDePosicao('a', 8, new Torre(tabuleiro, Cores.PRETO));
//        conversorDePosicao('b', 8, new Cavalo(tabuleiro, Cores.PRETO));
//        conversorDePosicao('c', 8, new Bispo(tabuleiro, Cores.PRETO));
//        conversorDePosicao('d', 8, new Rainha(tabuleiro, Cores.PRETO));
        conversorDePosicao('e', 8, new Rei(tabuleiro, Cores.PRETO, this));
//        conversorDePosicao('f', 8, new Bispo(tabuleiro, Cores.PRETO));
//        conversorDePosicao('g', 8, new Cavalo(tabuleiro, Cores.PRETO));
        conversorDePosicao('h', 8, new Torre(tabuleiro, Cores.PRETO));
        conversorDePosicao('a', 7, new Peao(tabuleiro, Cores.PRETO));
        conversorDePosicao('b', 7, new Peao(tabuleiro, Cores.PRETO));
        conversorDePosicao('c', 7, new Peao(tabuleiro, Cores.PRETO));
        conversorDePosicao('d', 7, new Peao(tabuleiro, Cores.PRETO));
        conversorDePosicao('e', 7, new Peao(tabuleiro, Cores.PRETO));
        conversorDePosicao('f', 7, new Peao(tabuleiro, Cores.PRETO));
        conversorDePosicao('g', 7, new Peao(tabuleiro, Cores.PRETO));
        conversorDePosicao('h', 7, new Peao(tabuleiro, Cores.PRETO));
    }


}
