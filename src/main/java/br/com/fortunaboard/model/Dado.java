package br.com.fortunaboard.model;

import java.util.random.RandomGenerator;

// Essa classe terá uma única responsabilidade: gerar resultados de um dado.

/**
 * Representa um dado de seis faces.
 */
public class Dado {

    private final RandomGenerator gerador;

    public Dado() {
        this(RandomGenerator.getDefault());
    }

    // Permite utilizar um gerador controlado nos testes.
    public Dado(RandomGenerator gerador) {
        this.gerador = gerador;
    }

    public int lancar() {
        return gerador.nextInt(1, 7);
    }
}