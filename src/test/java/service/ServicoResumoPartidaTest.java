package service;

import br.com.fortunaboard.model.*;
import br.com.fortunaboard.model.enums.EstadoPartida;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.service.ServicoResumoPartida;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServicoResumoPartidaTest {

    private Partida criarPartida() {
        Tabuleiro tabuleiro = new Tabuleiro(List.of(
                new Casa(0, "Início", TipoCasa.INICIO, null),
                new Casa(1, "Descanso", TipoCasa.DESCANSO, null)
        ));

        Jogador jogador1 = new Jogador(
                "Ana", "Personagem 1", new BigDecimal("1500")
        );

        Jogador jogador2 = new Jogador(
                "Carlos", "Personagem 2", new BigDecimal("1200")
        );

        return new Partida(tabuleiro, List.of(jogador1, jogador2));
    }

    @Test
    void deveGerarResumoDePartidaEncerrada() {
        Partida partida = criarPartida();
        partida.iniciarPartida();
        partida.encerrarPartida();

        ServicoResumoPartida servico = new ServicoResumoPartida();

        ResumoPartida resumo = servico.gerarResumo(partida);

        assertEquals(EstadoPartida.ENCERRADA, resumo.estado());
        assertNull(resumo.nomeVencedor());
        assertEquals(2, resumo.jogadores().size());

        assertEquals("Ana", resumo.jogadores().get(0).nome());
        assertEquals("Personagem 1", resumo.jogadores().get(0).personagem());
        assertEquals(new BigDecimal("1500"), resumo.jogadores().get(0).saldoFinal());
        assertEquals(0, resumo.jogadores().get(0).posicaoFinal());
        assertFalse(resumo.jogadores().get(0).falido());
    }

    @Test
    void deveIdentificarVencedorDaPartida() {
        Partida partida = criarPartida();

        partida.iniciarPartida();
        partida.getJogadores().get(1).marcarComoFalido();
        partida.avancarTurno();

        ServicoResumoPartida servico = new ServicoResumoPartida();

        ResumoPartida resumo = servico.gerarResumo(partida);

        assertEquals(EstadoPartida.ENCERRADA, resumo.estado());
        assertEquals("Ana", resumo.nomeVencedor());
    }

    @Test
    void naoDeveGerarResumoDePartidaNaoEncerrada() {
        Partida partida = criarPartida();

        ServicoResumoPartida servico = new ServicoResumoPartida();

        assertThrows(
                IllegalStateException.class,
                () -> servico.gerarResumo(partida)
        );
    }

    @Test
    void naoDeveGerarResumoComPartidaNula() {
        ServicoResumoPartida servico = new ServicoResumoPartida();

        assertThrows(
                IllegalArgumentException.class,
                () -> servico.gerarResumo(null)
        );
    }

    @Test
    void naoDevePermitirAlterarListaDeJogadoresDoResumo() {
        Partida partida = criarPartida();
        partida.iniciarPartida();
        partida.encerrarPartida();

        ServicoResumoPartida servico = new ServicoResumoPartida();

        ResumoPartida resumo = servico.gerarResumo(partida);

        assertThrows(
                UnsupportedOperationException.class,
                () -> resumo.jogadores().clear()
        );
    }
}