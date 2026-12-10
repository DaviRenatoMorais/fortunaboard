package br.com.fortunaboard.factory;

import br.com.fortunaboard.model.CartaSorteOuReves;
import br.com.fortunaboard.strategy.ReceberDinheiro;

import java.math.BigDecimal;
import java.util.Objects;

public class FabricaCartaPremio extends FabricaCarta {

    private final BigDecimal valor;

    public FabricaCartaPremio(BigDecimal valor) {
        this.valor = Objects.requireNonNull(valor);

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O valor da recompensa não pode ser negativo."
            );
        }
    }

    @Override
    public CartaSorteOuReves criarCarta() {

        // Cria uma carta cujo efeito é receber dinheiro.
        return new CartaSorteOuReves(
                "Você recebeu uma recompensa!",
                new ReceberDinheiro(valor)
        );
    }
}