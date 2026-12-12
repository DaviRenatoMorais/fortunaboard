package br.com.fortunaboard.model;

import br.com.fortunaboard.model.enums.EstadoPartida;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa e controla uma partida do FortunaBoard.
 *
 * GRASP Controller: coordena o ciclo da partida.
 * GRASP High Cohesion: concentra as regras de turnos.
 * SOLID SRP: não executa operações financeiras nem efeitos das casas.
 */
public class Partida {

    private final Tabuleiro tabuleiro;
    private final List<Jogador> jogadores;
    private final List<Jogador> ultimosTurnosPulados;

    private EstadoPartida estado;
    private int indiceJogadorAtual;

    public Partida(Tabuleiro tabuleiro, List<Jogador> jogadores) {

        this.tabuleiro = Objects.requireNonNull(
                tabuleiro,
                "Tabuleiro obrigatório."
        );

        Objects.requireNonNull(jogadores, "Lista de jogadores obrigatória.");

        if (jogadores.size() < 2) {
            throw new IllegalArgumentException(
                    "A partida precisa de pelo menos dois jogadores."
            );
        }

        if (jogadores.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "A lista não pode possuir jogadores nulos."
            );
        }

        if (jogadores.stream().distinct().count() != jogadores.size()) {
            throw new IllegalArgumentException(
                    "Um jogador não pode participar duas vezes."
            );
        }

        this.jogadores = Collections.unmodifiableList(
                new ArrayList<>(jogadores)
        );

        this.ultimosTurnosPulados = new ArrayList<>();
        this.estado = EstadoPartida.AGUARDANDO_JOGADORES;
        this.indiceJogadorAtual = 0;
    }

    public void iniciarPartida() {
        if (estado != EstadoPartida.AGUARDANDO_JOGADORES) {
            throw new IllegalStateException(
                    "A partida não pode ser iniciada neste estado."
            );
        }

        long jogadoresAtivos = jogadores.stream()
                .filter(j -> !j.isFalido())
                .count();

        if (jogadoresAtivos < 2) {
            throw new IllegalStateException(
                    "A partida precisa de pelo menos dois jogadores disponíveis."
            );
        }

        estado = EstadoPartida.EM_ANDAMENTO;
        indiceJogadorAtual = encontrarProximoJogador(0);
    }

    public Jogador getJogadorAtual() {
        verificarPartidaEmAndamento();
        return jogadores.get(indiceJogadorAtual);
    }

    /**
     * Avança para o próximo jogador não falido.
     * Jogadores presos perdem o turno e são liberados automaticamente.
     */
    public void avancarTurno() {
        verificarPartidaEmAndamento();

        long jogadoresAtivos = jogadores.stream()
                .filter(j -> !j.isFalido())
                .count();

        if (jogadoresAtivos <= 1) {
            estado = EstadoPartida.ENCERRADA;
            return;
        }

        ultimosTurnosPulados.clear();

        int proximaPosicao = (indiceJogadorAtual + 1) % jogadores.size();
        indiceJogadorAtual = encontrarProximoJogador(proximaPosicao);

        /*
         * Cada jogador preso perde uma vez seu próximo turno.
         * O limite evita um ciclo infinito caso vários jogadores
         * estejam presos simultaneamente.
         */
        for (int i = 0; i < jogadores.size(); i++) {

            Jogador proximoJogador = jogadores.get(indiceJogadorAtual);

            if (!proximoJogador.isPreso()) {
                break;
            }

            ultimosTurnosPulados.add(proximoJogador);
            proximoJogador.cumprirTurnoDePrisao();

            proximaPosicao = (indiceJogadorAtual + 1) % jogadores.size();
            indiceJogadorAtual = encontrarProximoJogador(proximaPosicao);
        }
    }

    private int encontrarProximoJogador(int indiceInicial) {
        for (int i = 0; i < jogadores.size(); i++) {
            int indice = (indiceInicial + i) % jogadores.size();

            if (!jogadores.get(indice).isFalido()) {
                return indice;
            }
        }

        throw new IllegalStateException(
                "Não existem jogadores disponíveis."
        );
    }

    public void encerrarPartida() {
        verificarPartidaEmAndamento();
        estado = EstadoPartida.ENCERRADA;
    }

    public Jogador getVencedor() {
        if (estado != EstadoPartida.ENCERRADA) {
            return null;
        }

        List<Jogador> jogadoresAtivos = jogadores.stream()
                .filter(j -> !j.isFalido())
                .toList();

        return jogadoresAtivos.size() == 1
                ? jogadoresAtivos.get(0)
                : null;
    }

    private void verificarPartidaEmAndamento() {
        if (estado != EstadoPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                    "A partida não está em andamento."
            );
        }
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public List<Jogador> getJogadores() {
        return jogadores;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    /**
     * Jogadores que tiveram o turno pulado na última mudança de turno.
     */
    public List<Jogador> getUltimosTurnosPulados() {
        return List.copyOf(ultimosTurnosPulados);
    }
}