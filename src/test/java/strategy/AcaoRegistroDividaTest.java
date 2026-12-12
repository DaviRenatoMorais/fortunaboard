
package strategy;

import br.com.fortunaboard.model.*;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.model.enums.TipoDivida;

import br.com.fortunaboard.strategy.AcaoImposto;
import br.com.fortunaboard.strategy.AcaoPropriedade;
import br.com.fortunaboard.strategy.ContextoAcaoCasa;
import br.com.fortunaboard.strategy.ResultadoAcaoCasa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AcaoRegistroDividaTest {

    @Test
    void deveRegistrarDividaQuandoJogadorNaoPagarImposto() {

        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem",
                new BigDecimal("100")
        );

        Casa casa = new Casa(
                1,
                "Imposto",
                TipoCasa.IMPOSTO,
                null
        );

        RegistroDividas registro = new RegistroDividas();

        ContextoAcaoCasa contexto = new ContextoAcaoCasa(
                jogador,
                casa,
                false,
                registro
        );

        AcaoImposto acao = new AcaoImposto(
                new BigDecimal("300")
        );

        ResultadoAcaoCasa resultado = acao.executar(contexto);

        assertEquals(
                ResultadoAcaoCasa.PAGAMENTO_PENDENTE,
                resultado
        );

        assertEquals(1, registro.getDividasPendentes().size());

        Divida divida = registro.getDividasPendentes().get(0);

        assertSame(jogador, divida.getDevedor());
        assertNull(divida.getCredor());
        assertEquals(TipoDivida.IMPOSTO, divida.getTipo());

        assertEquals(
                0,
                new BigDecimal("300").compareTo(divida.getValor())
        );

        assertEquals(
                0,
                new BigDecimal("100").compareTo(jogador.getSaldo())
        );
    }

    @Test
    void naoDeveRegistrarDividaQuandoImpostoForPago() {

        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem",
                new BigDecimal("500")
        );

        Casa casa = new Casa(
                1,
                "Imposto",
                TipoCasa.IMPOSTO,
                null
        );

        RegistroDividas registro = new RegistroDividas();

        ContextoAcaoCasa contexto = new ContextoAcaoCasa(
                jogador,
                casa,
                false,
                registro
        );

        AcaoImposto acao = new AcaoImposto(
                new BigDecimal("300")
        );

        ResultadoAcaoCasa resultado = acao.executar(contexto);

        assertEquals(ResultadoAcaoCasa.EXECUTADA, resultado);
        assertFalse(registro.possuiDividasPendentes());

        assertEquals(
                0,
                new BigDecimal("200").compareTo(jogador.getSaldo())
        );
    }

    @Test
    void deveRegistrarDividaQuandoJogadorNaoPagarAluguel() {

        Jogador proprietario = new Jogador(
                "Proprietário",
                "Personagem 1",
                new BigDecimal("500")
        );

        Jogador visitante = new Jogador(
                "Visitante",
                "Personagem 2",
                new BigDecimal("100")
        );

        Propriedade propriedade = new Propriedade(
                "Terreno",
                new BigDecimal("300"),
                new BigDecimal("200"),
                true
        );

        assertTrue(propriedade.comprar(proprietario));

        Casa casa = new Casa(
                1,
                "Terreno",
                TipoCasa.PROPRIEDADE,
                propriedade
        );

        RegistroDividas registro = new RegistroDividas();

        ContextoAcaoCasa contexto = new ContextoAcaoCasa(
                visitante,
                casa,
                false,
                registro
        );

        AcaoPropriedade acao = new AcaoPropriedade();

        ResultadoAcaoCasa resultado = acao.executar(contexto);

        assertEquals(
                ResultadoAcaoCasa.PAGAMENTO_PENDENTE,
                resultado
        );

        assertEquals(1, registro.getDividasPendentes().size());

        Divida divida = registro.getDividasPendentes().get(0);

        assertSame(visitante, divida.getDevedor());
        assertSame(proprietario, divida.getCredor());
        assertEquals(TipoDivida.ALUGUEL, divida.getTipo());

        assertEquals(
                0,
                new BigDecimal("200").compareTo(divida.getValor())
        );

        assertEquals(
                0,
                new BigDecimal("100").compareTo(visitante.getSaldo())
        );
    }

    @Test
    void naoDeveRegistrarDividaQuandoAluguelForPago() {

        Jogador proprietario = new Jogador(
                "Proprietário",
                "Personagem 1",
                new BigDecimal("500")
        );

        Jogador visitante = new Jogador(
                "Visitante",
                "Personagem 2",
                new BigDecimal("400")
        );

        Propriedade propriedade = new Propriedade(
                "Terreno",
                new BigDecimal("300"),
                new BigDecimal("200"),
                true
        );

        assertTrue(propriedade.comprar(proprietario));

        Casa casa = new Casa(
                1,
                "Terreno",
                TipoCasa.PROPRIEDADE,
                propriedade
        );

        RegistroDividas registro = new RegistroDividas();

        ContextoAcaoCasa contexto = new ContextoAcaoCasa(
                visitante,
                casa,
                false,
                registro
        );

        AcaoPropriedade acao = new AcaoPropriedade();

        ResultadoAcaoCasa resultado = acao.executar(contexto);

        assertEquals(ResultadoAcaoCasa.EXECUTADA, resultado);
        assertFalse(registro.possuiDividasPendentes());

        assertEquals(
                0,
                new BigDecimal("200").compareTo(visitante.getSaldo())
        );

        assertEquals(
                0,
                new BigDecimal("400").compareTo(proprietario.getSaldo())
        );
    }
}