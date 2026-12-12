package br.com.fortunaboard.model;

import br.com.fortunaboard.strategy.ResultadoAcaoCasa;

import java.util.Objects;

// Esse objeto reúne as informações relevantes de uma movimentação,
// facilitando o trabalho de outras classes.

public record ResultadoMovimentacao(
        ResultadoLancamento lancamento,
        int voltasCompletadas,
        Casa casaDestino,
        ResultadoAcaoCasa resultadoAcaoDestino
) {

    public ResultadoMovimentacao {
        Objects.requireNonNull(lancamento);
        Objects.requireNonNull(casaDestino);
        Objects.requireNonNull(resultadoAcaoDestino);

        if (voltasCompletadas < 0) {
            throw new IllegalArgumentException(
                    "O número de voltas não pode ser negativo."
            );
        }
    }

    public int getCasasPercorridas() {
        return lancamento.getTotal();
    }
}