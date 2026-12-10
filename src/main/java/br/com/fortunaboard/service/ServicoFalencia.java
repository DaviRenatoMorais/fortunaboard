
package br.com.fortunaboard.service;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class ServicoFalencia {

    /**
     * Avalia se um jogador deve ser declarado falido.
     *
     * A falência somente é declarada quando:
     * - existem dívidas pendentes;
     * - o saldo é insuficiente para pagar essas dívidas;
     * - as possibilidades de negociação foram esgotadas.
     *
     * @param jogador jogador cuja situação será avaliada
     * @param registroDividas registro de dívidas da partida
     * @param negociacoesEsgotadas indica se as possibilidades
     *                             de negociação foram esgotadas
     * @return true se o jogador foi declarado falido
     */
    public boolean avaliarFalencia(
            Jogador jogador,
            RegistroDividas registroDividas,
            boolean negociacoesEsgotadas
    ) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        Objects.requireNonNull(
                registroDividas,
                "O registro de dívidas não pode ser nulo."
        );

        // Um jogador já falido não precisa ser avaliado novamente.
        if (jogador.isFalido()) {
            return false;
        }

        // Sem esgotar as negociações, não podemos declarar falência.
        if (!negociacoesEsgotadas) {
            return false;
        }

        List<Divida> dividasPendentes =
                registroDividas.getDividasPendentes();

        // Soma somente as dívidas que pertencem ao jogador avaliado.
        BigDecimal totalDividas = dividasPendentes.stream()
                .filter(divida -> divida.getDevedor() == jogador)
                .map(Divida::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Sem dívidas pendentes, não existe motivo para falência.
        if (totalDividas.compareTo(BigDecimal.ZERO) == 0) {
            return false;
        }

        // Se o saldo permite pagar as dívidas, não há falência.
        if (jogador.getSaldo().compareTo(totalDividas) >= 0) {
            return false;
        }

        // Todas as condições foram atendidas: declara a falência.
        jogador.marcarComoFalido();

        return true;
    }
}