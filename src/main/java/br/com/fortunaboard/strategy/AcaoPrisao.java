package br.com.fortunaboard.strategy;

public class AcaoPrisao implements AcaoCasa {

    @Override
    public ResultadoAcaoCasa executar(ContextoAcaoCasa contexto) {

        if (!contexto.jogador().isPreso()) {
            contexto.jogador().prender();
        }

        return ResultadoAcaoCasa.EXECUTADA;
    }
}