package service;

import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Propriedade;
import br.com.fortunaboard.service.ServicoNegociacao;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ServicoNegociacaoTest {

    private final ServicoNegociacao servico = new ServicoNegociacao();

    @Test
    void deveTransferirPropriedadeQuandoAmbosAceitam() {
        Jogador vendedor = new Jogador(
                "Vendedor", "Personagem 1", new BigDecimal("500")
        );

        Jogador comprador = new Jogador(
                "Comprador", "Personagem 2", new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("500"),
                new BigDecimal("100"),
                true
        );

        assertTrue(propriedade.comprar(vendedor));

        boolean resultado = servico.negociar(
                vendedor,
                comprador,
                propriedade,
                new BigDecimal("300"),
                true,
                true
        );

        assertTrue(resultado);
        assertSame(comprador, propriedade.getProprietario());

        assertEquals(
                0,
                vendedor.getSaldo().compareTo(new BigDecimal("300"))
        );

        assertEquals(
                0,
                comprador.getSaldo().compareTo(new BigDecimal("700"))
        );
    }

    @Test
    void naoDeveNegociarQuandoUmJogadorNaoAceita() {
        Jogador vendedor = new Jogador(
                "Vendedor", "Personagem 1", new BigDecimal("500")
        );

        Jogador comprador = new Jogador(
                "Comprador", "Personagem 2", new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("500"),
                new BigDecimal("100"),
                true
        );

        propriedade.comprar(vendedor);

        boolean resultado = servico.negociar(
                vendedor,
                comprador,
                propriedade,
                new BigDecimal("300"),
                true,
                false
        );

        assertFalse(resultado);
        assertSame(vendedor, propriedade.getProprietario());
        assertEquals(0, comprador.getSaldo().compareTo(
                new BigDecimal("1000")
        ));
    }

    @Test
    void naoDeveNegociarPropriedadeDeOutroJogador() {
        Jogador vendedor = new Jogador(
                "Vendedor", "Personagem 1", new BigDecimal("500")
        );

        Jogador comprador = new Jogador(
                "Comprador", "Personagem 2", new BigDecimal("1000")
        );

        Jogador outroProprietario = new Jogador(
                "Outro", "Personagem 3", new BigDecimal("500")
        );

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("500"),
                new BigDecimal("100"),
                true
        );

        propriedade.comprar(outroProprietario);

        boolean resultado = servico.negociar(
                vendedor,
                comprador,
                propriedade,
                new BigDecimal("300"),
                true,
                true
        );

        assertFalse(resultado);
        assertSame(outroProprietario, propriedade.getProprietario());
        assertEquals(0, comprador.getSaldo().compareTo(
                new BigDecimal("1000")
        ));
    }

    @Test
    void naoDeveNegociarQuandoCompradorNaoTemSaldoSuficiente() {
        Jogador vendedor = new Jogador(
                "Vendedor", "Personagem 1", new BigDecimal("500")
        );

        Jogador comprador = new Jogador(
                "Comprador", "Personagem 2", new BigDecimal("100")
        );

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("500"),
                new BigDecimal("100"),
                true
        );

        propriedade.comprar(vendedor);

        boolean resultado = servico.negociar(
                vendedor,
                comprador,
                propriedade,
                new BigDecimal("300"),
                true,
                true
        );

        assertFalse(resultado);
        assertSame(vendedor, propriedade.getProprietario());

        assertEquals(
                0,
                comprador.getSaldo().compareTo(new BigDecimal("100"))
        );
    }

    @Test
    void naoDevePermitirNegociacaoComJogadorFalido() {
        Jogador vendedor = new Jogador(
                "Vendedor", "Personagem 1", new BigDecimal("500")
        );

        Jogador comprador = new Jogador(
                "Comprador", "Personagem 2", new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("500"),
                new BigDecimal("100"),
                true
        );

        propriedade.comprar(vendedor);
        comprador.marcarComoFalido();

        boolean resultado = servico.negociar(
                vendedor,
                comprador,
                propriedade,
                new BigDecimal("300"),
                true,
                true
        );

        assertFalse(resultado);
        assertSame(vendedor, propriedade.getProprietario());
    }

    @Test
    void naoDevePermitirNegociacaoConsigoMesmo() {
        Jogador jogador = new Jogador(
                "Jogador", "Personagem 1", new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Rua Central",
                new BigDecimal("500"),
                new BigDecimal("100"),
                true
        );

        propriedade.comprar(jogador);

        boolean resultado = servico.negociar(
                jogador,
                jogador,
                propriedade,
                new BigDecimal("300"),
                true,
                true
        );

        assertFalse(resultado);
        assertSame(jogador, propriedade.getProprietario());
    }
}