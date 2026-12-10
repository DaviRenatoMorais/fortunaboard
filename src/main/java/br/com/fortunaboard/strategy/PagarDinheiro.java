package br.com.fortunaboard.strategy;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;
import br.com.fortunaboard.model.enums.TipoDivida;

import java.math.BigDecimal;
import java.util.Objects;

public class PagarDinheiro implements EfeitoCarta {

    private final BigDecimal valor;

    public PagarDinheiro(BigDecimal valor) {
        this.valor = Objects.requireNonNull(valor);

        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O valor não pode ser negativo."
            );
        }
    }

    // Mantém o comportamento original para chamadas antigas.
    @Override
    public void executar(Jogador jogador) {
        Objects.requireNonNull(jogador);

        jogador.debitar(valor);
    }

    // Executa o pagamento integrado ao sistema de dívidas.
    @Override
    public void executar(Jogador jogador, RegistroDividas registroDividas) {

        Objects.requireNonNull(jogador);
        Objects.requireNonNull(registroDividas);

        // Tenta realizar o pagamento normalmente.
        boolean pagamentoRealizado = jogador.debitar(valor);

        if (pagamentoRealizado) {
            return;
        }

        // Se não houver saldo suficiente, registra uma dívida da carta.
        Divida divida = new Divida(
                jogador,
                null,
                valor,
                TipoDivida.CARTA
        );

        registroDividas.registrar(divida);
    }
}