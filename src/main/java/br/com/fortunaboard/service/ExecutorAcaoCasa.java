package br.com.fortunaboard.service;

import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.strategy.AcaoCasa;
import br.com.fortunaboard.strategy.ContextoAcaoCasa;
import br.com.fortunaboard.strategy.ResultadoAcaoCasa;

import java.util.Map;
import java.util.Objects;

// Essa classe não precisa conhecer os detalhes de cada ação.
// Ela recebe um mapa de estratégias e executa a implementação correspondente.

public class ExecutorAcaoCasa {

    private final Map<TipoCasa, AcaoCasa> acoes;

    public ExecutorAcaoCasa(Map<TipoCasa, AcaoCasa> acoes) {
        Objects.requireNonNull(acoes);

        this.acoes = Map.copyOf(acoes);
    }

    public ResultadoAcaoCasa executar(ContextoAcaoCasa contexto) {

        Objects.requireNonNull(contexto);

        TipoCasa tipo = contexto.casa().getTipo();

        AcaoCasa acao = acoes.get(tipo);

        if (acao == null) {
            throw new IllegalStateException(
                    "Não existe ação configurada para a casa: " + tipo
            );
        }

        // POLIMORFISMO:
        // Executa a implementação correspondente ao tipo da casa.
        return acao.executar(contexto);
    }
}