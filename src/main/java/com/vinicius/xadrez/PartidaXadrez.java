package com.vinicius.xadrez;

import com.vinicius.Exceptions.XadrezException;
import com.vinicius.jogoTabuleiro.Peca;
import com.vinicius.jogoTabuleiro.Posicao;
import com.vinicius.jogoTabuleiro.Tabuleiro;
import com.vinicius.xadrez.pecas.*;

import java.security.InvalidParameterException;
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

    private PecaXadrez enPassant; // uma regra especial do xadrez que permite a um peão capturar um peão adversário que acabou de avançar duas casas a partir de sua posição inicial, pousando ao lado do peão que captura
    private PecaXadrez promocao; // quando o peao chega ao final do tabuleiro e ele pode virar uma outra peca (Torre, Rainha, Cavalo ou Bispo)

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

    public boolean getXequemate() {
        return xequemate;
    }

    public PecaXadrez getEnPassant() {
        return enPassant;
    }

    public PecaXadrez getPromocao() {
        return promocao;
    }

    // print tabuleiro
    public PecaXadrez[][] getPeca() {
        PecaXadrez[][] matriz = new PecaXadrez[tabuleiro.getLinhas()][tabuleiro.getColunas()];
        for (int i = 0; i < tabuleiro.getLinhas(); i++) {
            for (int j = 0; j < tabuleiro.getColunas(); j++) {
                matriz[i][j] = (PecaXadrez) tabuleiro.getPecas(i, j);
            }
        }
        return matriz;
    }

    public boolean[][] movimentosPossiveis(XadrezPosicao posicaoOrigem) {
        Posicao posicao = posicaoOrigem.paraPosicao();
        validaPosicaoDeOrigem(posicao);

        return tabuleiro.getPecas(posicao).movimentosPossiveis();
    }

    public PecaXadrez executadorDeMovimentos(XadrezPosicao posicaoOrigem, XadrezPosicao posicaoFinal) {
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

        PecaXadrez pecaMovimentada = (PecaXadrez) tabuleiro.getPecas(finall);

        // promocao
        promocao = null;
        if (pecaMovimentada instanceof Peao) {
            if (pecaMovimentada.getCores() == Cores.BRANCO && finall.getLinha() == 0 || pecaMovimentada.getCores() == Cores.PRETO && finall.getLinha() == 7) {
                promocao = (PecaXadrez) tabuleiro.getPecas(finall);
                promocao = alteraPecaPromovida("Q");
            }
        }

        check = (testeCheck(oponente(playerAtual))) ? true : false;

        if (testeXequeMate(oponente(playerAtual))) {
            xequemate = true;
        } else {
            proximoTurno();
        }
        // movimento En Passant
        if (pecaMovimentada instanceof Peao
                && (finall.getLinha() == origem.getLinha() - 2 || finall.getLinha() == origem.getLinha() + 2)) {
            enPassant = pecaMovimentada;
        } else {
            enPassant = null;
        }

        return (PecaXadrez) pecaCapturada;
    }

    public PecaXadrez alteraPecaPromovida(String tipoPeca) {
        if (promocao == null) {
            throw new IllegalArgumentException("Nao ha peça para ser modificada");
        }

        // veririca se a letra esta dentro dos parametros  (se é bispo, cavalo, torre ou rainha)
        if (!tipoPeca.equals("B") && !tipoPeca.equals("C") &&  !tipoPeca.equals("T") && !tipoPeca.equals("Q")) {
            throw new InvalidParameterException("Tipo invalido, escolha entre: bispo, cavalo, torre ou rainha");
        }

        Posicao p = promocao.getXadrezPosicao().paraPosicao();
        Peca peca = tabuleiro.removePeca(p);
        pecaNoTabuleiro.remove(peca);

        PecaXadrez pecaNova = pecaNova(tipoPeca,promocao.getCores());
        tabuleiro.lugarPeca(pecaNova, p);
        pecaNoTabuleiro.add(pecaNova);

        return pecaNova;
    }

    private PecaXadrez pecaNova(String tipoPeca, Cores cores) {
        if (tipoPeca.equals("B")) return new Bispo(tabuleiro, cores);
        if (tipoPeca.equals("C")) return new Cavalo(tabuleiro, cores);
        if (tipoPeca.equals("T")) return new Torre(tabuleiro, cores);
        return new Rainha(tabuleiro, cores);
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
            throw new XadrezException("A peca escolhida nao é sua!");
        }
    }

    private void validaPosicaoFinal(Posicao origem, Posicao finall) {
        if (!tabuleiro.getPecas(origem).movimentosPossiveis(finall)) {
            throw new XadrezException("A peça escolhida nao pode se mover para a posicao de destino");
        }
    }

    private Peca realizaMovimento(Posicao origem, Posicao finall) {
        PecaXadrez p = (PecaXadrez) tabuleiro.removePeca(origem);
        p.incrementarMovimento();
        Peca pecaCapturada = tabuleiro.removePeca(finall);

        tabuleiro.lugarPeca(p, finall);

        if (pecaCapturada != null) {
            pecaNoTabuleiro.remove(pecaCapturada);
            pecasCapturadas.add(pecaCapturada);
        }

        // Roque pequeno
        if (p instanceof Rei && finall.getColuna() == origem.getColuna() + 2) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() + 3);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() + 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(origemTorre);
            tabuleiro.lugarPeca(torre, destinoTorre);
            torre.incrementarMovimento();
        }

        // Roque grande
        if (p instanceof Rei && finall.getColuna() == origem.getColuna() - 2) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() - 4);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() - 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(origemTorre);
            tabuleiro.lugarPeca(torre, destinoTorre);
            torre.incrementarMovimento();
        }

        // En Passant
        if (p instanceof Peao) {
            if (origem.getColuna() != finall.getColuna() && pecaCapturada == null) {
                Posicao posicaoPeao;
                if (p.getCores() == Cores.BRANCO) {
                    posicaoPeao = new Posicao(finall.getLinha() + 1, finall.getColuna());
                } else {
                    posicaoPeao = new Posicao(finall.getLinha() - 1, finall.getColuna());
                }

                pecaCapturada = tabuleiro.removePeca(posicaoPeao);
                pecasCapturadas.add(pecaCapturada);
                pecaNoTabuleiro.remove(pecaCapturada);
            }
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
            pecaNoTabuleiro.add(pecaCapturada);
        }

        if (p instanceof Rei && finall.getColuna() == origem.getColuna() + 2) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() + 3);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() + 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(destinoTorre);
            tabuleiro.lugarPeca(torre, origemTorre);
            torre.subtraiMovimento();
        }

        // Roque grande
        if (p instanceof Rei && finall.getColuna() == origem.getColuna() - 2) {
            Posicao origemTorre = new Posicao(origem.getLinha(), origem.getColuna() - 4);
            Posicao destinoTorre = new Posicao(origem.getLinha(), origem.getColuna() - 1);
            PecaXadrez torre = (PecaXadrez) tabuleiro.removePeca(destinoTorre);
            tabuleiro.lugarPeca(torre, origemTorre);
            torre.subtraiMovimento();
        }


        // En Passant
        if (p instanceof Peao) {
            if (origem.getColuna() != finall.getColuna() && pecaCapturada == enPassant) {
                PecaXadrez peao =  (PecaXadrez) tabuleiro.removePeca(finall);
                Posicao posicaoPeao;
                if (p.getCores() == Cores.BRANCO) {
                    posicaoPeao = new Posicao(3, finall.getColuna());
                } else {
                    posicaoPeao = new Posicao(4 , finall.getColuna());
                }
                tabuleiro.lugarPeca(peao, posicaoPeao);

                pecaCapturada = tabuleiro.removePeca(posicaoPeao);
                pecasCapturadas.add(pecaCapturada);
                pecaNoTabuleiro.remove(pecaCapturada);
            }
        }

    }

    private void proximoTurno() {
        turno++;
        playerAtual = (playerAtual == Cores.BRANCO) ? Cores.PRETO : Cores.BRANCO; // ternario pra alterar a cor ao passar os turnos
        // é simples mas funciona e é facil de implementar e alterar
    }

    private Cores oponente(Cores c) {
        return (c == Cores.BRANCO) ? Cores.PRETO : Cores.BRANCO;
    }

    private PecaXadrez rei(Cores c) {
        List<Peca> list = pecaNoTabuleiro.stream().filter(x -> ((PecaXadrez) x).getCores() == c).toList();
        for (Peca p : list) {
            if (p instanceof Rei) {
                return (PecaXadrez) p;
            }
        }
        throw new IllegalStateException("Nao tem" + c + " rei no tabuleiro");
    }

    private boolean testeCheck(Cores c) {
        Posicao posicaoRei = rei(c).getXadrezPosicao().paraPosicao();
        List<Peca> pecasOponentes = pecaNoTabuleiro.stream().filter(x -> ((PecaXadrez) x).getCores() == c).toList();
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

        List<Peca> lista = pecaNoTabuleiro.stream().filter(x -> ((PecaXadrez) x).getCores() == oponente(c)).toList();
        for (Peca p : lista) {
            boolean[][] mat = p.movimentosPossiveis();
            for (int i = 0; i < tabuleiro.getLinhas(); i++) {
                for (int j = 0; j < tabuleiro.getColunas(); j++) {
                    if (mat[i][j] == true) {
                        Posicao origem = ((PecaXadrez) p).getXadrezPosicao().paraPosicao();
                        Posicao destino = new Posicao(i, j);
                        Peca pecaCapturada = realizaMovimento(origem, destino);
                        boolean testecheck = testeCheck(c);
                        desfazerMovimento(origem, destino, pecaCapturada);
                        if (!testecheck) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;


    }

    private void conversorDePosicao(char coluna, int linha, PecaXadrez peca) {
        tabuleiro.lugarPeca(peca, new XadrezPosicao(coluna, linha).paraPosicao());
        pecaNoTabuleiro.add(peca);
    }

    private void inicializaPecas() {
        // Pecas Brancas
        conversorDePosicao('a', 1, new Torre(tabuleiro, Cores.BRANCO));
        conversorDePosicao('b', 1, new Cavalo(tabuleiro, Cores.BRANCO));
        conversorDePosicao('c', 1, new Bispo(tabuleiro, Cores.BRANCO));
        conversorDePosicao('d', 1, new Rainha(tabuleiro, Cores.BRANCO));
        conversorDePosicao('e', 1, new Rei(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('f', 1, new Bispo(tabuleiro, Cores.BRANCO));
        conversorDePosicao('g', 1, new Cavalo(tabuleiro, Cores.BRANCO));
        conversorDePosicao('h', 1, new Torre(tabuleiro, Cores.BRANCO));
        // peao
        conversorDePosicao('a', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('b', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('c', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('d', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('e', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('f', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('g', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        conversorDePosicao('h', 2, new Peao(tabuleiro, Cores.BRANCO, this));
        // Pecas Pretas
        conversorDePosicao('a', 8, new Torre(tabuleiro, Cores.PRETO));
        conversorDePosicao('b', 8, new Cavalo(tabuleiro, Cores.PRETO));
        conversorDePosicao('c', 8, new Bispo(tabuleiro, Cores.PRETO));
        conversorDePosicao('d', 8, new Rainha(tabuleiro, Cores.PRETO));
        conversorDePosicao('e', 8, new Rei(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('f', 8, new Bispo(tabuleiro, Cores.PRETO));
        conversorDePosicao('g', 8, new Cavalo(tabuleiro, Cores.PRETO));
        conversorDePosicao('h', 8, new Torre(tabuleiro, Cores.PRETO));
        // peao
        conversorDePosicao('a', 7, new Peao(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('b', 7, new Peao(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('c', 7, new Peao(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('d', 7, new Peao(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('e', 7, new Peao(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('f', 7, new Peao(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('g', 7, new Peao(tabuleiro, Cores.PRETO, this));
        conversorDePosicao('h', 7, new Peao(tabuleiro, Cores.PRETO, this));
    }
}
