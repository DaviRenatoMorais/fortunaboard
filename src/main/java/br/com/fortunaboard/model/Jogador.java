package br.com.fortunaboard.model;

import java.math.BigDecimal;
import java.util.Objects;

/*
 * GRASP Information Expert e SOLID SRP:
 * O próprio Jogador controla seu saldo, sua posição e seu estado no jogo.
 */
public class Jogador {

    private final String nome;
    private final String personagem;

    private BigDecimal saldo;
    private int posicao;
    private boolean falido;
    private boolean preso;
    private int turnosDePrisao;

    public Jogador(String nome, String personagem, BigDecimal saldoInicial) {
        this.nome = Objects.requireNonNull(nome);
        this.personagem = Objects.requireNonNull(personagem);

        if (nome.isBlank() || personagem.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome e personagem são obrigatórios."
            );
        }

        if (saldoInicial == null || saldoInicial.signum() < 0) {
            throw new IllegalArgumentException("Saldo inicial inválido.");
        }

        this.saldo = saldoInicial;
        this.posicao = 0;
        this.falido = false;
        this.preso = false;
        this.turnosDePrisao = 0;
    }

    public void creditar(BigDecimal valor) {
        validarValor(valor);
        saldo = saldo.add(valor);
    }

    public boolean debitar(BigDecimal valor) {
        validarValor(valor);

        if (saldo.compareTo(valor) < 0) {
            return false;
        }

        saldo = saldo.subtract(valor);
        return true;
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("Valor inválido.");
        }
    }

    /**
     * Avança o jogador pelo tabuleiro.
     * Retorna quantas voltas completas foram realizadas.
     */
    public int mover(int quantidadeCasas, int tamanhoTabuleiro) {
        if (quantidadeCasas < 0 || tamanhoTabuleiro <= 0) {
            throw new IllegalArgumentException("Movimento inválido.");
        }

        int distancia = posicao + quantidadeCasas;
        int voltasCompletadas = distancia / tamanhoTabuleiro;

        posicao = distancia % tamanhoTabuleiro;

        return voltasCompletadas;
    }

    /**
     * Coloca o jogador na prisão, fazendo-o perder seu próximo turno.
     */
    public void prender() {
        if (!preso) {
            preso = true;
            turnosDePrisao = 1;
        }
    }

    /**
     * Cumpre o turno de prisão e libera o jogador.
     */
    public void cumprirTurnoDePrisao() {
        if (!preso || turnosDePrisao <= 0) {
            return;
        }

        turnosDePrisao--;

        if (turnosDePrisao == 0) {
            preso = false;
        }
    }

    public void marcarComoFalido() {
        falido = true;
    }

    public String getNome() {
        return nome;
    }

    public String getPersonagem() {
        return personagem;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public int getPosicao() {
        return posicao;
    }

    public boolean isFalido() {
        return falido;
    }

    public boolean isPreso() {
        return preso;
    }

    public int getTurnosDePrisao() {
        return turnosDePrisao;
    }
}