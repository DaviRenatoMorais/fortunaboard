
package br.com.fortunaboard.strategy;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;

import java.util.Objects;

// O contexto reúne as informações necessárias para executar uma ação.
public record ContextoAcaoCasa(
        Jogador jogador,
        Casa casa,
        boolean completouVolta,
        RegistroDividas registroDividas
) {

    public ContextoAcaoCasa {
        Objects.requireNonNull(jogador);
        Objects.requireNonNull(casa);
        Objects.requireNonNull(registroDividas);
    }

    // Mantém compatibilidade com os testes e usos anteriores.
    public ContextoAcaoCasa(
            Jogador jogador,
            Casa casa,
            boolean completouVolta
    ) {
        this(
                jogador,
                casa,
                completouVolta,
                new RegistroDividas()
        );
    }
}