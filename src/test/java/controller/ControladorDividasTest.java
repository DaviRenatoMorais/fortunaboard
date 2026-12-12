package controller;

import br.com.fortunaboard.controller.ControladorPartida;
import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Dado;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;
import br.com.fortunaboard.model.Tabuleiro;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.model.enums.TipoDivida;
import br.com.fortunaboard.service.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ControladorDividasTest {

    // Cria um controlador conectado ao registro de dívidas informado.
    private ControladorPartida criarControlador(RegistroDividas registro) {

        Casa inicio = new Casa(
                0,
                "Início",
                TipoCasa.INICIO,
                null
        );

        Casa descanso = new Casa(
                1,
                "Descanso",
                TipoCasa.DESCANSO,
                null
        );

        Tabuleiro tabuleiro = new Tabuleiro(
                List.of(inicio, descanso)
        );

        LancadorDados lancadorDados = new LancadorDados(
                new Dado(),
                new Dado()
        );

        ExecutorAcaoCasa executor = new ExecutorAcaoCasa(Map.of());

        ServicoMovimentacao servicoMovimentacao = new ServicoMovimentacao(
                tabuleiro,
                lancadorDados,
                executor,
                registro
        );

        return new ControladorPartida(
                servicoMovimentacao,
                new ServicoCompraPropriedade(),
                new ServicoResolucaoDivida(),
                new ServicoNegociacao(),
                new ServicoFalencia(),
                new ServicoResumoPartida()
        );
    }

    @Test
    void deveConsultarDividasPendentes() {

        Jogador devedor = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("100")
        );

        RegistroDividas registro = new RegistroDividas();

        Divida divida = new Divida(
                devedor,
                null,
                new BigDecimal("200"),
                TipoDivida.IMPOSTO
        );

        registro.registrar(divida);

        ControladorPartida controlador = criarControlador(registro);

        List<Divida> dividas = controlador.consultarDividasPendentes();

        assertEquals(1, dividas.size());
        assertEquals(divida, dividas.get(0));
    }

    @Test
    void naoDeveQuitarDividaQuandoSaldoForInsuficiente() {

        Jogador devedor = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("100")
        );

        RegistroDividas registro = new RegistroDividas();

        Divida divida = new Divida(
                devedor,
                null,
                new BigDecimal("200"),
                TipoDivida.IMPOSTO
        );

        registro.registrar(divida);

        ControladorPartida controlador = criarControlador(registro);

        boolean resultado = controlador.tentarResolverDivida(divida);

        assertFalse(resultado);
        assertFalse(divida.isQuitada());
        assertTrue(controlador.consultarDividasPendentes().contains(divida));

        assertEquals(
                0,
                new BigDecimal("100").compareTo(devedor.getSaldo())
        );
    }

    @Test
    void deveQuitarDividaETransferirValorAoCredor() {

        Jogador devedor = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("400")
        );

        Jogador credor = new Jogador(
                "Credor",
                "Personagem 2",
                new BigDecimal("500")
        );

        RegistroDividas registro = new RegistroDividas();

        Divida divida = new Divida(
                devedor,
                credor,
                new BigDecimal("200"),
                TipoDivida.ALUGUEL
        );

        registro.registrar(divida);

        ControladorPartida controlador = criarControlador(registro);

        boolean resultado = controlador.tentarResolverDivida(divida);

        assertTrue(resultado);
        assertTrue(divida.isQuitada());
        assertTrue(controlador.consultarDividasPendentes().isEmpty());

        assertEquals(
                0,
                new BigDecimal("200").compareTo(devedor.getSaldo())
        );

        assertEquals(
                0,
                new BigDecimal("700").compareTo(credor.getSaldo())
        );
    }

    @Test
    void deveResolverTodasAsDividasQuandoHouverSaldoSuficiente() {

        Jogador devedor = new Jogador(
                "Devedor",
                "Personagem 1",
                new BigDecimal("500")
        );

        RegistroDividas registro = new RegistroDividas();

        Divida primeiraDivida = new Divida(
                devedor,
                null,
                new BigDecimal("100"),
                TipoDivida.IMPOSTO
        );

        Divida segundaDivida = new Divida(
                devedor,
                null,
                new BigDecimal("150"),
                TipoDivida.CARTA
        );

        Divida terceiraDivida = new Divida(
                devedor,
                null,
                new BigDecimal("200"),
                TipoDivida.IMPOSTO
        );

        registro.registrar(primeiraDivida);
        registro.registrar(segundaDivida);
        registro.registrar(terceiraDivida);

        ControladorPartida controlador = criarControlador(registro);

        int quantidadeQuitada =
                controlador.tentarResolverDividasPendentes();

        assertEquals(3, quantidadeQuitada);

        assertTrue(primeiraDivida.isQuitada());
        assertTrue(segundaDivida.isQuitada());
        assertTrue(terceiraDivida.isQuitada());

        assertTrue(controlador.consultarDividasPendentes().isEmpty());

        assertEquals(
                0,
                new BigDecimal("50").compareTo(devedor.getSaldo())
        );
    }
}