package model;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Partida;
import br.com.fortunaboard.model.Tabuleiro;
import br.com.fortunaboard.model.enums.EstadoPartida;
import br.com.fortunaboard.model.enums.TipoCasa;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    private Jogador criarJogador(String nome) {
        return new Jogador(
                nome,
                "Carro",
                new BigDecimal("1500.00")
        );
    }

    private Tabuleiro criarTabuleiro() {
        List<Casa> casas = List.of(
                new Casa(0, "Início", TipoCasa.INICIO, null),
                new Casa(1, "Descanso", TipoCasa.DESCANSO, null),
                new Casa(2, "Imposto", TipoCasa.IMPOSTO, null)
        );

        return new Tabuleiro(casas);
    }

    private Partida criarPartida() {
        return new Partida(
                criarTabuleiro(),
                List.of(
                        criarJogador("Davi"),
                        criarJogador("Carlos"),
                        criarJogador("Pedro")
                )
        );
    }

    @Test
    void deveCriarPartidaAguardandoJogadores() {
        Partida partida = criarPartida();

        assertEquals(
                EstadoPartida.AGUARDANDO_JOGADORES,
                partida.getEstado()
        );

        assertEquals(3, partida.getJogadores().size());
    }

    @Test
    void naoDeveCriarPartidaComMenosDeDoisJogadores() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Partida(
                        criarTabuleiro(),
                        List.of(criarJogador("Davi"))
                )
        );
    }

    @Test
    void deveIniciarPartida() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        assertEquals(
                EstadoPartida.EM_ANDAMENTO,
                partida.getEstado()
        );
    }

    @Test
    void primeiroJogadorDeveIniciarAPartida() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        assertEquals("Davi", partida.getJogadorAtual().getNome());
    }

    @Test
    void deveAvancarParaProximoJogador() {
        Partida partida = criarPartida();

        partida.iniciarPartida();
        partida.avancarTurno();

        assertEquals("Carlos", partida.getJogadorAtual().getNome());
    }

    @Test
    void deveRetornarAoPrimeiroJogadorAposUltimoTurno() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        partida.avancarTurno(); // Carlos
        partida.avancarTurno(); // Pedro
        partida.avancarTurno(); // Davi

        assertEquals("Davi", partida.getJogadorAtual().getNome());
    }

    @Test
    void devePularJogadorFalido() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        partida.avancarTurno(); // Carlos

        partida.getJogadores().get(2).marcarComoFalido();

        partida.avancarTurno();

        assertEquals("Davi", partida.getJogadorAtual().getNome());
    }

    @Test
    void deveEncerrarPartidaQuandoRestarApenasUmJogador() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        partida.getJogadores().get(1).marcarComoFalido();
        partida.getJogadores().get(2).marcarComoFalido();

        partida.avancarTurno();

        assertEquals(
                EstadoPartida.ENCERRADA,
                partida.getEstado()
        );

        assertEquals("Davi", partida.getVencedor().getNome());
    }

    @Test
    void devePermitirEncerramentoManual() {
        Partida partida = criarPartida();

        partida.iniciarPartida();
        partida.encerrarPartida();

        assertEquals(
                EstadoPartida.ENCERRADA,
                partida.getEstado()
        );
    }

    @Test
    void naoDevePermitirAvancarTurnoAntesDoInicio() {
        Partida partida = criarPartida();

        assertThrows(
                IllegalStateException.class,
                partida::avancarTurno
        );
    }

    @Test
    void naoDevePermitirIniciarPartidaDuasVezes() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        assertThrows(
                IllegalStateException.class,
                partida::iniciarPartida
        );
    }

    @Test
    void naoDeveRetornarVencedorAntesDoEncerramento() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        assertNull(partida.getVencedor());
    }


    @Test
    void naoDeveIniciarPartidaComApenasUmJogadorSolvente() {
        Partida partida = criarPartida();

        partida.getJogadores().get(1).marcarComoFalido();
        partida.getJogadores().get(2).marcarComoFalido();

        assertThrows(
                IllegalStateException.class,
                partida::iniciarPartida
        );
    }

    @Test
    void naoDeveIniciarPartidaQuandoTodosOsJogadoresEstaoFalidos() {
        Partida partida = criarPartida();

        partida.getJogadores().forEach(Jogador::marcarComoFalido);

        assertThrows(
                IllegalStateException.class,
                partida::iniciarPartida
        );
    }


    @Test
    void deveEncerrarPartidaSemVencedorQuandoTodosOsJogadoresFalirem() {
        Partida partida = criarPartida();

        partida.iniciarPartida();

        partida.getJogadores().forEach(Jogador::marcarComoFalido);

        partida.avancarTurno();

        assertEquals(
                EstadoPartida.ENCERRADA,
                partida.getEstado()
        );

        assertNull(partida.getVencedor());
    }
}