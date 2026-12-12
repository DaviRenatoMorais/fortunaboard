package strategy;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;
import br.com.fortunaboard.model.enums.TipoDivida;

import br.com.fortunaboard.strategy.PagarDinheiro;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PagarDinheiroTest {

    @Test
    void deveRegistrarDividaQuandoJogadorNaoPuderPagarCarta() {

        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("100")
        );

        RegistroDividas registro = new RegistroDividas();

        PagarDinheiro efeito = new PagarDinheiro(
                new BigDecimal("200")
        );

        efeito.executar(jogador, registro);

        assertEquals(1, registro.getDividasPendentes().size());

        Divida divida = registro.getDividasPendentes().get(0);

        assertEquals(jogador, divida.getDevedor());
        assertEquals(TipoDivida.CARTA, divida.getTipo());

        assertEquals(
                0,
                new BigDecimal("200").compareTo(divida.getValor())
        );

        assertEquals(
                0,
                new BigDecimal("100").compareTo(jogador.getSaldo())
        );
    }

    @Test
    void naoDeveRegistrarDividaQuandoJogadorPuderPagarCarta() {

        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("500")
        );

        RegistroDividas registro = new RegistroDividas();

        PagarDinheiro efeito = new PagarDinheiro(
                new BigDecimal("200")
        );

        efeito.executar(jogador, registro);

        assertFalse(registro.possuiDividasPendentes());

        assertEquals(
                0,
                new BigDecimal("300").compareTo(jogador.getSaldo())
        );
    }

    @Test
    void devePermitirQuitarDividaOriginadaPorCarta() {

        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("100")
        );

        RegistroDividas registro = new RegistroDividas();

        PagarDinheiro efeito = new PagarDinheiro(
                new BigDecimal("200")
        );

        efeito.executar(jogador, registro);

        // O jogador recebe recursos posteriormente.
        jogador.creditar(new BigDecimal("200"));

        Divida divida = registro.getDividasPendentes().get(0);

        br.com.fortunaboard.service.ServicoResolucaoDivida servico =
                new br.com.fortunaboard.service.ServicoResolucaoDivida();

        boolean quitada = servico.tentarQuitar(divida);

        assertTrue(quitada);
        assertTrue(divida.isQuitada());
        assertFalse(registro.possuiDividasPendentes());

        assertEquals(
                0,
                new BigDecimal("100").compareTo(jogador.getSaldo())
        );
    }

    @Test
    void devePreservarComportamentoOriginalSemRegistroDeDividas() {

        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("300")
        );

        PagarDinheiro efeito = new PagarDinheiro(
                new BigDecimal("100")
        );

        // Utiliza o método original da interface.
        efeito.executar(jogador);

        assertEquals(
                0,
                new BigDecimal("200").compareTo(jogador.getSaldo())
        );
    }
}