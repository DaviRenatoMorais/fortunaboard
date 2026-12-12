package br.com.fortunaboard.view;

import br.com.fortunaboard.controller.ControladorPartida;
import br.com.fortunaboard.factory.FabricaCartaPenalidade;
import br.com.fortunaboard.factory.FabricaCartaPremio;
import br.com.fortunaboard.model.*;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.service.*;
import br.com.fortunaboard.strategy.*;
import br.com.fortunaboard.strategy.AcaoPrisao;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class TelaInicial extends JFrame {

    private final JTextField campoJogador1 = new JTextField("Jogador 1");
    private final JTextField campoJogador2 = new JTextField("Jogador 2");

    public TelaInicial() {
        setTitle("FortunaBoard");
        setSize(420, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel painel = new JPanel(new GridLayout(0, 1, 8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titulo = new JLabel("FORTUNABOARD", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JButton iniciar = new JButton("Iniciar partida");
        iniciar.addActionListener(e -> iniciarPartida());

        painel.add(titulo);
        painel.add(new JLabel("Nome do primeiro jogador:"));
        painel.add(campoJogador1);
        painel.add(new JLabel("Nome do segundo jogador:"));
        painel.add(campoJogador2);
        painel.add(iniciar);

        add(painel);
    }

    private void iniciarPartida() {
        String nome1 = campoJogador1.getText().trim();
        String nome2 = campoJogador2.getText().trim();

        if (nome1.isBlank() || nome2.isBlank()) {
            JOptionPane.showMessageDialog(
                    this, "Informe o nome dos dois jogadores."
            );
            return;
        }

        if (nome1.equalsIgnoreCase(nome2)) {
            JOptionPane.showMessageDialog(
                    this, "Os jogadores devem possuir nomes diferentes."
            );
            return;
        }

        try {
            Jogador jogador1 = new Jogador(
                    nome1, "Peão azul", new BigDecimal("1500")
            );

            Jogador jogador2 = new Jogador(
                    nome2, "Peão vermelho", new BigDecimal("1500")
            );

            Tabuleiro tabuleiro = criarTabuleiro();
            Partida partida = new Partida(
                    tabuleiro, List.of(jogador1, jogador2)
            );

            partida.iniciarPartida();

            ControladorPartida controlador = criarControlador(tabuleiro);

            TelaPartida tela = new TelaPartida(
                    partida,
                    controlador,
                    tabuleiro
            );
            tela.setVisible(true);
            dispose();

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível iniciar a partida:\n" + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    private Tabuleiro criarTabuleiro() {
        String[] nomes = {
                "Início",
                "Rua das Flores",
                "Avenida Azul",
                "Praça Central",
                "Rua do Sol",
                "Sorte ou Revés",
                "Alameda Verde",
                "Rua das Palmeiras",
                "Boulevard",
                "Avenida Brasil",
                "Prisão / Visita",
                "Rua Imperial",
                "Jardim das Acácias",
                "Avenida Paulista",
                "Rua do Comércio",
                "Sorte ou Revés",
                "Praça das Árvores",
                "Rua das Pedras",
                "Avenida Central",
                "Rua do Porto",
                "Descanso",
                "Rua das Nações",
                "Avenida Real",
                "Jardim Imperial",
                "Rua do Mercado",
                "Sorte ou Revés",
                "Avenida das Flores",
                "Rua da Praia",
                "Praça da Liberdade",
                "Boulevard Real",
                "Imposto",
                "Rua dos Nobres",
                "Avenida Vitória",
                "Rua do Castelo",
                "Jardim Tropical",
                "Sorte ou Revés",
                "Avenida do Lago",
                "Rua das Estrelas",
                "Praça da Fortuna",
                "Avenida da Vitória"
        };

        List<Casa> casas = new ArrayList<>();
        int contadorPropriedades = 0;

        for (int i = 0; i < nomes.length; i++) {
            TipoCasa tipo;
            Propriedade propriedade = null;

            if (i == 0) {
                tipo = TipoCasa.INICIO;
            } else if (i == 10) {
                tipo = TipoCasa.PRISAO;
            } else if (i == 20) {
                tipo = TipoCasa.DESCANSO;
            } else if (i == 30) {
                tipo = TipoCasa.IMPOSTO;
            } else if (i == 5 || i == 15 || i == 25 || i == 35) {
                tipo = TipoCasa.SORTE_OU_REVES;
            } else {
                tipo = TipoCasa.PROPRIEDADE;
                contadorPropriedades++;

                BigDecimal compra = BigDecimal.valueOf(
                        100 + contadorPropriedades * 25L
                );

                BigDecimal aluguel = BigDecimal.valueOf(
                        25 + contadorPropriedades * 5L
                );

                propriedade = new Propriedade(
                        nomes[i],
                        compra,
                        aluguel,
                        false
                );
            }

            casas.add(new Casa(i, nomes[i], tipo, propriedade));
        }

        return new Tabuleiro(casas);
    }

    private ControladorPartida criarControlador(Tabuleiro tabuleiro) {
        RegistroDividas registroDividas = new RegistroDividas();

        ServicoMovimentacao movimentacao = new ServicoMovimentacao(
                tabuleiro,
                new LancadorDados(new Dado(), new Dado()),
                criarExecutor(),
                registroDividas
        );

        return new ControladorPartida(
                movimentacao,
                new ServicoCompraPropriedade(),
                new ServicoResolucaoDivida(),
                new ServicoNegociacao(),
                new ServicoFalencia(),
                new ServicoResumoPartida()
        );
    }

    private ExecutorAcaoCasa criarExecutor() {
        EnumMap<TipoCasa, AcaoCasa> acoes = new EnumMap<>(TipoCasa.class);

        acoes.put(TipoCasa.INICIO,
                new AcaoInicio(new BigDecimal("200")));

        acoes.put(TipoCasa.PROPRIEDADE,
                new AcaoPropriedade());

        acoes.put(TipoCasa.SORTE_OU_REVES,
                new AcaoSorteOuReves(() -> {
                    if (ThreadLocalRandom.current().nextBoolean()) {
                        return new FabricaCartaPremio(
                                new BigDecimal("100")
                        ).criarCarta();
                    }

                    return new FabricaCartaPenalidade(
                            new BigDecimal("50")
                    ).criarCarta();
                }));

        acoes.put(TipoCasa.IMPOSTO,
                new AcaoImposto(new BigDecimal("100")));

        acoes.put(TipoCasa.PRISAO, new AcaoPrisao());

        acoes.put(TipoCasa.DESCANSO,
                new AcaoDescanso());

        return new ExecutorAcaoCasa(acoes);
    }
}