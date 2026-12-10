
package service;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Propriedade;
import br.com.fortunaboard.model.enums.TipoCasa;

import br.com.fortunaboard.service.ServicoCompraPropriedade;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ServicoCompraPropriedadeTest {

    private final ServicoCompraPropriedade servico =
            new ServicoCompraPropriedade();

    private Jogador criarJogador(BigDecimal saldo) {
        return new Jogador("Davi", "Personagem 1", saldo);
    }

    private Casa criarCasaDePropriedade(Propriedade propriedade) {
        return new Casa(
                1,
                propriedade.getNome(),
                TipoCasa.PROPRIEDADE,
                propriedade
        );
    }

    @Test
    void deveComprarPropriedadeDisponivel() {

        Jogador jogador = criarJogador(new BigDecimal("1000"));

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("300"),
                new BigDecimal("50"),
                true
        );

        Casa casa = criarCasaDePropriedade(propriedade);

        boolean comprou = servico.comprar(jogador, casa);

        assertTrue(comprou);
        assertSame(jogador, propriedade.getProprietario());

        assertEquals(
                0,
                jogador.getSaldo().compareTo(new BigDecimal("700"))
        );
    }

    @Test
    void naoDeveComprarPropriedadeSemSaldoSuficiente() {

        Jogador jogador = criarJogador(new BigDecimal("200"));

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("300"),
                new BigDecimal("50"),
                true
        );

        Casa casa = criarCasaDePropriedade(propriedade);

        boolean comprou = servico.comprar(jogador, casa);

        assertFalse(comprou);
        assertNull(propriedade.getProprietario());

        assertEquals(
                0,
                jogador.getSaldo().compareTo(new BigDecimal("200"))
        );
    }

    @Test
    void naoDeveComprarPropriedadeQueJaPossuiDono() {

        Jogador proprietario = criarJogador(new BigDecimal("1000"));
        Jogador comprador = new Jogador(
                "Jogador 2",
                "Personagem 2",
                new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("300"),
                new BigDecimal("50"),
                true
        );

        propriedade.comprar(proprietario);

        Casa casa = criarCasaDePropriedade(propriedade);

        boolean comprou = servico.comprar(comprador, casa);

        assertFalse(comprou);
        assertSame(proprietario, propriedade.getProprietario());

        assertEquals(
                0,
                comprador.getSaldo().compareTo(new BigDecimal("1000"))
        );
    }

    @Test
    void naoDeveComprarQuandoCasaNaoForPropriedade() {

        Jogador jogador = criarJogador(new BigDecimal("1000"));

        Casa casa = new Casa(
                1,
                "Descanso",
                TipoCasa.DESCANSO,
                null
        );

        boolean comprou = servico.comprar(jogador, casa);

        assertFalse(comprou);

        assertEquals(
                0,
                jogador.getSaldo().compareTo(new BigDecimal("1000"))
        );
    }

    @Test
    void naoDeveAceitarJogadorNulo() {

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("300"),
                new BigDecimal("50"),
                true
        );

        Casa casa = criarCasaDePropriedade(propriedade);

        assertThrows(
                NullPointerException.class,
                () -> servico.comprar(null, casa)
        );
    }

    @Test
    void naoDeveAceitarCasaNula() {

        Jogador jogador = criarJogador(new BigDecimal("1000"));

        assertThrows(
                NullPointerException.class,
                () -> servico.comprar(jogador, null)
        );
    }
}