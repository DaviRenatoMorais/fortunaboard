package br.com.fortunaboard.factory;

import br.com.fortunaboard.model.CartaSorteOuReves;
import br.com.fortunaboard.strategy.PagarDinheiro;

import java.math.BigDecimal;
import java.util.Objects;

public class FabricaCartaPenalidade extends FabricaCarta {

    private final BigDecimal valor;

    public FabricaCartaPenalidade(BigDecimal valor) {
        this.valor = Objects.requireNonNull(valor);

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O valor da penalidade não pode ser negativo."
            );
        }
    }

    @Override
    public CartaSorteOuReves criarCarta() {

        // Cria uma carta cujo efeito é pagar dinheiro.
        return new CartaSorteOuReves(
                "Você recebeu uma penalidade!",
                new PagarDinheiro(valor)
        );
    }
}