package model;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Partida;
import br.com.fortunaboard.model.Tabuleiro;
import br.com.fortunaboard.model.enums.TipoCasa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PrisaoTest {

    @Test
    void jogadorDeveSerLiberadoDepoisDeCumprirUmTurnoDePrisao() {
        Jogador jogador = new Jogador(
                "Jogador 1", "Personagem 1", new BigDecimal("1500")
        );

        jogador.prender();

        assertTrue(jogador.isPreso());
        assertEquals(1, jogador.getTurnosDePrisao());

        jogador.cumprirTurnoDePrisao();

        assertFalse(jogador.isPreso());
        assertEquals(0, jogador.getTurnosDePrisao());
    }

    @Test
    void partidaDevePularTurnoDoJogadorPresoELiberaLo() {
        Jogador jogador1 = new Jogador(
                "Jogador 1", "Personagem 1", new BigDecimal("1500")
        );

        Jogador jogador2 = new Jogador(
                "Jogador 2", "Personagem 2", new BigDecimal("1500")
        );

        Tabuleiro tabuleiro = new Tabuleiro(List.of(
                new Casa(0, "Início", TipoCasa.INICIO, null),
                new Casa(1, "Prisão", TipoCasa.PRISAO, null)
        ));

        Partida partida = new Partida(
                tabuleiro,
                List.of(jogador1, jogador2)
        );

        partida.iniciarPartida();

        jogador1.prender();

        partida.avancarTurno();

        assertEquals(jogador2, partida.getJogadorAtual());

        partida.avancarTurno();

        assertEquals(jogador2, partida.getJogadorAtual());
        assertFalse(jogador1.isPreso());
        assertTrue(partida.getUltimosTurnosPulados().contains(jogador1));
    }
}