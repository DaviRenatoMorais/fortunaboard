package br.com.fortunaboard.strategy;

import br.com.fortunaboard.model.CartaSorteOuReves;

import java.util.Objects;
import java.util.function.Supplier;

// Supplier permite que o baralho forneça uma carta aleatória.
public class AcaoSorteOuReves implements AcaoCasa {

    private final Supplier<CartaSorteOuReves> fornecedorCarta;

    public AcaoSorteOuReves(
            Supplier<CartaSorteOuReves> fornecedorCarta
    ) {
        this.fornecedorCarta = Objects.requireNonNull(fornecedorCarta);
    }

    @Override
    public ResultadoAcaoCasa executar(ContextoAcaoCasa contexto) {

        // Obtém uma carta e aplica seu efeito ao jogador.
        CartaSorteOuReves carta =
                Objects.requireNonNull(fornecedorCarta.get());

        // Compartilha o registro de dívidas da partida com a carta.
        carta.aplicar(
                contexto.jogador(),
                contexto.registroDividas()
        );

        return ResultadoAcaoCasa.EXECUTADA;
    }
}