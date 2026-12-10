
package br.com.fortunaboard.model;

import br.com.fortunaboard.model.enums.TipoCasa;

import java.util.Objects;

// A separação Casa e Propriedade evita atributos e responsabilidades desnecessárias.

/**
 * Representa uma casa do tabuleiro.
 */
public class Casa {

    private final int posicao;
    private final String nome;
    private final TipoCasa tipo;
    private final Propriedade propriedade;

    public Casa(
            int posicao,
            String nome,
            TipoCasa tipo,
            Propriedade propriedade
    ) {
        if (posicao < 0) {
            throw new IllegalArgumentException("Posição inválida.");
        }

        Objects.requireNonNull(nome, "Nome obrigatório.");
        Objects.requireNonNull(tipo, "Tipo obrigatório.");

        if (nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido.");
        }

        // Somente casas do tipo PROPRIEDADE possuem uma propriedade associada.
        if (tipo == TipoCasa.PROPRIEDADE && propriedade == null) {
            throw new IllegalArgumentException(
                    "Casa de propriedade precisa possuir uma propriedade."
            );
        }

        if (tipo != TipoCasa.PROPRIEDADE && propriedade != null) {
            throw new IllegalArgumentException(
                    "Somente casas de propriedade podem possuir propriedades."
            );
        }

        this.posicao = posicao;
        this.nome = nome;
        this.tipo = tipo;
        this.propriedade = propriedade;
    }

    public int getPosicao() {
        return posicao;
    }

    public String getNome() {
        return nome;
    }

    public TipoCasa getTipo() {
        return tipo;
    }

    public Propriedade getPropriedade() {
        return propriedade;
    }
}