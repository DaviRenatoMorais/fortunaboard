package br.com.fortunaboard.strategy;

// Esses resultados são importantes para a partida saber se uma compra
// está disponível ou se o jogador não conseguiu pagar uma cobrança.

public enum ResultadoAcaoCasa {

    EXECUTADA,
    COMPRA_DISPONIVEL,
    PAGAMENTO_PENDENTE
}