package br.com.fortunaboard.strategy;

import br.com.fortunaboard.model.Divida;
import br.com.fortunaboard.model.Propriedade;
import br.com.fortunaboard.model.enums.TipoDivida;

public class AcaoPropriedade implements AcaoCasa {

    @Override
    public ResultadoAcaoCasa executar(ContextoAcaoCasa contexto) {

        Propriedade propriedade = contexto.casa().getPropriedade();

        // Propriedade sem dono: o jogador poderá decidir se deseja comprá-la.
        if (propriedade.estaDisponivel()) {
            return ResultadoAcaoCasa.COMPRA_DISPONIVEL;
        }

        // O proprietário não paga aluguel a si mesmo.
        if (propriedade.getProprietario() == contexto.jogador()) {
            return ResultadoAcaoCasa.EXECUTADA;
        }

        // Tenta realizar a cobrança do aluguel.
        boolean aluguelPago =
                propriedade.cobrarAluguel(contexto.jogador());

        if (aluguelPago) {
            return ResultadoAcaoCasa.EXECUTADA;
        }

        // Se o jogador não conseguir pagar, registra a dívida.
        Divida divida = new Divida(
                contexto.jogador(),
                propriedade.getProprietario(),
                propriedade.getValorAluguel(),
                TipoDivida.ALUGUEL
        );

        contexto.registroDividas().registrar(divida);

        return ResultadoAcaoCasa.PAGAMENTO_PENDENTE;
    }
}