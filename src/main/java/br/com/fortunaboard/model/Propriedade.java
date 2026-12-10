
package br.com.fortunaboard.model;

import java.math.BigDecimal;
import java.util.Objects;

/* Princípios aplicados:
- GRASP Information Expert: a propriedade controla sua aquisição e cobrança de aluguel.
- SOLID SRP: a classe concentra as responsabilidades relacionadas à propriedade.
- Encapsulamento: o proprietário não pode ser alterado diretamente por outras classes.
 */

/**
 * Representa uma propriedade que pode ser adquirida
 * e gerar cobrança de aluguel.
 */
public class Propriedade {

    private final String nome;
    private final BigDecimal valorCompra;
    private final BigDecimal valorAluguel;
    private final boolean permiteMelhoria;

    private Jogador proprietario;

    public Propriedade(
            String nome,
            BigDecimal valorCompra,
            BigDecimal valorAluguel,
            boolean permiteMelhoria
    ) {
        Objects.requireNonNull(nome, "Nome obrigatório.");

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }

        validarValor(valorCompra);
        validarValor(valorAluguel);

        this.nome = nome;
        this.valorCompra = valorCompra;
        this.valorAluguel = valorAluguel;
        this.permiteMelhoria = permiteMelhoria;
        this.proprietario = null;
    }

    /**
     * Realiza a compra caso a propriedade esteja disponível
     * e o jogador possua saldo suficiente.
     */
    public boolean comprar(Jogador comprador) {
        Objects.requireNonNull(comprador, "Comprador obrigatório.");

        if (proprietario != null) {
            return false;
        }

        if (!comprador.debitar(valorCompra)) {
            return false;
        }

        proprietario = comprador;
        return true;
    }

    /**
     * Cobra aluguel quando a propriedade pertence
     * a outro jogador.
     */
    public boolean cobrarAluguel(Jogador visitante) {
        Objects.requireNonNull(visitante, "Visitante obrigatório.");

        if (proprietario == null || proprietario.equals(visitante)) {
            return true;
        }

        if (!visitante.debitar(valorAluguel)) {
            return false;
        }

        proprietario.creditar(valorAluguel);
        return true;
    }

    /**
     * Transfere a propriedade de um jogador para outro.
     *
     * A transferência somente ocorre quando o vendedor
     * é realmente o proprietário atual.
     */
    public boolean transferirPropriedade(
            Jogador vendedor,
            Jogador comprador
    ) {
        Objects.requireNonNull(vendedor, "Vendedor obrigatório.");
        Objects.requireNonNull(comprador, "Comprador obrigatório.");

        if (vendedor.equals(comprador)) {
            return false;
        }

        if (proprietario != vendedor) {
            return false;
        }

        proprietario = comprador;
        return true;
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("Valor inválido.");
        }
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getValorCompra() {
        return valorCompra;
    }

    public BigDecimal getValorAluguel() {
        return valorAluguel;
    }

    public boolean permiteMelhoria() {
        return permiteMelhoria;
    }

    public Jogador getProprietario() {
        return proprietario;
    }

    public boolean estaDisponivel() {
        return proprietario == null;
    }
}
