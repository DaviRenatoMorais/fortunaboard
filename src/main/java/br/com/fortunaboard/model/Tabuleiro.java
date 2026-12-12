
package br.com.fortunaboard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/* Princípios aplicados:
- SRP: Tabuleiro é responsável pela organização das casas.
- Encapsulamento: não permite modificar diretamente sua lista.
- High Cohesion: concentra operações relacionadas à estrutura do tabuleiro.
- Low Coupling: não depende de regras financeiras ou movimentações dos jogadores.
*/

/**
 * Representa o tabuleiro e organiza suas casas.
 */
public class Tabuleiro {

    private final List<Casa> casas;

    public Tabuleiro(List<Casa> casas) {
        Objects.requireNonNull(casas, "Lista de casas obrigatória.");

        if (casas.isEmpty()) {
            throw new IllegalArgumentException(
                    "O tabuleiro precisa possuir pelo menos uma casa."
            );
        }

        // Cria uma cópia para impedir alterações externas na lista original.
        List<Casa> copia = new ArrayList<>(casas);

        // Garante que as posições estejam organizadas corretamente.
        for (int i = 0; i < copia.size(); i++) {
            Casa casa = Objects.requireNonNull(
                    copia.get(i),
                    "O tabuleiro não pode possuir casas nulas."
            );

            if (casa.getPosicao() != i) {
                throw new IllegalArgumentException(
                        "As posições das casas devem ser sequenciais."
                );
            }
        }

        this.casas = Collections.unmodifiableList(copia);
    }

    /**
     * Retorna uma casa de acordo com sua posição.
     */
    public Casa getCasa(int posicao) {
        if (posicao < 0 || posicao >= casas.size()) {
            throw new IndexOutOfBoundsException(
                    "Posição inexistente no tabuleiro."
            );
        }

        return casas.get(posicao);
    }

    public int getTamanho() {
        return casas.size();
    }

    public List<Casa> getCasas() {
        return casas;
    }
}