package strategy;

import br.com.fortunaboard.model.CartaSorteOuReves;
import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Propriedade;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.strategy.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AcoesCasaTest {

    private Jogador criarJogador() {
        return new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );
    }

    @Test
    void deveCobrarImposto() {
        Jogador jogador = criarJogador();

        Casa casa = new Casa(1, "Imposto", TipoCasa.IMPOSTO, null);

        AcaoCasa acao = new AcaoImposto(new BigDecimal("200"));

        ResultadoAcaoCasa resultado = acao.executar(
                new ContextoAcaoCasa(jogador, casa, false)
        );

        assertEquals(ResultadoAcaoCasa.EXECUTADA, resultado);
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("800")
        ));
    }

    @Test
    void deveIdentificarImpostoSemSaldoSuficiente() {
        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("100")
        );

        Casa casa = new Casa(1, "Imposto", TipoCasa.IMPOSTO, null);

        AcaoCasa acao = new AcaoImposto(new BigDecimal("200"));

        ResultadoAcaoCasa resultado = acao.executar(
                new ContextoAcaoCasa(jogador, casa, false)
        );

        assertEquals(ResultadoAcaoCasa.PAGAMENTO_PENDENTE, resultado);
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("100")
        ));
    }

    @Test
    void deveConcederRecompensaAoCompletarVolta() {
        Jogador jogador = criarJogador();

        Casa casa = new Casa(0, "Início", TipoCasa.INICIO, null);

        AcaoCasa acao = new AcaoInicio(new BigDecimal("200"));

        acao.executar(new ContextoAcaoCasa(jogador, casa, true));

        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1200")
        ));
    }

    @Test
    void naoDeveConcederRecompensaSemCompletarVolta() {
        Jogador jogador = criarJogador();

        Casa casa = new Casa(0, "Início", TipoCasa.INICIO, null);

        AcaoCasa acao = new AcaoInicio(new BigDecimal("200"));

        acao.executar(new ContextoAcaoCasa(jogador, casa, false));

        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1000")
        ));
    }

    @Test
    void deveExecutarCasaDeDescanso() {
        Jogador jogador = criarJogador();

        Casa casa = new Casa(1, "Descanso", TipoCasa.DESCANSO, null);

        AcaoCasa acao = new AcaoDescanso();

        ResultadoAcaoCasa resultado = acao.executar(
                new ContextoAcaoCasa(jogador, casa, false)
        );

        assertEquals(ResultadoAcaoCasa.EXECUTADA, resultado);
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1000")
        ));
    }

    @Test
    void deveIndicarPropriedadeDisponivelParaCompra() {
        Jogador jogador = criarJogador();

        Propriedade propriedade = new Propriedade(
                "Terreno", new BigDecimal("300"),
                new BigDecimal("50"), false
        );

        Casa casa = new Casa(
                1, "Terreno", TipoCasa.PROPRIEDADE, propriedade
        );

        AcaoCasa acao = new AcaoPropriedade();

        ResultadoAcaoCasa resultado = acao.executar(
                new ContextoAcaoCasa(jogador, casa, false)
        );

        assertEquals(ResultadoAcaoCasa.COMPRA_DISPONIVEL, resultado);
        assertTrue(propriedade.estaDisponivel());
    }

    @Test
    void deveCobrarAluguelDeOutroJogador() {
        Jogador proprietario = criarJogador();

        Jogador visitante = new Jogador(
                "Maria", "Personagem 2", new BigDecimal("1000")
        );

        Propriedade propriedade = new Propriedade(
                "Terreno", new BigDecimal("300"),
                new BigDecimal("50"), false
        );

        propriedade.comprar(proprietario);

        Casa casa = new Casa(
                1, "Terreno", TipoCasa.PROPRIEDADE, propriedade
        );

        AcaoCasa acao = new AcaoPropriedade();

        ResultadoAcaoCasa resultado = acao.executar(
                new ContextoAcaoCasa(visitante, casa, false)
        );

        assertEquals(ResultadoAcaoCasa.EXECUTADA, resultado);

        assertEquals(0, visitante.getSaldo().compareTo(
                new BigDecimal("950")
        ));

        assertEquals(0, proprietario.getSaldo().compareTo(
                new BigDecimal("750")
        ));
    }

    @Test
    void deveAplicarCartaSorteOuReves() {
        Jogador jogador = criarJogador();

        Casa casa = new Casa(
                1, "Sorte ou Revés", TipoCasa.SORTE_OU_REVES, null
        );

        CartaSorteOuReves carta = new CartaSorteOuReves(
                "Você recebeu um prêmio!",
                new ReceberDinheiro(new BigDecimal("100"))
        );

        AcaoCasa acao = new AcaoSorteOuReves(() -> carta);

        ResultadoAcaoCasa resultado = acao.executar(
                new ContextoAcaoCasa(jogador, casa, false)
        );

        assertEquals(ResultadoAcaoCasa.EXECUTADA, resultado);
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1100")
        ));
    }
}