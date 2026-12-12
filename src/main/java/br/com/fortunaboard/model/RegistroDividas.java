
package br.com.fortunaboard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 * Mantém o registro das dívidas geradas durante a partida.
 *
 * As dívidas quitadas são preservadas para permitir
 * consulta e histórico.
 */
public class RegistroDividas {

    private final List<Divida> dividas = new ArrayList<>();

    public void registrar(Divida divida) {
        dividas.add(
                Objects.requireNonNull(
                        divida,
                        "A dívida não pode ser nula."
                )
        );
    }

    public List<Divida> getDividas() {
        return List.copyOf(dividas);
    }

    public List<Divida> getDividasPendentes() {
        return dividas.stream()
                .filter(Divida::estaPendente)
                .toList();
    }

    public boolean possuiDividasPendentes() {
        return dividas.stream()
                .anyMatch(Divida::estaPendente);
    }
}