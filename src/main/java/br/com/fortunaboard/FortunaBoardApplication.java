package br.com.fortunaboard;

import br.com.fortunaboard.view.TelaInicial;

import javax.swing.SwingUtilities;

public class FortunaBoardApplication {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TelaInicial tela = new TelaInicial();
            tela.setVisible(true);
        });
    }
}