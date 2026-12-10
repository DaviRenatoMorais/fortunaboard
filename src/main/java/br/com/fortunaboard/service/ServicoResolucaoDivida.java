
package br.com.fortunaboard.service;

import br.com.fortunaboard.model.Divida;

import java.util.Objects;

/*
 * Princípios aplicados:
 * - GRASP Controller: centraliza a operação de tentativa de quitação.
 * - SOLID SRP: separa a resolução financeira da representação da dívida.
 */

/*
 * Serviço responsável por tentar quitar dívidas.
 */
public class ServicoResolucaoDivida {

    public boolean tentarQuitar(Divida divida) {

        Objects.requireNonNull(
                divida,
                "A dívida não pode ser nula."
        );

        // Evita cobrar novamente uma dívida já quitada.
        if (divida.isQuitada()) {
            return true;
        }

        // O pagamento só acontece se o devedor possuir saldo suficiente.
        boolean pagamentoRealizado =
                divida.getDevedor().debitar(divida.getValor());

        if (!pagamentoRealizado) {
            return false;
        }

        // Quando existe um credor, transfere o valor recebido.
        if (divida.getCredor() != null) {
            divida.getCredor().creditar(divida.getValor());
        }

        // A dívida só é marcada como quitada após o pagamento.
        divida.marcarComoQuitada();

        return true;
    }
}