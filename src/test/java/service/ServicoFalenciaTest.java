package service;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;
import br.com.fortunaboard.model.enums.TipoDivida;
import br.com.fortunaboard.service.ServicoFalencia;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ServicoFalenciaTest {

    private final ServicoFalencia servico = new ServicoFalencia();

    @Test
    void deveDeclararFalenciaQuandoDividasNaoPuderemSerPagas() {
        Jogador jogador = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("500")
        );

        Jogador credor = new Jogador(
                "Credor",
                "Personagem 2",
                new BigDecimal("1000")
        );

        RegistroDividas registro = new RegistroDividas();

        registro.registrar(new Divida(
                jogador,
                credor,
                new BigDecimal("800"),
                TipoDivida.ALUGUEL
        ));

        boolean resultado = servico.avaliarFalencia(
                jogador,
                registro,
                true
        );

        assertTrue(resultado);
        assertTrue(jogador.isFalido());
    }

    @Test
    void naoDeveDeclararFalenciaQuandoNegociacoesNaoForemEsgotadas() {
        Jogador jogador = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("500")
        );

        Jogador credor = new Jogador(
                "Credor",
                "Personagem 2",
                new BigDecimal("1000")
        );

        RegistroDividas registro = new RegistroDividas();

        registro.registrar(new Divida(
                jogador,
                credor,
                new BigDecimal("800"),
                TipoDivida.ALUGUEL
        ));

        boolean resultado = servico.avaliarFalencia(
                jogador,
                registro,
                false
        );

        assertFalse(resultado);
        assertFalse(jogador.isFalido());
    }

    @Test
    void naoDeveDeclararFalenciaQuandoSaldoForSuficiente() {
        Jogador jogador = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("1000")
        );

        Jogador credor = new Jogador(
                "Credor",
                "Personagem 2",
                new BigDecimal("1000")
        );

        RegistroDividas registro = new RegistroDividas();

        registro.registrar(new Divida(
                jogador,
                credor,
                new BigDecimal("800"),
                TipoDivida.ALUGUEL
        ));

        boolean resultado = servico.avaliarFalencia(
                jogador,
                registro,
                true
        );

        assertFalse(resultado);
        assertFalse(jogador.isFalido());
    }

    @Test
    void naoDeveDeclararFalenciaSemDividasPendentes() {
        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("100")
        );

        RegistroDividas registro = new RegistroDividas();

        boolean resultado = servico.avaliarFalencia(
                jogador,
                registro,
                true
        );

        assertFalse(resultado);
        assertFalse(jogador.isFalido());
    }

    @Test
    void naoDeveConsiderarDividasDeOutroJogador() {
        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("1000")
        );

        Jogador outroDevedor = new Jogador(
                "Outro devedor",
                "Personagem 2",
                new BigDecimal("100")
        );

        Jogador credor = new Jogador(
                "Credor",
                "Personagem 3",
                new BigDecimal("1000")
        );

        RegistroDividas registro = new RegistroDividas();

        registro.registrar(new Divida(
                outroDevedor,
                credor,
                new BigDecimal("800"),
                TipoDivida.ALUGUEL
        ));

        boolean resultado = servico.avaliarFalencia(
                jogador,
                registro,
                true
        );

        assertFalse(resultado);
        assertFalse(jogador.isFalido());
    }

    @Test
    void naoDeveDeclararFalenciaNovamenteParaJogadorJaFalido() {
        Jogador jogador = new Jogador(
                "Jogador",
                "Personagem 1",
                new BigDecimal("100")
        );

        jogador.marcarComoFalido();

        RegistroDividas registro = new RegistroDividas();

        boolean resultado = servico.avaliarFalencia(
                jogador,
                registro,
                true
        );

        assertFalse(resultado);
        assertTrue(jogador.isFalido());
    }
}