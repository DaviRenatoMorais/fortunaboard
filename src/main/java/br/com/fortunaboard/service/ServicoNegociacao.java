package br.com.fortunaboard.service;

import br.com.fortunaboard.model.Jogador;
import br.com.fortunaboard.model.Propriedade;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Serviço responsável por coordenar negociações
 * de propriedades entre jogadores.
 *
 * Aplica SRP: separa a negociação das responsabilidades
 * de movimentação, compra e gerenciamento da partida.
 */
public class ServicoNegociacao {

    /**
     * Realiza a negociação de uma propriedade por dinheiro.
     *
     * A negociação exige a concordância dos dois jogadores.
     *
     * @return true quando a negociação é concluída.
     */
    public boolean negociar(
            Jogador vendedor,
            Jogador comprador,
            Propriedade propriedade,
            BigDecimal valor,
            boolean vendedorAceitou,
            boolean compradorAceitou
    ) {
        Objects.requireNonNull(vendedor, "Vendedor obrigatório.");
        Objects.requireNonNull(comprador, "Comprador obrigatório.");
        Objects.requireNonNull(propriedade, "Propriedade obrigatória.");
        Objects.requireNonNull(valor, "Valor obrigatório.");

        if (valor.signum() <= 0) {
            throw new IllegalArgumentException(
                    "O valor da negociação deve ser positivo."
            );
        }

        // Os dois jogadores precisam concordar com a negociação.
        if (!vendedorAceitou || !compradorAceitou) {
            return false;
        }

        // Um jogador não pode negociar consigo mesmo ou participar falido.
        if (vendedor == comprador
                || vendedor.isFalido()
                || comprador.isFalido()) {
            return false;
        }

        // A propriedade precisa pertencer ao vendedor informado.
        if (propriedade.getProprietario() != vendedor) {
            return false;
        }

        // Verifica e realiza o pagamento do comprador.
        if (!comprador.debitar(valor)) {
            return false;
        }

        // Tenta transferir a propriedade para o comprador.
        if (!propriedade.transferirPropriedade(vendedor, comprador)) {

            // POLIMORFISMO NÃO É NECESSÁRIO AQUI:
            // utilizamos os comportamentos específicos de Jogador.
            // Se a transferência falhar, devolvemos o dinheiro.
            comprador.creditar(valor);

            return false;
        }

        // O vendedor recebe o valor acordado.
        vendedor.creditar(valor);

        return true;
    }
}