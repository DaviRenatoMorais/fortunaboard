package br.com.fortunaboard.strategy;

import br.com.fortunaboard.model.Jogador;

import java.math.BigDecimal;
import java.util.Objects;

public class ReceberDinheiro implements EfeitoCarta {

    private final BigDecimal valor;

    public ReceberDinheiro(BigDecimal valor) {
        this.valor = Objects.requireNonNull(valor);

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O valor não pode ser negativo."
            );
        }
    }

    @Override
    public void executar(Jogador jogador) {
        jogador.creditar(valor);
    }
}