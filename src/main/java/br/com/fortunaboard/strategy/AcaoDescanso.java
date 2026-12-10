package br.com.fortunaboard.strategy;

public class AcaoDescanso implements AcaoCasa {

    @Override
    public ResultadoAcaoCasa executar(ContextoAcaoCasa contexto) {

        // A casa de descanso não altera o saldo do jogador.
        return ResultadoAcaoCasa.EXECUTADA;
    }
}