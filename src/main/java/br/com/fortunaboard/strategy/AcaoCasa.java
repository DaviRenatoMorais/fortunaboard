package br.com.fortunaboard.strategy;

/*
- A ideia é que cada tipo de casa tenha seu próprio comportamento,
mas todos implementem uma mesma interface.
- Polimorfismo: todas as ações terão o método executar(),
mas cada implementação realizará uma operação diferente.
*/

public interface AcaoCasa {

    // Contrato comum para todas as ações das casas.
    ResultadoAcaoCasa executar(ContextoAcaoCasa contexto);
}