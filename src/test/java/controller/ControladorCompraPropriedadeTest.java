package controller;

import br.com.fortunaboard.controller.ControladorPartida;
import br.com.fortunaboard.model.*;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.service.*;
import br.com.fortunaboard.strategy.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControladorCompraPropriedadeTest {

    // Cenário auxiliar para centralizar a preparação da partida.
    private record Cenario(
            Partida partida,
            ControladorPartida controlador,
            Propriedade propriedade,
            Jogador jogador
    ) {}

    // Cria dados previsíveis para testar a movimentação.
    private Dado dadoFixo(int valor) {
        return new Dado() {
            @Override
            public int lancar() {
                return valor;
            }
        };
    }

    // Prepara um tabuleiro em que a propriedade está na posição 2.
    private Cenario criarCenario(
            int primeiroDado,
            int segundoDado,
            BigDecimal saldoInicial,
            BigDecimal valorCompra
    ) {
        Propriedade propriedade = new Propriedade(
                "Terreno Central",
                valorCompra,
                new BigDecimal("50"),
                true
        );

        List<Casa> casas = List.of(
                new Casa(0, "Início", TipoCasa.INICIO, null),
                new Casa(1, "Descanso 1", TipoCasa.DESCANSO, null),
                new Casa(2, "Terreno Central", TipoCasa.PROPRIEDADE, propriedade),
                new Casa(3, "Descanso 2", TipoCasa.DESCANSO, null)
        );

        Tabuleiro tabuleiro = new Tabuleiro(casas);

        Jogador jogador = new Jogador(
                "Jogador 1",
                "Personagem 1",
                saldoInicial
        );

        Jogador segundoJogador = new Jogador(
                "Jogador 2",
                "Personagem 2",
                new BigDecimal("1000")
        );

        Partida partida = new Partida(
                tabuleiro,
                List.of(jogador, segundoJogador)
        );

        partida.iniciarPartida();

        // Strategy: cada tipo de casa possui sua própria implementação.
        Map<TipoCasa, AcaoCasa> acoes = Map.of(
                TipoCasa.INICIO,
                new AcaoInicio(new BigDecimal("200")),

                TipoCasa.DESCANSO,
                new AcaoDescanso(),

                TipoCasa.PROPRIEDADE,
                new AcaoPropriedade()
        );

        ExecutorAcaoCasa executor = new ExecutorAcaoCasa(acoes);

        LancadorDados lancadorDados = new LancadorDados(
                dadoFixo(primeiroDado),
                dadoFixo(segundoDado)
        );

        ServicoMovimentacao servicoMovimentacao =
                new ServicoMovimentacao(
                        tabuleiro,
                        lancadorDados,
                        executor
                );

        ServicoCompraPropriedade servicoCompraPropriedade =
                new ServicoCompraPropriedade();

        ControladorPartida controlador = new ControladorPartida(
                servicoMovimentacao,
                servicoCompraPropriedade,
                new ServicoResolucaoDivida(),
                new ServicoNegociacao(),
                new ServicoFalencia(),
                new ServicoResumoPartida()
        );

        return new Cenario(
                partida,
                controlador,
                propriedade,
                jogador
        );
    }

    @Test
    void deveComprarPropriedadeQuandoDisponivel() {
        Cenario cenario = criarCenario(
                1, 1,
                new BigDecimal("1000"),
                new BigDecimal("300")
        );

        ResultadoMovimentacao resultado =
                cenario.controlador().executarMovimentacao(
                        cenario.partida()
                );

        assertEquals(
                ResultadoAcaoCasa.COMPRA_DISPONIVEL,
                resultado.resultadoAcaoDestino()
        );

        boolean comprou = cenario.controlador().comprarPropriedade(
                cenario.partida(),
                resultado
        );

        assertTrue(comprou);
        assertSame(
                cenario.jogador(),
                cenario.propriedade().getProprietario()
        );
        assertEquals(
                0,
                new BigDecimal("700").compareTo(
                        cenario.jogador().getSaldo()
                )
        );
    }

    @Test
    void devePermitirDesistirDaCompra() {
        Cenario cenario = criarCenario(
                1, 1,
                new BigDecimal("1000"),
                new BigDecimal("300")
        );

        ResultadoMovimentacao resultado =
                cenario.controlador().executarMovimentacao(
                        cenario.partida()
                );

        assertEquals(
                ResultadoAcaoCasa.COMPRA_DISPONIVEL,
                resultado.resultadoAcaoDestino()
        );

        // O jogador decide não chamar comprarPropriedade().
        assertTrue(cenario.propriedade().estaDisponivel());

        assertEquals(
                0,
                new BigDecimal("1000").compareTo(
                        cenario.jogador().getSaldo()
                )
        );

        cenario.controlador().finalizarTurno(cenario.partida());

        assertEquals(
                "Jogador 2",
                cenario.partida().getJogadorAtual().getNome()
        );
    }

    @Test
    void naoDeveComprarQuandoJogadorNaoPossuiSaldoSuficiente() {
        Cenario cenario = criarCenario(
                1, 1,
                new BigDecimal("100"),
                new BigDecimal("300")
        );

        ResultadoMovimentacao resultado =
                cenario.controlador().executarMovimentacao(
                        cenario.partida()
                );

        boolean comprou = cenario.controlador().comprarPropriedade(
                cenario.partida(),
                resultado
        );

        assertFalse(comprou);
        assertNull(cenario.propriedade().getProprietario());
        assertTrue(cenario.propriedade().estaDisponivel());

        assertEquals(
                0,
                new BigDecimal("100").compareTo(
                        cenario.jogador().getSaldo()
                )
        );
    }

    @Test
    void naoDeveComprarQuandoJogadorPararEmOutraCasa() {
        // 1 + 2 = 3: o jogador chega à casa de descanso.
        Cenario cenario = criarCenario(
                1, 2,
                new BigDecimal("1000"),
                new BigDecimal("300")
        );

        ResultadoMovimentacao resultado =
                cenario.controlador().executarMovimentacao(
                        cenario.partida()
                );

        assertEquals(
                ResultadoAcaoCasa.EXECUTADA,
                resultado.resultadoAcaoDestino()
        );

        boolean comprou = cenario.controlador().comprarPropriedade(
                cenario.partida(),
                resultado
        );

        assertFalse(comprou);
        assertTrue(cenario.propriedade().estaDisponivel());

        assertEquals(
                0,
                new BigDecimal("1000").compareTo(
                        cenario.jogador().getSaldo()
                )
        );
    }
}