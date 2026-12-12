package br.com.fortunaboard.service;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;
import br.com.fortunaboard.model.ResultadoLancamento;
import br.com.fortunaboard.model.ResultadoMovimentacao;
import br.com.fortunaboard.model.Tabuleiro;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.strategy.ContextoAcaoCasa;
import br.com.fortunaboard.strategy.ResultadoAcaoCasa;

import java.util.Objects;

public class ServicoMovimentacao {

    private final Tabuleiro tabuleiro;
    private final LancadorDados lancadorDados;
    private final ExecutorAcaoCasa executorAcaoCasa;
    private final Casa casaInicio;
    private final RegistroDividas registroDividas;

    // Mantém compatibilidade com o construtor anterior.
    public ServicoMovimentacao(
            Tabuleiro tabuleiro,
            LancadorDados lancadorDados,
            ExecutorAcaoCasa executorAcaoCasa
    ) {
        this(
                tabuleiro,
                lancadorDados,
                executorAcaoCasa,
                new RegistroDividas()
        );
    }

    // Permite compartilhar o registro de dívidas da partida.
    public ServicoMovimentacao(
            Tabuleiro tabuleiro,
            LancadorDados lancadorDados,
            ExecutorAcaoCasa executorAcaoCasa,
            RegistroDividas registroDividas
    ) {
        this.tabuleiro = Objects.requireNonNull(tabuleiro);
        this.lancadorDados = Objects.requireNonNull(lancadorDados);
        this.executorAcaoCasa = Objects.requireNonNull(executorAcaoCasa);
        this.registroDividas = Objects.requireNonNull(registroDividas);

        // Localiza a casa inicial do tabuleiro.
        this.casaInicio = tabuleiro.getCasas()
                .stream()
                .filter(casa -> casa.getTipo() == TipoCasa.INICIO)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "O tabuleiro precisa possuir uma casa inicial."
                ));
    }

    public ResultadoMovimentacao movimentar(Jogador jogador) {

        Objects.requireNonNull(jogador);

        // 1. Lança os dois dados.
        ResultadoLancamento lancamento = lancadorDados.lancar();

        // 2. Movimenta o jogador e identifica quantas voltas completou.
        int voltasCompletadas = jogador.mover(
                lancamento.getTotal(),
                tabuleiro.getTamanho()
        );

        // 3. Concede a recompensa por cada volta completada.
        ResultadoAcaoCasa resultadoInicio = ResultadoAcaoCasa.EXECUTADA;

        for (int i = 0; i < voltasCompletadas; i++) {

            ContextoAcaoCasa contextoInicio = new ContextoAcaoCasa(
                    jogador,
                    casaInicio,
                    true,
                    registroDividas
            );

            resultadoInicio = executorAcaoCasa.executar(contextoInicio);
        }

        // 4. Identifica a casa em que o jogador terminou.
        Casa casaDestino = tabuleiro.getCasa(jogador.getPosicao());

        // 5. Executa a ação da casa de destino.
        // Se for Início, a recompensa já foi processada acima.
        ResultadoAcaoCasa resultadoDestino;

        if (casaDestino.getTipo() == TipoCasa.INICIO) {
            resultadoDestino = resultadoInicio;
        } else {

            ContextoAcaoCasa contextoDestino = new ContextoAcaoCasa(
                    jogador,
                    casaDestino,
                    false,
                    registroDividas
            );

            resultadoDestino = executorAcaoCasa.executar(contextoDestino);
        }

        return new ResultadoMovimentacao(
                lancamento,
                voltasCompletadas,
                casaDestino,
                resultadoDestino
        );
    }

    public RegistroDividas getRegistroDividas() {
        return registroDividas;
    }
}