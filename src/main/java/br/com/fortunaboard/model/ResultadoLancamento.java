package br.com.fortunaboard.model;

// Esse record representa os resultados individuais e a soma dos dados.

public record ResultadoLancamento(
        int primeiroDado,
        int segundoDado
) {

    public ResultadoLancamento {
        if (primeiroDado < 1 || primeiroDado > 6
                || segundoDado < 1 || segundoDado > 6) {
            throw new IllegalArgumentException(
                    "Os resultados dos dados devem estar entre 1 e 6."
            );
        }
    }

    public int getTotal() {
        return primeiroDado + segundoDado;
    }
}