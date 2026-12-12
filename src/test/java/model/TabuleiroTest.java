
package model;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Tabuleiro;
import br.com.fortunaboard.model.enums.TipoCasa;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TabuleiroTest {

    private List<Casa> criarCasas() {
        List<Casa> casas = new ArrayList<>();

        casas.add(new Casa(
                0, "Início", TipoCasa.INICIO, null
        ));

        casas.add(new Casa(
                1, "Descanso", TipoCasa.DESCANSO, null
        ));

        casas.add(new Casa(
                2, "Imposto", TipoCasa.IMPOSTO, null
        ));

        return casas;
    }

    @Test
    void deveCriarTabuleiroComCasas() {
        Tabuleiro tabuleiro = new Tabuleiro(criarCasas());

        assertEquals(3, tabuleiro.getTamanho());
    }

    @Test
    void deveRetornarCasaPelaPosicao() {
        Tabuleiro tabuleiro = new Tabuleiro(criarCasas());

        Casa casa = tabuleiro.getCasa(1);

        assertEquals("Descanso", casa.getNome());
        assertEquals(1, casa.getPosicao());
    }

    @Test
    void naoDeveCriarTabuleiroSemCasas() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Tabuleiro(new ArrayList<>())
        );
    }

    @Test
    void naoDeveAceitarPosicoesForaDoTabuleiro() {
        Tabuleiro tabuleiro = new Tabuleiro(criarCasas());

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> tabuleiro.getCasa(5)
        );

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> tabuleiro.getCasa(-1)
        );
    }

    @Test
    void naoDevePermitirAlteracaoDaListaDeCasas() {
        Tabuleiro tabuleiro = new Tabuleiro(criarCasas());

        assertThrows(
                UnsupportedOperationException.class,
                () -> tabuleiro.getCasas().clear()
        );
    }

    @Test
    void naoDeveAceitarPosicoesNaoSequenciais() {
        List<Casa> casas = new ArrayList<>();

        casas.add(new Casa(
                0, "Início", TipoCasa.INICIO, null
        ));

        casas.add(new Casa(
                5, "Descanso", TipoCasa.DESCANSO, null
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> new Tabuleiro(casas)
        );
    }

    @Test
    void devePreservarTabuleiroQuandoListaOriginalForAlterada() {
        List<Casa> casas = criarCasas();

        Tabuleiro tabuleiro = new Tabuleiro(casas);

        casas.clear();

        assertEquals(3, tabuleiro.getTamanho());
    }
}