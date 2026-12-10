package br.com.fortunaboard.view;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Tabuleiro;
import br.com.fortunaboard.model.enums.TipoCasa;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class TabuleiroPanel extends JPanel {

    private final Tabuleiro tabuleiro;
    private final List<Jogador> jogadores;

    private final Map<Jogador, Integer> posicoesVisuais =
            new IdentityHashMap<>();

    private final Color[] coresJogadores = {
            new Color(35, 115, 220),
            new Color(220, 65, 65),
            new Color(40, 160, 100),
            new Color(145, 80, 190)
    };

    private boolean animando;

    public TabuleiroPanel(Tabuleiro tabuleiro, List<Jogador> jogadores) {
        this.tabuleiro = tabuleiro;
        this.jogadores = List.copyOf(jogadores);

        for (Jogador jogador : jogadores) {
            posicoesVisuais.put(jogador, jogador.getPosicao());
        }

        setBackground(new Color(226, 239, 231));
        setPreferredSize(new Dimension(680, 620));
        setMinimumSize(new Dimension(450, 450));
    }

    public void animarMovimento(
            Jogador jogador,
            int casasPercorridas,
            Runnable aoConcluir
    ) {
        if (animando || casasPercorridas < 0) {
            return;
        }

        if (casasPercorridas == 0) {
            atualizarPosicoes();
            aoConcluir.run();
            return;
        }

        animando = true;

        int[] restantes = {casasPercorridas};

        Timer timer = new Timer(180, null);

        timer.addActionListener(evento -> {
            int posicaoAtual = posicoesVisuais.get(jogador);

            int novaPosicao =
                    (posicaoAtual + 1) % tabuleiro.getTamanho();

            posicoesVisuais.put(jogador, novaPosicao);

            restantes[0]--;

            repaint();

            if (restantes[0] <= 0) {
                timer.stop();

                posicoesVisuais.put(jogador, jogador.getPosicao());

                animando = false;
                repaint();

                aoConcluir.run();
            }
        });

        timer.start();
    }

    public void atualizarPosicoes() {
        for (Jogador jogador : jogadores) {
            posicoesVisuais.put(jogador, jogador.getPosicao());
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int largura = getWidth();
        int altura = getHeight();

        int margem = 65;
        int lado = Math.min(largura, altura) - margem * 2;

        int inicioX = (largura - lado) / 2;
        int inicioY = (altura - lado) / 2;

        // Área externa do tabuleiro.
        g.setColor(new Color(35, 91, 77));
        g.fillRoundRect(
                inicioX - 8,
                inicioY - 8,
                lado + 16,
                lado + 16,
                20,
                20
        );

        // Área central.
        g.setColor(new Color(211, 239, 225));
        g.fillRoundRect(
                inicioX + 5,
                inicioY + 5,
                lado - 10,
                lado - 10,
                15,
                15
        );

        desenharCentro(g, inicioX, inicioY, lado);
        desenharCasas(g, inicioX, inicioY, lado);
        desenharJogadores(g, inicioX, inicioY, lado);

        g.dispose();
    }

    private void desenharCentro(
            Graphics2D g,
            int x,
            int y,
            int lado
    ) {
        String titulo = "FORTUNABOARD";

        g.setColor(new Color(30, 90, 72));
        g.setFont(new Font("Arial", Font.BOLD, 30));

        FontMetrics metricas = g.getFontMetrics();

        int textoX = x + (lado - metricas.stringWidth(titulo)) / 2;
        int textoY = y + lado / 2;

        g.drawString(titulo, textoX, textoY);

        g.setFont(new Font("Arial", Font.PLAIN, 15));
        g.drawString(
                "Compre, negocie e conquiste propriedades!",
                x + lado / 2 - 145,
                textoY + 30
        );

        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.drawString(
                "TABULEIRO DE NEGÓCIOS",
                x + lado / 2 - 95,
                textoY + 65
        );
    }

    private void desenharCasas(
            Graphics2D g,
            int x,
            int y,
            int lado
    ) {
        int quantidade = tabuleiro.getTamanho();

        int casasPorLado = (int) Math.ceil(
                tabuleiro.getTamanho() / 4.0
        );

        int tamanhoCasa = Math.max(
                24,
                Math.min(64, (lado - 70) / (casasPorLado + 1))
        );

        for (int i = 0; i < quantidade; i++) {
            Casa casa = tabuleiro.getCasa(i);

            Point ponto = calcularPonto(
                    i, quantidade, x, y, lado
            );

            int casaX = ponto.x - tamanhoCasa / 2;
            int casaY = ponto.y - tamanhoCasa / 2;

            g.setColor(Color.WHITE);
            g.fillRoundRect(
                    casaX,
                    casaY,
                    tamanhoCasa,
                    tamanhoCasa,
                    9,
                    9
            );

            g.setColor(corDaCasa(casa.getTipo()));
            g.fillRoundRect(
                    casaX + 3,
                    casaY + 3,
                    tamanhoCasa - 6,
                    13,
                    5,
                    5
            );

            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("Arial", Font.BOLD, 11));

            String nome = casa.getNome();

            if (nome.length() > 12) {
                nome = nome.substring(0, 11) + "...";
            }

            FontMetrics fm = g.getFontMetrics();

            int textoX = ponto.x - fm.stringWidth(nome) / 2;

            g.drawString(nome, textoX, ponto.y + 7);

            g.setFont(new Font("Arial", Font.PLAIN, 10));
            g.drawString(
                    String.valueOf(i),
                    ponto.x - 3,
                    ponto.y + tamanhoCasa / 2 - 5
            );
        }
    }

    private void desenharJogadores(
            Graphics2D g,
            int x,
            int y,
            int lado
    ) {
        int quantidade = tabuleiro.getTamanho();

        for (int i = 0; i < jogadores.size(); i++) {
            Jogador jogador = jogadores.get(i);

            int posicao = posicoesVisuais.getOrDefault(
                    jogador, jogador.getPosicao()
            );

            Point ponto = calcularPonto(
                    posicao, quantidade, x, y, lado
            );

            int deslocamento = (i - (jogadores.size() - 1) / 2) * 13;

            int tokenX = ponto.x + deslocamento - 10;
            int tokenY = ponto.y - 27;

            g.setColor(new Color(0, 0, 0, 70));
            g.fillOval(tokenX + 2, tokenY + 3, 21, 21);

            g.setColor(coresJogadores[i % coresJogadores.length]);
            g.fillOval(tokenX, tokenY, 21, 21);

            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2));
            g.drawOval(tokenX, tokenY, 21, 21);
        }
    }

    private Point calcularPonto(
            int indice,
            int quantidade,
            int x,
            int y,
            int lado
    ) {
        double progresso = (double) indice / quantidade;
        double percurso = progresso * 4;

        double fracao = percurso - Math.floor(percurso);

        int margem = 35;
        int inicio = x + margem;
        int fim = x + lado - margem;

        int topo = y + margem;
        int base = y + lado - margem;

        if (percurso < 1) {
            return new Point(
                    inicio,
                    (int) (base - fracao * (base - topo))
            );
        }

        if (percurso < 2) {
            return new Point(
                    (int) (inicio + fracao * (fim - inicio)),
                    topo
            );
        }

        if (percurso < 3) {
            return new Point(
                    fim,
                    (int) (topo + fracao * (base - topo))
            );
        }

        return new Point(
                (int) (fim - fracao * (fim - inicio)),
                base
        );
    }

    private Color corDaCasa(TipoCasa tipo) {
        return switch (tipo) {
            case INICIO -> new Color(50, 170, 105);
            case PROPRIEDADE -> new Color(80, 150, 220);
            case SORTE_OU_REVES -> new Color(240, 180, 65);
            case IMPOSTO -> new Color(220, 90, 90);
            case PRISAO -> new Color(100, 100, 110);
            case DESCANSO -> new Color(130, 190, 160);
        };
    }
}