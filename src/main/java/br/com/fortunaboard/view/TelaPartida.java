package br.com.fortunaboard.view;

import br.com.fortunaboard.controller.ControladorPartida;
import br.com.fortunaboard.model.*;
import br.com.fortunaboard.model.enums.EstadoPartida;
import br.com.fortunaboard.strategy.ResultadoAcaoCasa;
import br.com.fortunaboard.model.enums.TipoCasa;
import java.math.BigDecimal;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class TelaPartida extends JFrame {

    private final Partida partida;
    private final Tabuleiro tabuleiro;
    private final ControladorPartida controlador;
    private final TabuleiroPanel tabuleiroPanel;

    private BigDecimal saldoAntesDaJogada = BigDecimal.ZERO;

    private final JTextArea areaInformacoes = new JTextArea();
    private final JLabel labelTurno = new JLabel("", SwingConstants.CENTER);
    private final JLabel labelDados =
            new JLabel("🎲 Dados: aguardando lançamento", SwingConstants.CENTER);

    private final JButton botaoLancar = new JButton("Lançar dados");
    private final JButton botaoFinalizar = new JButton("Finalizar turno");
    private final JButton botaoResolver = new JButton("Tentar pagar dívidas");

    private boolean movimentacaoRealizada;
    private ResultadoMovimentacao ultimaMovimentacao;

    public TelaPartida(
            Partida partida,
            ControladorPartida controlador,
            Tabuleiro tabuleiro
    ) {
        this.partida = partida;
        this.controlador = controlador;
        this.tabuleiroPanel = new TabuleiroPanel(tabuleiro, partida.getJogadores());
        this.tabuleiro = tabuleiro;

        setTitle("FortunaBoard - Partida");
        setSize(650, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        areaInformacoes.setEditable(false);
        areaInformacoes.setFont(new Font("Monospaced", Font.PLAIN, 14));

        botaoLancar.addActionListener(e -> lancarDados());
        botaoFinalizar.addActionListener(e -> finalizarTurno());
        botaoResolver.addActionListener(e -> resolverDividas());

        JPanel painelBotoes = new JPanel();
        painelBotoes.add(botaoLancar);
        painelBotoes.add(botaoResolver);
        painelBotoes.add(botaoFinalizar);

        JScrollPane painelInformacoes =
                new JScrollPane(areaInformacoes);

        painelInformacoes.setPreferredSize(new Dimension(250, 500));

        JSplitPane divisao = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                tabuleiroPanel,
                painelInformacoes
        );

        divisao.setResizeWeight(0.75);
        divisao.setDividerLocation(680);

        setLayout(new BorderLayout(10, 10));

        JPanel painelSuperior = new JPanel(new GridLayout(2, 1));

        labelTurno.setFont(new Font("Arial", Font.BOLD, 17));

        labelDados.setFont(new Font("Arial", Font.BOLD, 16));
        labelDados.setForeground(new Color(35, 115, 180));

        painelSuperior.add(labelTurno);
        painelSuperior.add(labelDados);

        add(painelSuperior, BorderLayout.NORTH);
        add(divisao, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        atualizarTela();
    }

    private void lancarDados() {
        if (movimentacaoRealizada) {
            return;
        }

        try {
            Jogador jogador = partida.getJogadorAtual();
            saldoAntesDaJogada = jogador.getSaldo();

            ultimaMovimentacao =
                    controlador.executarMovimentacao(partida);

            movimentacaoRealizada = true;

            ResultadoLancamento dados =
                    ultimaMovimentacao.lancamento();

            labelDados.setText(
                    "🎲 " + dados.primeiroDado()
                            + "  +  🎲 " + dados.segundoDado()
                            + "  =  " + dados.getTotal()
            );

            areaInformacoes.append(
                    "\n" + jogador.getNome()
                            + " lançou: " + dados.primeiroDado()
                            + " e " + dados.segundoDado()
                            + " (total: " + dados.getTotal() + ")\n"
            );

            areaInformacoes.append(
                    "Destino: "
                            + ultimaMovimentacao.casaDestino().getNome()
                            + "\n"
            );

            botaoLancar.setEnabled(false);
            botaoFinalizar.setEnabled(false);

            tabuleiroPanel.animarMovimento(
                    jogador,
                    ultimaMovimentacao.getCasasPercorridas(),
                    () -> {
                        tratarResultadoDaCasa();
                        tabuleiroPanel.atualizarPosicoes();
                        atualizarTela();

                        botaoLancar.setEnabled(false);
                        botaoFinalizar.setEnabled(true);
                    }
            );

        } catch (RuntimeException ex) {
            movimentacaoRealizada = false;

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao movimentar jogador:\n" + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tratarResultadoDaCasa() {
        ResultadoAcaoCasa resultado =
                ultimaMovimentacao.resultadoAcaoDestino();

        TipoCasa tipo =
                ultimaMovimentacao.casaDestino().getTipo();

        if (tipo == TipoCasa.SORTE_OU_REVES) {
            Jogador jogador = partida.getJogadorAtual();

            BigDecimal diferenca = jogador.getSaldo()
                    .subtract(saldoAntesDaJogada);

            areaInformacoes.append("\n🎴 CARTA DE SORTE OU REVÉS\n");

            if (diferenca.signum() > 0) {
                areaInformacoes.append(
                        "Você recebeu R$ " + diferenca + "!\n"
                );
            } else if (diferenca.signum() < 0) {
                areaInformacoes.append(
                        "Você pagou R$ "
                                + diferenca.abs() + "!\n"
                );
            } else {
                boolean possuiDivida =
                        controlador.consultarDividasPendentes()
                                .stream()
                                .anyMatch(d -> d.getDevedor() == jogador);

                areaInformacoes.append(
                        possuiDivida
                                ? "A carta gerou uma dívida pendente.\n"
                                : "Carta aplicada sem alteração no saldo.\n"
                );
            }

        } else if (resultado == ResultadoAcaoCasa.COMPRA_DISPONIVEL) {
            int opcao = JOptionPane.showConfirmDialog(
                    this,
                    "Deseja comprar "
                            + ultimaMovimentacao.casaDestino().getNome()
                            + "?",
                    "Compra de propriedade",
                    JOptionPane.YES_NO_OPTION
            );

            if (opcao == JOptionPane.YES_OPTION) {
                boolean comprou = controlador.comprarPropriedade(
                        partida, ultimaMovimentacao
                );

                areaInformacoes.append(
                        comprou
                                ? "Propriedade comprada!\n"
                                : "Não foi possível realizar a compra.\n"
                );
            }

        } else if (resultado == ResultadoAcaoCasa.PAGAMENTO_PENDENTE) {
            areaInformacoes.append(
                    "Existe um pagamento pendente.\n"
            );
            exibirDividasPendentes();

        } else {
            areaInformacoes.append("Ação da casa executada.\n");
        }
    }

    private void resolverDividas() {
        try {
            controlador.tentarResolverDividasPendentes();
            exibirDividasPendentes();
            atualizarTela();

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível tentar quitar as dívidas:\n"
                            + ex.getMessage(),
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void exibirDividasPendentes() {
        List<Divida> dividas = controlador.consultarDividasPendentes();

        if (dividas.isEmpty()) {
            areaInformacoes.append("Não existem dívidas pendentes.\n");
            return;
        }

        areaInformacoes.append("\nDÍVIDAS PENDENTES:\n");

        for (Divida divida : dividas) {
            areaInformacoes.append(
                    divida.getDevedor().getNome()
                            + " deve R$ " + divida.getValor()
                            + "\n"
            );
        }
    }

    private void finalizarTurno() {
        if (!movimentacaoRealizada) {
            return;
        }

        try {
            controlador.finalizarTurno(partida);

            for (Jogador jogador : partida.getUltimosTurnosPulados()) {
                areaInformacoes.append(
                        "\n" + jogador.getNome()
                                + " perdeu este turno por estar preso."
                                + " Agora está liberado e poderá jogar na próxima vez.\n"
                );
            }

            movimentacaoRealizada = false;
            ultimaMovimentacao = null;

            if (partida.getEstado() == EstadoPartida.ENCERRADA) {
                exibirResumoFinal();
                return;
            }

            atualizarTela();

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível finalizar o turno:\n"
                            + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void atualizarTela() {
        Jogador atual = partida.getJogadorAtual();

        labelTurno.setText(
                "Vez de: " + atual.getNome()
        );

        StringBuilder texto = new StringBuilder();

        texto.append("SITUAÇÃO DOS JOGADORES\n");
        texto.append("========================\n\n");

        for (Jogador jogador : partida.getJogadores()) {
            texto.append("Nome: ")
                    .append(jogador.getNome())
                    .append("\nPersonagem: ")
                    .append(jogador.getPersonagem())
                    .append("\nSaldo: R$ ")
                    .append(jogador.getSaldo())
                    .append("\nPosição: ")
                    .append(jogador.getPosicao())
                    .append("\nPropriedades:\n");

            List<String> propriedadesJogador =
                    tabuleiro.getCasas().stream()
                            .filter(casa -> casa.getPropriedade() != null)
                            .filter(casa ->
                                    casa.getPropriedade().getProprietario() == jogador
                            )
                            .map(casa -> casa.getPropriedade().getNome())
                            .toList();

            if (propriedadesJogador.isEmpty()) {
                texto.append("Nenhuma\n");
            } else {
                propriedadesJogador.forEach(nome ->
                        texto.append("- ").append(nome).append("\n")
                );
            }

            texto.append("\nFalido: ")
                    .append(jogador.isFalido() ? "Sim" : "Não")
                    .append("\n\n");
        }

        texto.append("DÍVIDAS PENDENTES\n");
        texto.append("========================\n");

        List<Divida> dividas =
                controlador.consultarDividasPendentes();

        if (dividas.isEmpty()) {
            texto.append("Nenhuma dívida pendente.\n");
        } else {
            for (Divida divida : dividas) {
                texto.append(divida.getDevedor().getNome())
                        .append(" - R$ ")
                        .append(divida.getValor())
                        .append("\n");
            }
        }

        areaInformacoes.setText(texto.toString());

        botaoLancar.setEnabled(!movimentacaoRealizada);
        botaoFinalizar.setEnabled(movimentacaoRealizada);
    }

    private void exibirResumoFinal() {
        ResumoPartida resumo = controlador.gerarResumoFinal(partida);

        StringBuilder mensagem = new StringBuilder();

        mensagem.append("PARTIDA ENCERRADA!\n\n");
        mensagem.append("Vencedor: ")
                .append(resumo.nomeVencedor() == null
                        ? "Não definido"
                        : resumo.nomeVencedor())
                .append("\n\n");

        mensagem.append("RESULTADO FINAL:\n");

        resumo.jogadores().forEach(jogador ->
                mensagem.append(jogador.nome())
                        .append(" - Saldo: R$ ")
                        .append(jogador.saldoFinal())
                        .append(jogador.falido() ? " (Falido)" : "")
                        .append("\n")
        );

        JOptionPane.showMessageDialog(
                this,
                mensagem.toString(),
                "Resumo da partida",
                JOptionPane.INFORMATION_MESSAGE
        );

        botaoLancar.setEnabled(false);
        botaoFinalizar.setEnabled(false);
        botaoResolver.setEnabled(false);
    }
}