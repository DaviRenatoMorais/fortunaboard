
package br.com.fortunaboard.model;

import br.com.fortunaboard.model.enums.TipoDivida;

import java.math.BigDecimal;
import java.util.Objects;

/*
 * Princípios aplicados:
 * - GRASP Information Expert: a dívida conhece seu devedor,
 *   credor, valor e situação.
 * - SOLID SRP: representa exclusivamente uma obrigação financeira.
 * - Encapsulamento: a situação da dívida é controlada pela própria classe.
 */

/*
 * Representa uma obrigação financeira de um jogador.
 *
 * O credor pode ser null quando o valor é devido ao banco,
 * como acontece com impostos e determinadas cartas.
 */
public class Divida {

    private final Jogador devedor;
    private final Jogador credor;
    private final BigDecimal valor;
    private final TipoDivida tipo;

    private boolean quitada;

    public Divida(
            Jogador devedor,
            Jogador credor,
            BigDecimal valor,
            TipoDivida tipo
    ) {
        this.devedor = Objects.requireNonNull(
                devedor,
                "O devedor é obrigatório."
        );

        this.credor = credor;

        this.valor = Objects.requireNonNull(
                valor,
                "O valor da dívida é obrigatório."
        );

        this.tipo = Objects.requireNonNull(
                tipo,
                "O tipo da dívida é obrigatório."
        );

        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(
                    "O valor da dívida deve ser positivo."
            );
        }

        if (devedor == credor) {
            throw new IllegalArgumentException(
                    "O devedor não pode ser o próprio credor."
            );
        }

        this.quitada = false;
    }

    // Marca a dívida como quitada após a confirmação do pagamento.
    public void marcarComoQuitada() {
        this.quitada = true;
    }

    public Jogador getDevedor() {
        return devedor;
    }

    public Jogador getCredor() {
        return credor;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public TipoDivida getTipo() {
        return tipo;
    }

    public boolean isQuitada() {
        return quitada;
    }

    public boolean estaPendente() {
        return !quitada;
    }
}