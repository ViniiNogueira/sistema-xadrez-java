# Jogo de Xadrez em Java

Um jogo de xadrez de CLI e com interface grafica em JavaFX. O projeto nasceu para praticar programação orientada a objetos em Java: o xadrez é um ótimo problema para isso, porque tem peças com comportamentos diferentes, regras cheias de exceções e um estado que precisa ser consultado o .

<!-- TODO: gravar um GIF curto de uma partida na GUI e salvar em docs/img/demonstracao.gif -->

[//]: # (![CLI]&#40;img_1.png&#41;)
![interfaceGrfica](docs/img/gui/interface-graficaa.png)
## O que o jogo faz

- Partida entre dois jogadores, alternando brancas e pretas, com contador de turnos.
- Ao selecionar uma peça, mostra as casas para onde ela pode ir.
- Detecta xeque e xeque-mate e anuncia o vencedor.
- Implementa roque (pequeno e grande), en passant e promoção de peão.
- Mostra as peças capturadas de cada cor.
- Duas interfaces sobre o mesmo motor: terminal e JavaFX.
- Na interface gráfica: animação das peças deslizando, tabuleiro que gira a cada troca de turno, pop-up de promoção e botão de reiniciar.

## Como executar

Requisitos: **JDK 21** e **Maven**.

### Terminal

Na raiz do projeto, compile e inicie o programa de console:

```bash
mvn compile
java -cp target/classes com.vinicius.application.Program
```

Informe a origem e o destino em notação de xadrez, como `e2` e depois `e4`.


### Interface gráfica (JavaFX)

```bash
mvn javafx:run
```

O `pom.xml` define `com.vinicius.gui.ChessApp` como classe principal do plugin do JavaFX. Se preferir rodar pela IDE, execute a classe `com.vinicius.gui.Launcher`, que existe só para contornar a limitação do JavaFX com classes que estendem `Application`.

## Tecnologias e conceitos usados

| Conceito | Onde aparece | Para que serve no projeto |
|---|---|---|
| Java 21 e Maven | `pom.xml`: `maven.compiler.source` e `target` iguais a 21 | Compilação e gerenciamento das dependências |
| JavaFX Controls 21.0.5 | `ChessApp.start` cria `new Scene(new GameScreen(), 1240, 760)` | Interface gráfica |
| Encapsulamento | `Tabuleiro`: `private Peca[][] pecas`, acessada por `getPecas` e `lugarPeca` | Proteger o estado do tabuleiro |
| Herança | `Cavalo extends PecaXadrez`, e `PecaXadrez` estende `Peca` | Reaproveitar o que é comum entre as peças |
| Abstração | `Peca`: `abstract boolean[][] movimentosPossiveis()` | Obrigar cada peça a definir seu próprio movimento |
| Polimorfismo | `PartidaXadrez.movimentosPossiveis`: `tabuleiro.getPecas(posicao).movimentosPossiveis()` | Tratar todas as peças da mesma forma |
| Sobrescrita | `Cavalo.movimentosPossiveis` com `@Override` | Cada peça concreta implementa o seu cálculo |
| Enum | `Cores`: `PRETO` e `BRANCO` | Representar a cor sem strings soltas |
| Lambdas e Streams | `UI.printaPecasCapturadas`: `filter(x -> x.getCores() == Cores.BRANCO)` | Separar as peças capturadas por cor |
| Coleções genéricas | `PartidaXadrez`: `List<Peca> pecaNoTabuleiro = new ArrayList<Peca>()` | Controlar as peças que estão em jogo |
| Matrizes | `Tabuleiro`: `new Peca[linhas][colunas]`; os movimentos usam `boolean[][]` | Representar o tabuleiro e as casas possíveis |
| Exceções próprias | `XadrezException` estende `TabuleiroException`, que estende `RuntimeException` | Sinalizar jogadas inválidas com mensagens claras |
| Animações do JavaFX | `MoveAnimator` usa `TranslateTransition`; `BoardFlipAnimator` usa `RotateTransition` | Deslize das peças e giro do tabuleiro |

### Os pilares da POO, na prática

**Encapsulamento.** O estado de `Tabuleiro`, `Posicao`, `PecaXadrez` e `PartidaXadrez` fica em campos privados. Quem precisa de uma informação a pede por meio de métodos, e nunca mexe na matriz diretamente. Isso mantém as regras em um lugar só.

**Herança.** O projeto tem duas camadas. O pacote `jogoTabuleiro` guarda o que existe em qualquer jogo de tabuleiro (`Peca`, `Posicao`, `Tabuleiro`). O pacote `xadrez` acrescenta o que é específico do xadrez: `PecaXadrez` traz a cor e o contador de movimentos, e cada peça concreta (`Peao`, `Cavalo`, `Bispo`, `Torre`, `Rainha`, `Rei`) herda esse comportamento comum.

**Abstração.** `Peca` representa a ideia de "uma peça" sem dizer como ela se move. Ela exige que quem herdar forneça o cálculo dos movimentos, e com isso o resto do código não precisa conhecer os detalhes de cada peça.

**Polimorfismo.** Quando `PartidaXadrez` chama `movimentosPossiveis()` em uma peça do tabuleiro, ela não sabe se é um bispo ou um cavalo. A chamada é a mesma, e o resultado depende da peça concreta. Foi isso que permitiu escrever a lógica da partida uma única vez.

## Template Method e suas subclasses

O Template Method é um padrão em que a classe base fixa o fluxo geral da operação e deixa para as subclasses implementarem apenas as etapas específicas de cada variação.

```java
// Peca (versão simplificada, só para ilustrar a ideia)
public abstract boolean[][] movimentosPossiveis();        // varia em cada peça

public boolean movimentosPossiveis(Posicao posicao) {     // igual para todas
    return movimentosPossiveis()[posicao.getLinha()][posicao.getColuna()];
}
```

- `Peca` declara o método abstrato `movimentosPossiveis()` e oferece a sobrecarga concreta `movimentosPossiveis(Posicao)`. A segunda usa a primeira para delimitar se a peça pode ir para uma posicao


- `PecaXadrez` não sobrescreve o cálculo. Ela reúne o que é comum a todas as peças de xadrez, como a cor, o contador de movimentos e `haPecaAdversariaAqui`.
- `Peao`, `Rei`, `Rainha`, `Torre`, `Bispo` e `Cavalo` implementam `movimentosPossiveis()` com as regras e especificidade de cada uma.


### Por que escolhi essa estrutura

Seria ruim ter que repetir o método toda vez nas peças e ainda ficar encaixando cada regra específica fora do lugar. Separar isso ajuda bastante porque a PartidaXadrez não precisa saber da lógica de movimento de cada peça — ela só coordena o jogo, enquanto cada peça cuida da própria regra.

## Como uma jogada é processada

Em linhas gerais, o caminho de uma jogada é este:

1. A interface (o terminal ou a `GameScreen`) pega a origem e o destino e chama `PartidaXadrez.executadorDeMovimentos`.
2. A partida move a peça no tabuleiro por meio de `realizaMovimento`, tratando capturas e os movimentos especiais (a torre no roque, o peão capturado no en passant).
3. Depois de mover, ela verifica se a jogada deixou o **próprio rei em xeque**. Se deixou, a jogada é rejeitada.
4. Ela registra se houve promoção ou uma oportunidade de en passant.
5. Ela consulta `testeCheck` e `testeXequeMate` para saber se o adversário está em xeque ou em xeque-mate.
6. Se a partida continua, o turno passa para o outro jogador.

## Estrutura do projeto

```
src/main/java/com/vinicius/
├── application/    terminal: Program e UI
├── Exceptions/     TabuleiroException e XadrezException
├── jogoTabuleiro/  camada genérica: Peca, Posicao, Tabuleiro
├── xadrez/         regras do xadrez: PartidaXadrez, PecaXadrez, Cores, XadrezPosicao
│   └── pecas/      Peao, Cavalo, Bispo, Torre, Rainha, Rei
└── gui/            interface JavaFX
```

### Terminal e exceções

| Classe | Responsabilidade e métodos principais |
|---|---|
| `Program` | Fluxo do terminal. O `main` lê origem e destino, chama `PartidaXadrez.executadorDeMovimentos` e pede a escolha da peça na promoção. |
| `UI` | Entrada e saída do console: `lePosicaoXadrez`, `printaPartida`, `printTabuleiro` (duas sobrecargas) e `clearScreen`. |
| `TabuleiroException` | Exceção base do tabuleiro; o construtor recebe a mensagem. |
| `XadrezException` | Exceção específica de xadrez; estende `TabuleiroException`. |

### Camada de tabuleiro (`jogoTabuleiro`)

| Classe | Responsabilidade e métodos principais |
|---|---|
| `Peca` | Abstração da peça: `movimentosPossiveis()` abstrato, `movimentosPossiveis(Posicao)` e `haMovimentosPossiveis`. |
| `Posicao` | Coordenadas internas (linha e coluna): `getLinha`, `getColuna`, setters e `setValores`. |
| `Tabuleiro` | Matriz de peças e suas operações: `getLinhas`, `getColunas`, `getPecas`, `lugarPeca`, `removePeca`, `posicaoexiste` e `AquiTemUmaPeca`. |

### Regras do xadrez (`xadrez` e `xadrez.pecas`)

| Classe | Responsabilidade e métodos principais |
|---|---|
| `Cores` | Enum com `PRETO` e `BRANCO`. |
| `XadrezPosicao` | Notação de xadrez (coluna e linha): `paraPosicao` e `dePosicao` convertem de e para `Posicao`. |
| `PecaXadrez` | Dados comuns das peças: `getCores`, `getContadorMovimentos`, `incrementarMovimento`, `subtraiMovimento`, `getXadrezPosicao` e `haPecaAdversariaAqui`. |
| `PartidaXadrez` | Estado e fluxo da partida: `getPlayerAtual`, `getTurno`, `getCheck`, `getXequemate`, `getPeca`, `getPromocao`, `getEnPassant`, `movimentosPossiveis`, `executadorDeMovimentos`, `alteraPecaPromovida`, `testeCheck` e `testeXequeMate`. |
| `Peao` | Avanço, captura diagonal e en passant em `movimentosPossiveis`. |
| `Cavalo` | Movimento em "L" em `movimentosPossiveis` e `podeMover`. |
| `Bispo` | Movimentos diagonais em `movimentosPossiveis`. |
| `Torre` | Movimentos em linha e coluna em `movimentosPossiveis`. |
| `Rainha` | Combinação de bispo e torre em `movimentosPossiveis`. |
| `Rei` | Casas adjacentes e roque em `movimentosPossiveis`; `podeMover` e `testeTorreRoque` verificam destinos e torre. |

### Interface gráfica (`gui`)

| Classe | Responsabilidade e métodos principais |
|---|---|
| `ChessApp` | Aplicação JavaFX: `start` cria a janela e `main` inicia a aplicação. |
| `Launcher` | Ponto de entrada para rodar pela IDE; o `main` delega a `ChessApp.main`. |
| `GameScreen` | Coordena a interface e as chamadas à partida: `handleSquareClick`, `executeMove`, `completeMove`, `finishMove` e `restart`. |
| `BoardView` | Desenha e atualiza o tabuleiro: `render`, `setFlipped`, `layoutChildren` e os métodos usados pelas animações. |
| `SquareView` | Desenha uma casa, com a peça, a seleção e o destino possível: `setPiece`, `setSelected` e `setMoveTarget`. |
| `SidePanel` | Painel lateral com turno, jogador, capturas e reinício: `update`, `setOnRestart` e `resetRestartConfirmation`. |
| `PieceImages` | Resolve a imagem de cada peça, pela peça ou por cor e código: `image`. |
| `MoveAnimator` | Anima o deslize das peças: `play` e `stop`. |
| `BoardFlipAnimator` | Anima o giro do tabuleiro: `play` e `stop`. |
| `PromotionPopup` | Pop-up de escolha da peça na promoção: `show` e `dismiss`. |

## Como o tabuleiro é construído

`PartidaXadrez` cria `new Tabuleiro(8, 8)`, e o `Tabuleiro` guarda as peças em uma matriz `matriz[linhas][colunas]`. Os índices vão de **0 a 7**, e isso tem uma consequência que confunde no começo: a matriz começa em cima, e não embaixo.

```
        a        b        c        d        e        f        g        h
 8   [0][0]   [0][1]   [0][2]   [0][3]   [0][4]   [0][5]   [0][6]   [0][7]
 7   [1][0]   [1][1]   [1][2]   [1][3]   [1][4]   [1][5]   [1][6]   [1][7]
 6   [2][0]   [2][1]   [2][2]   [2][3]   [2][4]   [2][5]   [2][6]   [2][7]
 5   [3][0]   [3][1]   [3][2]   [3][3]   [3][4]   [3][5]   [3][6]   [3][7]
 4   [4][0]   [4][1]   [4][2]   [4][3]   [4][4]   [4][5]   [4][6]   [4][7]
 3   [5][0]   [5][1]   [5][2]   [5][3]   [5][4]   [5][5]   [5][6]   [5][7]
 2   [6][0]   [6][1]   [6][2]   [6][3]   [6][4]   [6][5]   [6][6]   [6][7]
 1   [7][0]   [7][1]   [7][2]   [7][3]   [7][4]   [7][5]   [7][6]   [7][7]
```

Ou seja, `matriz[0][0]` é a casa **a8** (e não a1), `matriz[0][7]` é h8, `matriz[7][0]` é a1 e `matriz[7][7]` é h1.

Quem faz a ponte entre a notação que o jogador digita e a matriz é a classe `XadrezPosicao`:

- `paraPosicao()` usa `linha = 8 - número da fileira` e `coluna = letra da coluna - 'a'`. Por exemplo, `e4` vira linha 4 e coluna 4.
- `dePosicao()` faz o caminho inverso: a coluna vira letra com `'a' + coluna`, e a linha vira `8 - linha`.

Assim, o resto do código trabalha só com `Posicao` (linha e coluna), e a notação de xadrez fica restrita à entrada e à saída.

## Como cada peça se move

Cada peça calcula uma matriz `boolean[][]` em que `true` marca as casas para onde ela pode ir. A interface gráfica usa essa mesma matriz para destacar as casas possíveis.

- **Peão :** avança uma casa se ela estiver vazia e, na primeira jogada (contador de movimentos igual a zero), pode avançar duas, desde que o caminho esteja livre. Captura apenas na diagonal, e só se houver uma peça adversária ali. É a única peça cujo sentido depende da cor. A matriz dele também inclui o en passant.
- **Cavalo :** testa os oito deslocamentos em "L" e é a única peça que pula as outras. `podeMover` impede o destino ocupado por uma peça da mesma cor.
- **Bispo :** percorre as quatro diagonais. Ao encontrar uma peça, para: se for adversária, marca a casa como captura, e se for da mesma cor, não marca.
- **Torre :** funciona como o bispo, mas percorre linhas e colunas.
- **Rainha :** soma os movimentos do bispo e da torre, com as mesmas regras de parada.
- **Rei :** marca as oito casas adjacentes permitidas e, quando as condições são atendidas, acrescenta os destinos do roque.

### Movimentos na prática

<!-- TODO: um print de cada peça selecionada, com as casas possíveis destacadas, salvos em docs/img/ -->

| Peão | Cavalo | Bispo |
|---|---|---|
| ![Movimentos do peão](docs/img/gui/Movimentos-do-peao.png) | ![mov-cavalo](docs/img/gui/mov-cavalo.png) | ![Movimentos do bispo](docs/img/gui/mov-bispo.png) |

| Torre | Rainha | Rei |
|---|---|---|
| ![Movimentos da torre](docs/img/gui/mov-torre.png) | ![Movimentos da rainha](docs/img/gui/mov-rainha.png) | ![Movimentos do rei](docs/img/gui/mov-rei.png) |

## Jogadas especiais

### Roque

**A regra:** o rei anda duas casas em direção a uma torre, e a torre passa para a casa ao lado dele, do outro lado. O roque **pequeno** usa a torre do lado do rei, e o **grande** usa a torre do lado da dama.

**No código:** `Rei.movimentosPossiveis()` só acrescenta os destinos do roque se o rei e a torre ainda não se moveram, se o rei não está em xeque e se as casas entre os dois estão vazias (`testeTorreRoque` confere a torre). Na hora de executar, `PartidaXadrez.realizaMovimento()` localiza a torre três colunas à direita no roque pequeno, ou quatro à esquerda no grande, e a coloca ao lado do rei. Na interface gráfica, `MoveAnimator` anima o rei e a torre juntos.

<!-- TODO: prints do antes e depois de cada roque, salvos em docs/img/ -->

| Roque pequeno | Roque grande |
|---|---|
| ![Roque pequeno](docs/img//gui/roque-pequeno-antes.png) ![Roque pequeno](docs/img//gui/roque-pequeno-depois.png) | ![Roque grande](docs/img/gui/roque-grande-antes.png) ![Roque grande](docs/img/gui/roque-grande-depois.png)|

### En passant

**A regra:** logo depois que um peão adversário avança duas casas e para ao lado do seu peão, você pode capturá-lo como se ele tivesse avançado apenas uma casa. O peão capturado sai da casa onde está, e o seu termina na diagonal, atrás dele. A oportunidade vale só para a jogada imediatamente seguinte.

**No código:** `PartidaXadrez.executadorDeMovimentos()` guarda em `enPassant` o peão que acabou de avançar duas casas. `Peao.movimentosPossiveis()` consulta essa referência e marca a diagonal vazia como destino. Na execução, `realizaMovimento()` remove o peão adjacente e o adiciona às peças capturadas.

<!-- TODO: prints do antes e depois do en passant, salvos em docs/img/ -->

![Exemplo de en passant](docs/img/gui/enPassant.png)

### Promoção

**A regra:** quando um peão chega à última fileira do adversário, ele é obrigatoriamente trocado por uma dama, uma torre, um bispo ou um cavalo, à escolha do jogador.

**No código:** quando o peão branco chega à linha 0 ou o preto à linha 7, `executadorDeMovimentos()` marca a promoção e chama `alteraPecaPromovida("Q")`, criando por padrão uma rainha. Depois disso, quem decide é a interface: o `Program` pergunta no terminal, e a `GameScreen` mostra o `PromotionPopup`, que oferece as quatro peças. A escolha volta para a partida por `alteraPecaPromovida()`.

<!-- TODO: print do pop-up de promoção, salvo em docs/img/ -->

![Pop-up de promoção](docs/img/gui/promocao.png)

## Interface gráfica (JavaFX)

A interface é só uma camada sobre a partida: a `GameScreen` converte cliques em chamadas a `PartidaXadrez` e redesenha o tabuleiro com o que a partida responde. Nenhuma regra de xadrez vive na interface.

- **Seleção e movimento:** ao clicar numa peça da vez, a tela consulta `PartidaXadrez.movimentosPossiveis()` e realça as casas de destino. Clicar em uma delas executa a jogada.
- **Animação das peças:** `MoveAnimator` faz a peça deslizar da origem até o destino, e o tabuleiro só é atualizado quando o deslize termina. Os cliques ficam bloqueados enquanto isso, para evitar jogadas duplas.
- **Giro do tabuleiro:** a cada troca de turno, `BoardFlipAnimator` gira o tabuleiro para o lado do jogador da vez, mantendo imagens e coordenadas de pé durante o movimento. `BoardView` redesenha as casas na nova orientação.
- **Painel lateral:** `SidePanel` mostra o turno, o jogador atual e as peças capturadas, separadas por cor.
- **Xeque e xeque-mate:** a `GameScreen` avisa o xeque e, no xeque-mate, mostra o vencedor com a opção de começar uma nova partida.
- **Promoção:** o `PromotionPopup` aparece sobre o tabuleiro, na mesma janela, com as quatro opções.
- **Reiniciar:** o botão lateral pede confirmação (o texto muda para "Confirmar?" por três segundos), e a tela de fim de jogo tem o seu próprio botão.

![xeque](docs/img/gui/xeque.png)

![xeque-mate](docs/img/gui/xeque-mate.png)

## Créditos

- **O que eu acrescentei:** a interface gráfica em JavaFX ligada à partida existente, com seleção por clique, painel lateral, animações, pop-up de promoção e tela de xeque-mate.
- **Peças:** conjunto **rhosgfx**, de **[RhosGFX](https://rhosgfx.itch.io/)**, licença **[CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/)**, obtido do repositório do [Lichess (lila)](https://github.com/lichess-org/lila), na pasta `public/piece/`. Os arquivos de licença estão em `src/main/resources/pecas/`.
---
