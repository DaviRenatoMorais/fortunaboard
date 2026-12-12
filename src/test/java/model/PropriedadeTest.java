
package model;

import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Propriedade;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PropriedadeTest {

    private Jogador criarJogador(String nome) {
        return new Jogador(
                nome,
                "Carro",
                new BigDecimal("1500.00")
        );
    }

    private Propriedade criarPropriedade() {
        return new Propriedade(
                "Centro Comercial",
                new BigDecimal("500.00"),
                new BigDecimal("100.00"),
                true
        );
    }

    @Test
    void deveCriarPropriedadeDisponivel() {
        Propriedade propriedade = criarPropriedade();

        assertEquals("Centro Comercial", propriedade.getNome());
        assertTrue(propriedade.estaDisponivel());
        assertNull(propriedade.getProprietario());
        assertTrue(propriedade.permiteMelhoria());
    }

    @Test
    void devePermitirCompraQuandoJogadorPossuiSaldo() {
        Propriedade propriedade = criarPropriedade();
        Jogador jogador = criarJogador("Davi");

        boolean resultado = propriedade.comprar(jogador);

        assertTrue(resultado);
        assertEquals(jogador, propriedade.getProprietario());
        assertEquals(
                new BigDecimal("1000.00"),
                jogador.getSaldo()
        );
    }

    @Test
    void naoDevePermitirCompraQuandoSaldoForInsuficiente() {
        Propriedade propriedade = criarPropriedade();

        Jogador jogador = new Jogador(
                "Davi",
                "Carro",
                new BigDecimal("100.00")
        );

        boolean resultado = propriedade.comprar(jogador);

        assertFalse(resultado);
        assertTrue(propriedade.estaDisponivel());
        assertEquals(
                new BigDecimal("100.00"),
                jogador.getSaldo()
        );
    }

    @Test
    void naoDevePermitirCompraDePropriedadeAdquirida() {
        Propriedade propriedade = criarPropriedade();

        Jogador primeiro = criarJogador("Davi");
        Jogador segundo = criarJogador("Carlos");

        propriedade.comprar(primeiro);

        boolean resultado = propriedade.comprar(segundo);

        assertFalse(resultado);
        assertEquals(primeiro, propriedade.getProprietario());
    }

    @Test
    void deveCobrarAluguelETransferirAoProprietario() {
        Propriedade propriedade = criarPropriedade();

        Jogador proprietario = criarJogador("Davi");
        Jogador visitante = criarJogador("Carlos");

        propriedade.comprar(proprietario);

        boolean resultado = propriedade.cobrarAluguel(visitante);

        assertTrue(resultado);

        assertEquals(
                new BigDecimal("1100.00"),
                proprietario.getSaldo()
        );

        assertEquals(
                new BigDecimal("1400.00"),
                visitante.getSaldo()
        );
    }

    @Test
    void naoDeveCobrarAluguelDoProprioDono() {
        Propriedade propriedade = criarPropriedade();
        Jogador proprietario = criarJogador("Davi");

        propriedade.comprar(proprietario);

        boolean resultado = propriedade.cobrarAluguel(proprietario);

        assertTrue(resultado);

        assertEquals(
                new BigDecimal("1000.00"),
                proprietario.getSaldo()
        );
    }

    @Test
    void naoDeveTransferirAluguelQuandoSaldoForInsuficiente() {
        Propriedade propriedade = criarPropriedade();

        Jogador proprietario = criarJogador("Davi");

        Jogador visitante = new Jogador(
                "Carlos",
                "Carro",
                new BigDecimal("50.00")
        );

        propriedade.comprar(proprietario);

        boolean resultado = propriedade.cobrarAluguel(visitante);

        assertFalse(resultado);

        assertEquals(
                new BigDecimal("1000.00"),
                proprietario.getSaldo()
        );

        assertEquals(
                new BigDecimal("50.00"),
                visitante.getSaldo()
        );
    }
}