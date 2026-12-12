
package br.com.fortunaboard.strategy;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.enums.TipoDivida;

import java.math.BigDecimal;
import java.util.Objects;

public class AcaoImposto implements AcaoCasa {

    private final BigDecimal valor;

    public AcaoImposto(BigDecimal valor) {
        this.valor = Objects.requireNonNull(valor);

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O imposto não pode ser negativo."
            );
        }
    }

    @Override
    public ResultadoAcaoCasa executar(ContextoAcaoCasa contexto) {

        // Tenta realizar o pagamento imediatamente.
        boolean pagamentoRealizado =
                contexto.jogador().debitar(valor);

        if (pagamentoRealizado) {
            return ResultadoAcaoCasa.EXECUTADA;
        }

        // Se não conseguir pagar, registra a dívida.
        Divida divida = new Divida(
                contexto.jogador(),
                null,
                valor,
                TipoDivida.IMPOSTO
        );

        contexto.registroDividas().registrar(divida);

        return ResultadoAcaoCasa.PAGAMENTO_PENDENTE;
    }
}