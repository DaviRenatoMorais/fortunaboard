package br.com.fortunaboard.strategy;

import java.math.BigDecimal;
import java.util.Objects;

public class AcaoInicio implements AcaoCasa {

    private final BigDecimal recompensa;

    public AcaoInicio(BigDecimal recompensa) {
        this.recompensa = Objects.requireNonNull(recompensa);

        if (recompensa.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "A recompensa não pode ser negativa."
            );
        }
    }

    @Override
    public ResultadoAcaoCasa executar(ContextoAcaoCasa contexto) {

        // A recompensa só é concedida quando uma volta é completada.
        if (contexto.completouVolta()) {
            contexto.jogador().creditar(recompensa);
        }

        return ResultadoAcaoCasa.EXECUTADA;
    }
}