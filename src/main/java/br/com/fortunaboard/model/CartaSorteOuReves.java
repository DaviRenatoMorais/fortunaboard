package br.com.fortunaboard.model;

import br.com.fortunaboard.strategy.EfeitoCarta;

import java.util.Objects;

public class CartaSorteOuReves {

    private final String descricao;
    private final EfeitoCarta efeito;

    public CartaSorteOuReves(String descricao, EfeitoCarta efeito) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException(
                    "A descrição da carta é obrigatória."
            );
        }

        this.descricao = descricao;
        this.efeito = Objects.requireNonNull(efeito);
    }

    // Mantém compatibilidade com a aplicação original das cartas.
    public void aplicar(Jogador jogador) {
        Objects.requireNonNull(jogador);

        // POLIMORFISMO - Strategy:
        // O efeito concreto é executado sem identificar sua implementação.
        efeito.executar(jogador);
    }

    // Aplica o efeito utilizando o registro compartilhado da partida.
    public void aplicar(Jogador jogador, RegistroDividas registroDividas) {
        Objects.requireNonNull(jogador);
        Objects.requireNonNull(registroDividas);

        // POLIMORFISMO - Strategy:
        // Cada efeito decide como agir ao receber o contexto financeiro.
        efeito.executar(jogador, registroDividas);
    }

    public String getDescricao() {
        return descricao;
    }
}