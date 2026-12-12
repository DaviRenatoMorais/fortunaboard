package model;

import br.com.fortunaboard.model.CartaSorteOuReves;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;
import br.com.fortunaboard.strategy.PagarDinheiro;
import br.com.fortunaboard.strategy.ReceberDinheiro;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CartaSorteOuRevesTest {

    @Test
    void deveAplicarEfeitoDeReceberDinheiro() {
        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        CartaSorteOuReves carta = new CartaSorteOuReves(
                "Você recebeu um prêmio!",
                new ReceberDinheiro(new BigDecimal("200"))
        );

        carta.aplicar(jogador);

        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1200")
        ));
    }

    @Test
    void deveAplicarEfeitoDePagarDinheiro() {
        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        CartaSorteOuReves carta = new CartaSorteOuReves(
                "Você pagou uma taxa!",
                new PagarDinheiro(new BigDecimal("300"))
        );

        carta.aplicar(jogador);

        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("700")
        ));
    }

    @Test
    void naoDeveCobrarQuandoJogadorNaoTemSaldoSuficiente() {
        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("100")
        );

        CartaSorteOuReves carta = new CartaSorteOuReves(
                "Você pagou uma taxa!",
                new PagarDinheiro(new BigDecimal("300"))
        );

        carta.aplicar(jogador);

        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("100")
        ));
    }

    @Test
    void naoDeveCriarCartaSemDescricao() {
        assertThrows(IllegalArgumentException.class, () ->
                new CartaSorteOuReves(
                        " ",
                        new ReceberDinheiro(new BigDecimal("100"))
                )
        );
    }

    @Test
    void deveAplicarEfeitoDePagamentoComRegistroDeDividas() {
        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("100")
        );

        RegistroDividas registro = new RegistroDividas();

        CartaSorteOuReves carta = new CartaSorteOuReves(
                "Pague 300",
                new PagarDinheiro(new BigDecimal("300"))
        );

        carta.aplicar(jogador, registro);

        assertTrue(registro.possuiDividasPendentes());
        assertEquals(1, registro.getDividasPendentes().size());

        assertEquals(
                0,
                new BigDecimal("300").compareTo(
                        registro.getDividasPendentes().get(0).getValor()
                )
        );
    }
}