package service;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.service.ExecutorAcaoCasa;
import br.com.fortunaboard.strategy.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExecutorAcaoCasaTest {

    @Test
    void deveExecutarEstrategiaCorrespondenteAoTipoDaCasa() {

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        Casa casa = new Casa(
                1, "Imposto", TipoCasa.IMPOSTO, null
        );

        Map<TipoCasa, AcaoCasa> estrategias = Map.of(
                TipoCasa.IMPOSTO,
                new AcaoImposto(new BigDecimal("200")),

                TipoCasa.DESCANSO,
                new AcaoDescanso()
        );

        ExecutorAcaoCasa executor =
                new ExecutorAcaoCasa(estrategias);

        ResultadoAcaoCasa resultado = executor.executar(
                new ContextoAcaoCasa(jogador, casa, false)
        );

        assertEquals(ResultadoAcaoCasa.EXECUTADA, resultado);
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("800")
        ));
    }

    @Test
    void deveInformarQuandoNaoExisteEstrategiaConfigurada() {

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        Casa casa = new Casa(
                1, "Prisão", TipoCasa.PRISAO, null
        );

        ExecutorAcaoCasa executor =
                new ExecutorAcaoCasa(Map.of());

        assertThrows(IllegalStateException.class, () ->
                executor.executar(
                        new ContextoAcaoCasa(jogador, casa, false)
                )
        );
    }
}