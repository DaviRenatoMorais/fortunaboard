package br.com.fortunaboard.model;

import java.math.BigDecimal;

public record ResumoJogador(
        String nome,
        String personagem,
        BigDecimal saldoFinal,
        int posicaoFinal,
        boolean falido
) {
}