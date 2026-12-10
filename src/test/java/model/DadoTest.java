package model;

import br.com.fortunaboard.model.Dado;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DadoTest {

    @Test
    void deveRetornarResultadoEntreUmESeis() {
        Dado dado = new Dado();

        for (int i = 0; i < 100; i++) {
            int resultado = dado.lancar();

            assertTrue(resultado >= 1 && resultado <= 6);
        }
    }
}