package controller;

import br.com.fortunaboard.controller.ControladorPartida;
import br.com.fortunaboard.model.*;
import br.com.fortunaboard.model.enums.EstadoPartida;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.model.enums.TipoDivida;
import br.com.fortunaboard.service.*;
import br.com.fortunaboard.strategy.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControladorPartidaTest {

    // Cria um dado com resultado fixo para tornar os testes previsíveis.
    private Dado criarDadoFixo(int valor) {
        return new Dado() {
            @Override
            public int lancar() {
                return valor;
            }
        };
    }


    // Cria um tabuleiro simples para os testes de movimentação.
    // O quarto argumento representa a propriedade associada à casa.
    // Como início e descanso não são propriedades, utilizamos null.
    private Tabuleiro criarTabuleiro() {
        return new Tabuleiro(List.of(
                new Casa(0, "Início", TipoCasa.INICIO, null),
                new Casa(1, "Descanso", TipoCasa.DESCANSO, null),
                new Casa(2, "Descanso", TipoCasa.DESCANSO, null),
                new Casa(3, "Descanso", TipoCasa.DESCANSO, null)
        ));
    }


    // Configura as ações associadas aos tipos de casa utilizados.
    private ExecutorAcaoCasa criarExecutor() {
        return new ExecutorAcaoCasa(Map.of(
                TipoCasa.INICIO, new AcaoInicio(new BigDecimal("200")),
                TipoCasa.DESCANSO, new AcaoDescanso()
        ));
    }

    // Cria uma partida com dois jogadores.
    private Partida criarPartida() {
        Jogador jogador1 = new Jogador(
                "Davi",
                "Personagem 1",
                new BigDecimal("1500")
        );

        Jogador jogador2 = new Jogador(
                "Jogador 2",
                "Personagem 2",
                new BigDecimal("1500")
        );

        return new Partida(
                criarTabuleiro(),
                List.of(jogador1, jogador2)
        );
    }

    // Cria um controlador com todos os serviços necessários.
    // O construtor recebe um ServicoMovimentacao válido.
    private ControladorPartida criarControlador() {
        Tabuleiro tabuleiro = criarTabuleiro();

        LancadorDados lancadorDados = new LancadorDados(
                criarDadoFixo(1),
                criarDadoFixo(1)
        );

        ServicoMovimentacao servicoMovimentacao =
                new ServicoMovimentacao(
                        tabuleiro,
                        lancadorDados,
                        criarExecutor()
                );

        return new ControladorPartida(
                servicoMovimentacao,
                new ServicoCompraPropriedade(),
                new ServicoResolucaoDivida(),
                new ServicoNegociacao(),
                new ServicoFalencia(),
                new ServicoResumoPartida()
        );
    }

    @Test
    void deveMovimentarJogadorAtual() {
        Partida partida = criarPartida();
        ControladorPartida controlador = criarControlador();

        partida.iniciarPartida();

        Jogador jogadorAtual = partida.getJogadorAtual();

        ResultadoMovimentacao resultado =
                controlador.executarMovimentacao(partida);

        assertNotNull(resultado);
        assertEquals(2, jogadorAtual.getPosicao());
    }

    @Test
    void devePassarTurnoParaProximoJogador() {
        Partida partida = criarPartida();
        ControladorPartida controlador = criarControlador();

        partida.iniciarPartida();

        Jogador primeiroJogador = partida.getJogadorAtual();

        controlador.finalizarTurno(partida);

        assertNotSame(primeiroJogador, partida.getJogadorAtual());
        assertEquals("Jogador 2", partida.getJogadorAtual().getNome());
    }

    @Test
    void naoDeveMovimentarPartidaAntesDeIniciar() {
        Partida partida = criarPartida();
        ControladorPartida controlador = criarControlador();

        assertThrows(
                IllegalStateException.class,
                () -> controlador.executarMovimentacao(partida)
        );
    }

    @Test
    void naoDeveFinalizarTurnoAntesDeIniciarPartida() {
        Partida partida = criarPartida();
        ControladorPartida controlador = criarControlador();

        assertThrows(
                IllegalStateException.class,
                () -> controlador.finalizarTurno(partida)
        );
    }

    @Test
    void naoDeveAceitarPartidaNula() {
        ControladorPartida controlador = criarControlador();

        assertThrows(
                NullPointerException.class,
                () -> controlador.executarMovimentacao(null)
        );
    }

    @Test
    void deveNegociarPropriedadePeloControlador() {
        ControladorPartida controlador = criarControlador();

        Jogador vendedor = new Jogador(
                "Vendedor",
                "Personagem 1",
                new BigDecimal("1000")
        );

        Jogador comprador = new Jogador(
                "Comprador",
                "Personagem 2",
                new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Terreno Central",
                new BigDecimal("200"),
                new BigDecimal("50"),
                false
        );

        assertTrue(propriedade.comprar(vendedor));

        boolean negociacaoRealizada =
                controlador.negociarPropriedade(
                        vendedor,
                        comprador,
                        propriedade,
                        new BigDecimal("300"),
                        true,
                        true
                );

        assertTrue(negociacaoRealizada);
        assertSame(comprador, propriedade.getProprietario());

        assertEquals(
                new BigDecimal("1100"),
                vendedor.getSaldo()
        );

        assertEquals(
                new BigDecimal("700"),
                comprador.getSaldo()
        );
    }

    @Test
    void naoDeveNegociarPropriedadeQuandoUmaParteRecusar() {
        ControladorPartida controlador = criarControlador();

        Jogador vendedor = new Jogador(
                "Vendedor",
                "Personagem 1",
                new BigDecimal("1000")
        );

        Jogador comprador = new Jogador(
                "Comprador",
                "Personagem 2",
                new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Terreno Central",
                new BigDecimal("200"),
                new BigDecimal("50"),
                false
        );

        assertTrue(propriedade.comprar(vendedor));

        boolean negociacaoRealizada =
                controlador.negociarPropriedade(
                        vendedor,
                        comprador,
                        propriedade,
                        new BigDecimal("300"),
                        true,
                        false
                );

        assertFalse(negociacaoRealizada);
        assertSame(vendedor, propriedade.getProprietario());

        assertEquals(
                new BigDecimal("800"),
                vendedor.getSaldo()
        );

        assertEquals(
                new BigDecimal("1000"),
                comprador.getSaldo()
        );
    }


    @Test
    void devePermitirQuitarDividaAposNegociarPropriedade() {
        ControladorPartida controlador = criarControlador();

        Jogador devedor = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("1000")
        );

        Jogador comprador = new Jogador(
                "Comprador",
                "Personagem 2",
                new BigDecimal("1000")
        );

        Jogador credor = new Jogador(
                "Credor",
                "Personagem 3",
                new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Terreno Central",
                new BigDecimal("200"),
                new BigDecimal("50"),
                false
        );

        // O devedor compra a propriedade.
        assertTrue(propriedade.comprar(devedor));

        // A dívida é maior que o saldo atual do devedor.
        Divida divida = new Divida(
                devedor,
                credor,
                new BigDecimal("1000"),
                TipoDivida.ALUGUEL
        );

        // Primeira tentativa: não possui saldo suficiente.
        assertFalse(controlador.tentarResolverDivida(divida));
        assertFalse(divida.isQuitada());

        // O devedor negocia a propriedade e recebe dinheiro.
        assertTrue(controlador.negociarPropriedade(
                devedor,
                comprador,
                propriedade,
                new BigDecimal("600"),
                true,
                true
        ));

        // Segunda tentativa: agora possui saldo suficiente.
        assertTrue(controlador.tentarResolverDivida(divida));

        // Verifica se a dívida foi efetivamente quitada.
        assertTrue(divida.isQuitada());

        // Verifica a transferência da propriedade.
        assertSame(comprador, propriedade.getProprietario());

        // Verifica os saldos após a negociação e o pagamento.
        assertEquals(new BigDecimal("400"), devedor.getSaldo());
        assertEquals(new BigDecimal("400"), comprador.getSaldo());
        assertEquals(new BigDecimal("2000"), credor.getSaldo());
    }

    @Test
    void deveGerarResumoFinalDaPartida() {
        Partida partida = criarPartida(); // Use o helper de criação de partida já existente.
        partida.iniciarPartida();
        partida.encerrarPartida();

        ControladorPartida controlador = criarControlador();

        ResumoPartida resumo = controlador.gerarResumoFinal(partida);

        assertEquals(EstadoPartida.ENCERRADA, resumo.estado());
        assertEquals(2, resumo.jogadores().size());
    }
}