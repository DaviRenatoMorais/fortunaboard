package factory;

import br.com.fortunaboard.factory.FabricaCarta;
import br.com.fortunaboard.factory.FabricaCartaPenalidade;
import br.com.fortunaboard.factory.FabricaCartaPremio;
import br.com.fortunaboard.model.CartaSorteOuReves;
import br.com.fortunaboard.model.Jogador;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FabricaCartaTest {

    @Test
    void deveCriarCartaDePremio() {

        FabricaCarta fabrica = new FabricaCartaPremio(
                new BigDecimal("200")
        );

        CartaSorteOuReves carta = fabrica.criarCarta();

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        carta.aplicar(jogador);

        assertEquals(
                0,
                jogador.getSaldo().compareTo(new BigDecimal("1200"))
        );
    }

    @Test
    void deveCriarCartaDePenalidade() {

        FabricaCarta fabrica = new FabricaCartaPenalidade(
                new BigDecimal("300")
        );

        CartaSorteOuReves carta = fabrica.criarCarta();

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        carta.aplicar(jogador);

        assertEquals(
                0,
                jogador.getSaldo().compareTo(new BigDecimal("700"))
        );
    }

    @Test
    void deveCriarCartasDiferentesUsandoMesmaReferenciaAbstrata() {

        FabricaCarta fabricaPremio =
                new FabricaCartaPremio(new BigDecimal("200"));

        FabricaCarta fabricaPenalidade =
                new FabricaCartaPenalidade(new BigDecimal("100"));

        CartaSorteOuReves premio = fabricaPremio.criarCarta();
        CartaSorteOuReves penalidade = fabricaPenalidade.criarCarta();

        assertNotNull(premio);
        assertNotNull(penalidade);

        assertNotEquals(
                premio.getDescricao(),
                penalidade.getDescricao()
        );
    }

    @Test
    void naoDeveCriarFabricaComValorNegativo() {

        assertThrows(IllegalArgumentException.class, () ->
                new FabricaCartaPremio(new BigDecimal("-100"))
        );

        assertThrows(IllegalArgumentException.class, () ->
                new FabricaCartaPenalidade(new BigDecimal("-100"))
        );
    }
}