package br.com.fortunaboard.service;

import br.com.fortunaboard.model.Dado;
import br.com.fortunaboard.model.ResultadoLancamento;

import java.util.Objects;

// Estamos reutilizando a classe Dado que já implementamos.
// Não precisamos duplicar lógica.

public class LancadorDados {

    private final Dado primeiroDado;
    private final Dado segundoDado;

    public LancadorDados(Dado primeiroDado, Dado segundoDado) {
        this.primeiroDado = Objects.requireNonNull(primeiroDado);
        this.segundoDado = Objects.requireNonNull(segundoDado);
    }

    public ResultadoLancamento lancar() {

        // Cada dado é lançado individualmente.
        int resultado1 = primeiroDado.lancar();
        int resultado2 = segundoDado.lancar();

        // O record valida os resultados e disponibiliza a soma.
        return new ResultadoLancamento(resultado1, resultado2);
    }
}