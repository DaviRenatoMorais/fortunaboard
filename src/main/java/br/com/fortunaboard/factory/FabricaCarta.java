package br.com.fortunaboard.factory;

import br.com.fortunaboard.model.CartaSorteOuReves;

/*
- O Factory Method permitirá criar diferentes cartas sem espalhar pelo código a
responsabilidade de instanciar CartaSorteOuReves, ReceberDinheiro e PagarDinheiro.
- Essa classe estabelece um contrato: toda fábrica concreta deverá implementar criarCarta().
*/
public abstract class FabricaCarta {

    // Factory Method:
    // Define o contrato para criação das cartas.
    public abstract CartaSorteOuReves criarCarta();
}