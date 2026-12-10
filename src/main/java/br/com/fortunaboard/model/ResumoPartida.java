package br.com.fortunaboard.model;

import br.com.fortunaboard.model.enums.EstadoPartida;

import java.util.List;

public record ResumoPartida(
        EstadoPartida estado,
        String nomeVencedor,
        List<ResumoJogador> jogadores
) {
    public ResumoPartida {
        jogadores = List.copyOf(jogadores);
    }
}