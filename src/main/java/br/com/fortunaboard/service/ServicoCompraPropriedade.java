
package br.com.fortunaboard.service;

import br.com.fortunaboard.model.Casa;
import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Propriedade;
import br.com.fortunaboard.model.enums.TipoCasa;

import java.util.Objects;

/**
 * Serviço responsável por coordenar a compra de propriedades.
 *
 * GRASP High Cohesion: concentra as operações relacionadas
 * à aquisição de propriedades.
 *
 * SOLID SRP: separa a compra das demais responsabilidades
 * da partida e da movimentação.
 */
public class ServicoCompraPropriedade {

    /**
     * Tenta comprar a propriedade associada à casa.
     *
     * @return true se a compra for realizada; false caso contrário.
     */
    public boolean comprar(Jogador jogador, Casa casa) {

        Objects.requireNonNull(jogador, "Jogador obrigatório.");
        Objects.requireNonNull(casa, "Casa obrigatória.");

        // Verifica se o jogador parou em uma casa de propriedade.
        if (casa.getTipo() != TipoCasa.PROPRIEDADE) {
            return false;
        }

        Propriedade propriedade = casa.getPropriedade();

        // POLIMORFISMO NÃO É NECESSÁRIO AQUI:
        // A operação é delegada diretamente ao objeto de domínio.
        // A própria Propriedade valida disponibilidade e saldo.
        return propriedade.comprar(jogador);
    }
}