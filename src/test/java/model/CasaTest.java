
package model;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Propriedade;
import br.com.fortunaboard.model.enums.TipoCasa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CasaTest {

    @Test
    void deveCriarCasaDeDescanso() {
        Casa casa = new Casa(
                5,
                "Descanso",
                TipoCasa.DESCANSO,
                null
        );

        assertEquals(5, casa.getPosicao());
        assertEquals("Descanso", casa.getNome());
        assertEquals(TipoCasa.DESCANSO, casa.getTipo());
        assertNull(casa.getPropriedade());
    }

    @Test
    void deveCriarCasaComPropriedade() {
        Propriedade propriedade = new Propriedade(
                "Shopping",
                new BigDecimal("500.00"),
                new BigDecimal("100.00"),
                true
        );

        Casa casa = new Casa(
                10,
                "Shopping",
                TipoCasa.PROPRIEDADE,
                propriedade
        );

        assertEquals(TipoCasa.PROPRIEDADE, casa.getTipo());
        assertEquals(propriedade, casa.getPropriedade());
    }

    @Test
    void naoDeveCriarCasaDePropriedadeSemPropriedade() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Casa(
                        10,
                        "Shopping",
                        TipoCasa.PROPRIEDADE,
                        null
                )
        );
    }

    @Test
    void naoDeveAssociarPropriedadeACasaDeOutroTipo() {
        Propriedade propriedade = new Propriedade(
                "Shopping",
                new BigDecimal("500.00"),
                new BigDecimal("100.00"),
                true
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Casa(
                        5,
                        "Descanso",
                        TipoCasa.DESCANSO,
                        propriedade
                )
        );
    }

    @Test
    void naoDeveAceitarPosicaoNegativa() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Casa(
                        -1,
                        "Descanso",
                        TipoCasa.DESCANSO,
                        null
                )
        );
    }
}