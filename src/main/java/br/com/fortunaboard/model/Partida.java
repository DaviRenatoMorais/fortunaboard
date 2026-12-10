package br.com.fortunaboard.model;

import br.com.fortunaboard.model.enums.EstadoPartida;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/* A classe Partida controla a ordem dos turnos, mas não movimenta peças, não cobra aluguéis
 e não realiza compras. Essas operações serão coordenadas por serviços e comportamentos específicos.

- GRASP Controller: Partida coordena as operações gerais do jogo.
- GRASP High Cohesion: concentra as responsabilidades relacionadas ao ciclo da partida.
- SOLID SRP: não ficará responsável pelas regras financeiras ou pela execução dos efeitos das casas.
- SOLID DIP: utilização de abstrações para desacoplar a coordenação dos comportamentos concretos.
 */

/**
 * Representa e controla uma partida do FortunaBoard.
 */
public class Partida {

    private final Tabuleiro tabuleiro;
    private final List<Jogador> jogadores;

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

        this.estado = EstadoPartida.AGUARDANDO_JOGADORES;
        this.indiceJogadorAtual = 0;
    }

    /**
     * Inicia a partida.
     */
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

    /**
     * Retorna o jogador responsável pelo turno atual.
     */
    public Jogador getJogadorAtual() {
        verificarPartidaEmAndamento();
        return jogadores.get(indiceJogadorAtual);
    }

    /**
     * Avança para o próximo jogador não falido.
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

        int proximaPosicao = (indiceJogadorAtual + 1) % jogadores.size();

        indiceJogadorAtual = encontrarProximoJogador(proximaPosicao);
    }

    /**
     * Localiza o próximo jogador que não esteja falido.
     */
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

    /**
     * Encerra manualmente a partida.
     */
    public void encerrarPartida() {
        verificarPartidaEmAndamento();
        estado = EstadoPartida.ENCERRADA;
    }

    /**
     * Retorna o vencedor caso exista apenas um jogador não falido.
     */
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
}