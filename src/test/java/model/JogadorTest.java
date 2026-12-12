package model;

import br.com.fortunaboard.model.Jogador;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class JogadorTest {

    @Test
    void deveCriarJogadorComDadosIniciais() {
        Jogador jogador = new Jogador(
                "Davi",
                "Carro",
                new BigDecimal("1500.00")
        );

        assertEquals("Davi", jogador.getNome());
        assertEquals("Carro", jogador.getPersonagem());
        assertEquals(new BigDecimal("1500.00"), jogador.getSaldo());
        assertEquals(0, jogador.getPosicao());
        assertFalse(jogador.isFalido());
    }

    @Test
    void deveCreditarDinheiro() {
        Jogador jogador = criarJogador();

        jogador.creditar(new BigDecimal("500.00"));

        assertEquals(
                new BigDecimal("2000.00"),
                jogador.getSaldo()
        );
    }

    @Test
    void deveDebitarDinheiroQuandoPossuirSaldo() {
        Jogador jogador = criarJogador();

        boolean resultado = jogador.debitar(
                new BigDecimal("300.00")
        );

        assertTrue(resultado);
        assertEquals(
                new BigDecimal("1200.00"),
                jogador.getSaldo()
        );
    }

    @Test
    void naoDeveDebitarQuandoNaoPossuirSaldoSuficiente() {
        Jogador jogador = criarJogador();

        boolean resultado = jogador.debitar(
                new BigDecimal("2000.00")
        );

        assertFalse(resultado);
        assertEquals(
                new BigDecimal("1500.00"),
                jogador.getSaldo()
        );
    }

    @Test
    void deveMoverJogadorPeloTabuleiro() {
        Jogador jogador = criarJogador();

        int voltas = jogador.mover(5, 40);

        assertEquals(0, voltas);
        assertEquals(5, jogador.getPosicao());
    }

    @Test
    void deveIdentificarVoltaCompleta() {
        Jogador jogador = criarJogador();

        jogador.mover(38, 40);
        int voltas = jogador.mover(5, 40);

        assertEquals(1, voltas);
        assertEquals(3, jogador.getPosicao());
    }

    @Test
    void deveMarcarJogadorComoFalido() {
        Jogador jogador = criarJogador();

        jogador.marcarComoFalido();

        assertTrue(jogador.isFalido());
    }

    private Jogador criarJogador() {
        return new Jogador(
                "Davi",
                "Carro",
                new BigDecimal("1500.00")
        );
    }
}