
package br.com.fortunaboard.controller;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Partida;
import br.com.fortunaboard.model.Propriedade;
import br.com.fortunaboard.model.ResultadoMovimentacao;
import br.com.fortunaboard.model.enums.EstadoPartida;
import br.com.fortunaboard.service.*;
import br.com.fortunaboard.strategy.ResultadoAcaoCasa;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Controlador responsável por coordenar as operações da partida.
 *
 * Aplica o princípio GRASP Controller, mantendo a coordenação
 * do fluxo fora das classes de domínio.
 */
public class ControladorPartida {

    private final ServicoMovimentacao servicoMovimentacao;
    private final ServicoCompraPropriedade servicoCompraPropriedade;
    private final ServicoResolucaoDivida servicoResolucaoDivida;
    private final ServicoNegociacao servicoNegociacao;
    private final ServicoFalencia servicoFalencia;

    /**
     * Construtor simplificado.
     *
     * Recebe o serviço de movimentação e instancia
     * automaticamente os demais serviços.
     */
    public ControladorPartida(
            ServicoMovimentacao servicoMovimentacao
    ) {
        this(
                servicoMovimentacao,
                new ServicoCompraPropriedade(),
                new ServicoResolucaoDivida(),
                new ServicoNegociacao(),
                new ServicoFalencia()
        );
    }


    // Mantém compatibilidade com o construtor que recebe dois serviços.
    public ControladorPartida(
            ServicoMovimentacao servicoMovimentacao,
            ServicoCompraPropriedade servicoCompraPropriedade
    ) {
        this(
                servicoMovimentacao,
                servicoCompraPropriedade,
                new ServicoResolucaoDivida(),
                new ServicoNegociacao(),
                new ServicoFalencia()
        );
    }

    // Mantém compatibilidade com o construtor que recebe três serviços.
    public ControladorPartida(
            ServicoMovimentacao servicoMovimentacao,
            ServicoCompraPropriedade servicoCompraPropriedade,
            ServicoResolucaoDivida servicoResolucaoDivida
    ) {
        this(
                servicoMovimentacao,
                servicoCompraPropriedade,
                servicoResolucaoDivida,
                new ServicoNegociacao(),
                new ServicoFalencia()
        );
    }

    /**
     * Construtor intermediário.
     *
     * Permite injetar os quatro serviços principais
     * e instancia automaticamente o serviço de falência.
     */
    public ControladorPartida(
            ServicoMovimentacao servicoMovimentacao,
            ServicoCompraPropriedade servicoCompraPropriedade,
            ServicoResolucaoDivida servicoResolucaoDivida,
            ServicoNegociacao servicoNegociacao
    ) {
        this(
                servicoMovimentacao,
                servicoCompraPropriedade,
                servicoResolucaoDivida,
                servicoNegociacao,
                new ServicoFalencia()
        );
    }

    /**
     * Construtor completo.
     *
     * Recebe e valida todos os serviços necessários
     * para coordenar as operações da partida.
     */
    public ControladorPartida(
            ServicoMovimentacao servicoMovimentacao,
            ServicoCompraPropriedade servicoCompraPropriedade,
            ServicoResolucaoDivida servicoResolucaoDivida,
            ServicoNegociacao servicoNegociacao,
            ServicoFalencia servicoFalencia
    ) {
        this.servicoMovimentacao = Objects.requireNonNull(
                servicoMovimentacao,
                "O serviço de movimentação não pode ser nulo."
        );

        this.servicoCompraPropriedade = Objects.requireNonNull(
                servicoCompraPropriedade,
                "O serviço de compra não pode ser nulo."
        );

        this.servicoResolucaoDivida = Objects.requireNonNull(
                servicoResolucaoDivida,
                "O serviço de resolução de dívidas não pode ser nulo."
        );

        this.servicoNegociacao = Objects.requireNonNull(
                servicoNegociacao,
                "O serviço de negociação não pode ser nulo."
        );

        this.servicoFalencia = Objects.requireNonNull(
                servicoFalencia,
                "O serviço de falência não pode ser nulo."
        );
    }

    /**
     * Executa a movimentação do jogador que possui a vez.
     */
    public ResultadoMovimentacao executarMovimentacao(Partida partida) {

        Objects.requireNonNull(partida, "A partida não pode ser nula.");

        Jogador jogadorAtual = partida.getJogadorAtual();

        return servicoMovimentacao.movimentar(jogadorAtual);
    }

    /**
     * Tenta comprar a propriedade em que o jogador parou.
     *
     * A compra somente é permitida quando a movimentação
     * identificou uma oportunidade de compra.
     */
    public boolean comprarPropriedade(
            Partida partida,
            ResultadoMovimentacao resultado
    ) {

        Objects.requireNonNull(partida, "A partida não pode ser nula.");
        Objects.requireNonNull(resultado, "Resultado obrigatório.");

        Jogador jogadorAtual = partida.getJogadorAtual();

        if (resultado.resultadoAcaoDestino()
                != ResultadoAcaoCasa.COMPRA_DISPONIVEL) {
            return false;
        }

        return servicoCompraPropriedade.comprar(
                jogadorAtual,
                resultado.casaDestino()
        );
    }

    /**
     * Coordena a negociação de uma propriedade entre dois jogadores.
     *
     * A validação e a execução financeira ficam sob responsabilidade
     * do ServicoNegociacao.
     */
    public boolean negociarPropriedade(
            Jogador vendedor,
            Jogador comprador,
            Propriedade propriedade,
            BigDecimal valor,
            boolean vendedorAceitou,
            boolean compradorAceitou
    ) {

        return servicoNegociacao.negociar(
                vendedor,
                comprador,
                propriedade,
                valor,
                vendedorAceitou,
                compradorAceitou
        );
    }

    /**
     * Retorna uma lista das dívidas que ainda não foram quitadas.
     */
    public List<Divida> consultarDividasPendentes() {

        return servicoMovimentacao
                .getRegistroDividas()
                .getDividasPendentes();
    }

    /**
     * Tenta quitar uma dívida específica.
     *
     * A resolução financeira permanece sob responsabilidade
     * do ServicoResolucaoDivida.
     */
    public boolean tentarResolverDivida(Divida divida) {

        Objects.requireNonNull(divida, "A dívida não pode ser nula.");

        return servicoResolucaoDivida.tentarQuitar(divida);
    }

    /**
     * Tenta quitar todas as dívidas atualmente pendentes.
     *
     * Retorna a quantidade de dívidas que foram quitadas.
     */
    public int tentarResolverDividasPendentes() {

        int dividasQuitadas = 0;

        // Trabalha sobre uma cópia da lista de dívidas pendentes.
        for (Divida divida : consultarDividasPendentes()) {

            if (servicoResolucaoDivida.tentarQuitar(divida)) {
                dividasQuitadas++;
            }
        }

        return dividasQuitadas;
    }

    /**
     * Avalia a situação financeira de um jogador e verifica
     * se ele deve ser declarado falido.
     *
     * A falência somente é declarada quando as condições
     * financeiras são atendidas e as negociações foram esgotadas.
     *
     * @param partida partida em andamento
     * @param jogador jogador cuja situação será avaliada
     * @param negociacoesEsgotadas indica se as possibilidades
     *                             de negociação foram esgotadas
     * @return true se o jogador foi declarado falido
     */
    public boolean avaliarFalencia(
            Partida partida,
            Jogador jogador,
            boolean negociacoesEsgotadas
    ) {

        Objects.requireNonNull(partida, "A partida não pode ser nula.");
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");

        if (partida.getEstado() != EstadoPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                    "A partida precisa estar em andamento."
            );
        }

        if (!partida.getJogadores().contains(jogador)) {
            throw new IllegalArgumentException(
                    "O jogador não pertence a esta partida."
            );
        }

        // Utiliza o mesmo registro de dívidas da movimentação.
        boolean jogadorFaliu = servicoFalencia.avaliarFalencia(
                jogador,
                servicoMovimentacao.getRegistroDividas(),
                negociacoesEsgotadas
        );

        if (jogadorFaliu) {

            long jogadoresAtivos = partida.getJogadores()
                    .stream()
                    .filter(j -> !j.isFalido())
                    .count();

            // A partida termina quando resta no máximo
            // um jogador solvente.
            if (jogadoresAtivos <= 1) {
                partida.encerrarPartida();
            }
        }

        return jogadorFaliu;
    }

    /**
     * Finaliza o turno atual e passa a vez ao próximo jogador.
     *
     * Deve ser chamado depois de resolver eventuais compras
     * ou pagamentos pendentes da jogada.
     */
    public void finalizarTurno(Partida partida) {

        Objects.requireNonNull(partida, "A partida não pode ser nula.");

        partida.avancarTurno();
    }
}