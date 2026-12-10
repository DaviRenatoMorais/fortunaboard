package service;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.enums.TipoDivida;

import br.com.fortunaboard.service.ServicoResolucaoDivida;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ServicoResolucaoDividaTest {

    private final ServicoResolucaoDivida servico =
            new ServicoResolucaoDivida();

    private Jogador criarJogador(String nome, String saldo) {
        return new Jogador(
                nome,
                "Personagem",
                new BigDecimal(saldo)
        );
    }

    @Test
    void deveQuitarDividaETransferirValorAoCredor() {

        Jogador devedor = criarJogador("Devedor", "500");
        Jogador credor = criarJogador("Credor", "100");

        Divida divida = new Divida(
                devedor,
                credor,
                new BigDecimal("200"),
                TipoDivida.ALUGUEL
        );

        boolean resultado = servico.tentarQuitar(divida);

        assertTrue(resultado);
        assertTrue(divida.isQuitada());

        assertEquals(
                0,
                new BigDecimal("300").compareTo(devedor.getSaldo())
        );

        assertEquals(
                0,
                new BigDecimal("300").compareTo(credor.getSaldo())
        );
    }

    @Test
    void deveQuitarDividaSemCredor() {

        Jogador devedor = criarJogador("Devedor", "500");

        Divida divida = new Divida(
                devedor,
                null,
                new BigDecimal("200"),
                TipoDivida.IMPOSTO
        );

        boolean resultado = servico.tentarQuitar(divida);

        assertTrue(resultado);
        assertTrue(divida.isQuitada());

        assertEquals(
                0,
                new BigDecimal("300").compareTo(devedor.getSaldo())
        );
    }

    @Test
    void naoDeveQuitarQuandoSaldoForInsuficiente() {

        Jogador devedor = criarJogador("Devedor", "100");
        Jogador credor = criarJogador("Credor", "200");

        Divida divida = new Divida(
                devedor,
                credor,
                new BigDecimal("300"),
                TipoDivida.ALUGUEL
        );

        boolean resultado = servico.tentarQuitar(divida);

        assertFalse(resultado);
        assertTrue(divida.estaPendente());

        assertEquals(
                0,
                new BigDecimal("100").compareTo(devedor.getSaldo())
        );

        assertEquals(
                0,
                new BigDecimal("200").compareTo(credor.getSaldo())
        );
    }

    @Test
    void naoDeveCobrarNovamenteUmaDividaQuitada() {

        Jogador devedor = criarJogador("Devedor", "500");
        Jogador credor = criarJogador("Credor", "100");

        Divida divida = new Divida(
                devedor,
                credor,
                new BigDecimal("200"),
                TipoDivida.ALUGUEL
        );

        assertTrue(servico.tentarQuitar(divida));

        boolean segundaTentativa = servico.tentarQuitar(divida);

        assertTrue(segundaTentativa);

        assertEquals(
                0,
                new BigDecimal("300").compareTo(devedor.getSaldo())
        );

        assertEquals(
                0,
                new BigDecimal("300").compareTo(credor.getSaldo())
        );
    }

    @Test
    void naoDevePermitirDividaComValorZero() {

        Jogador devedor = criarJogador("Devedor", "500");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Divida(
                        devedor,
                        null,
                        BigDecimal.ZERO,
                        TipoDivida.IMPOSTO
                )
        );
    }

    @Test
    void naoDevePermitirDevedorComoProprioCredor() {

        Jogador jogador = criarJogador("Jogador", "500");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Divida(
                        jogador,
                        jogador,
                        new BigDecimal("100"),
                        TipoDivida.ALUGUEL
                )
        );
    }

    @Test
    void deveRejeitarDividaNula() {

        assertThrows(
                NullPointerException.class,
                () -> servico.tentarQuitar(null)
        );
    }
}