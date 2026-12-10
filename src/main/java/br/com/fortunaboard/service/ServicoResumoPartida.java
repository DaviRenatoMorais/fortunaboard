package br.com.fortunaboard.service;

import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Partida;
import br.com.fortunaboard.model.ResumoJogador;
import br.com.fortunaboard.model.ResumoPartida;
import br.com.fortunaboard.model.enums.EstadoPartida;

import java.util.List;

public class ServicoResumoPartida {

    public ResumoPartida gerarResumo(Partida partida) {

        if (partida == null) {
            throw new IllegalArgumentException("A partida não pode ser nula.");
        }

        if (partida.getEstado() != EstadoPartida.ENCERRADA) {
            throw new IllegalStateException(
                    "O resumo só pode ser gerado após o encerramento da partida."
            );
        }

        String nomeVencedor = partida.getVencedor() != null
                ? partida.getVencedor().getNome()
                : null;

        List<ResumoJogador> jogadores = partida.getJogadores()
                .stream()
                .map(this::criarResumoJogador)
                .toList();

        return new ResumoPartida(
                partida.getEstado(),
                nomeVencedor,
                jogadores
        );
    }

    private ResumoJogador criarResumoJogador(Jogador jogador) {
        return new ResumoJogador(
                jogador.getNome(),
                jogador.getPersonagem(),
                jogador.getSaldo(),
                jogador.getPosicao(),
                jogador.isFalido()
        );
    }
}