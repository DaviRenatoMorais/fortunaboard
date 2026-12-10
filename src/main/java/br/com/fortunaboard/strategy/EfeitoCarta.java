package br.com.fortunaboard.strategy;

import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.RegistroDividas;

/*
 * O padrão Strategy permite que um objeto execute comportamentos diferentes
 * por meio de uma interface comum, sem conhecer os detalhes de cada comportamento.
 *
 * Em vez de utilizar vários if/else para identificar o tipo da carta,
 * utilizamos uma interface e diferentes implementações.
 */
public interface EfeitoCarta {

    // Contrato original: mantido para preservar compatibilidade.
    void executar(Jogador jogador);

    /*
     * Sobrecarga que permite aos efeitos utilizar o registro compartilhado
     * de dívidas durante uma partida.
     *
     * O método padrão mantém compatibilidade com efeitos que não precisam
     * registrar dívidas, como ReceberDinheiro.
     */
    default void executar(Jogador jogador, RegistroDividas registroDividas) {
        executar(jogador);
    }
}