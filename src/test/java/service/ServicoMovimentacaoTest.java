package service;

import br.com.fortunaboard.model.*;
import br.com.fortunaboard.model.enums.TipoCasa;
import br.com.fortunaboard.service.ExecutorAcaoCasa;
import br.com.fortunaboard.service.LancadorDados;
import br.com.fortunaboard.service.ServicoMovimentacao;
import br.com.fortunaboard.strategy.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ServicoMovimentacaoTest {

    // Cria um dado controlado para tornar os testes previsíveis.
    private Dado criarDadoFixo(int resultado) {
        return new Dado() {
            @Override
            public int lancar() {
                return resultado;
            }
        };
    }

    private Tabuleiro criarTabuleiro() {
        return new Tabuleiro(List.of(
                new Casa(0, "Início", TipoCasa.INICIO, null),
                new Casa(1, "Descanso", TipoCasa.DESCANSO, null),
                new Casa(2, "Imposto", TipoCasa.IMPOSTO, null),
                new Casa(3, "Descanso", TipoCasa.DESCANSO, null)
        ));
    }

    private ExecutorAcaoCasa criarExecutor() {
        return new ExecutorAcaoCasa(Map.of(
                TipoCasa.INICIO,
                new AcaoInicio(new BigDecimal("200")),

                TipoCasa.DESCANSO,
                new AcaoDescanso(),

                TipoCasa.IMPOSTO,
                new AcaoImposto(new BigDecimal("100"))
        ));
    }

    @Test
    void deveMovimentarJogadorComDoisDados() {

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        LancadorDados lancador = new LancadorDados(
                criarDadoFixo(2),
                criarDadoFixo(3)
        );

        ServicoMovimentacao servico = new ServicoMovimentacao(
                criarTabuleiro(),
                lancador,
                criarExecutor()
        );

        ResultadoMovimentacao resultado = servico.movimentar(jogador);

        assertEquals(5, resultado.getCasasPercorridas());
        assertEquals(1, jogador.getPosicao());
        assertEquals(1, resultado.voltasCompletadas());
    }

    @Test
    void deveCobrarImpostoAoPararNaCasaCorrespondente() {

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        LancadorDados lancador = new LancadorDados(
                criarDadoFixo(1),
                criarDadoFixo(1)
        );

        ServicoMovimentacao servico = new ServicoMovimentacao(
                criarTabuleiro(),
                lancador,
                criarExecutor()
        );

        ResultadoMovimentacao resultado = servico.movimentar(jogador);

        assertEquals(TipoCasa.IMPOSTO, resultado.casaDestino().getTipo());
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("900")
        ));
    }

    @Test
    void deveConcederRecompensaAoPassarPeloInicio() {

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        // Posiciona o jogador na última casa do tabuleiro.
        jogador.mover(3, 4);

        LancadorDados lancador = new LancadorDados(
                criarDadoFixo(1),
                criarDadoFixo(1)
        );

        ServicoMovimentacao servico = new ServicoMovimentacao(
                criarTabuleiro(),
                lancador,
                criarExecutor()
        );

        ResultadoMovimentacao resultado = servico.movimentar(jogador);

        // O jogador passou pelo Início e terminou na casa 1.
        assertEquals(1, jogador.getPosicao());
        assertEquals(1, resultado.voltasCompletadas());

        // Recebeu a recompensa de 200.
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1200")
        ));
    }

    @Test
    void deveConcederRecompensaAoTerminarExatamenteNoInicio() {

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        jogador.mover(2, 4);

        LancadorDados lancador = new LancadorDados(
                criarDadoFixo(1),
                criarDadoFixo(1)
        );

        ServicoMovimentacao servico = new ServicoMovimentacao(
                criarTabuleiro(),
                lancador,
                criarExecutor()
        );

        ResultadoMovimentacao resultado = servico.movimentar(jogador);

        assertEquals(0, jogador.getPosicao());
        assertEquals(TipoCasa.INICIO, resultado.casaDestino().getTipo());

        // A recompensa é concedida uma única vez.
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1200")
        ));
    }

    @Test
    void devePermitirCompletarMaisDeUmaVolta() {

        Jogador jogador = new Jogador(
                "Davi", "Personagem 1", new BigDecimal("1000")
        );

        LancadorDados lancador = new LancadorDados(
                criarDadoFixo(6),
                criarDadoFixo(6)
        );

        ServicoMovimentacao servico = new ServicoMovimentacao(
                criarTabuleiro(),
                lancador,
                criarExecutor()
        );

        ResultadoMovimentacao resultado = servico.movimentar(jogador);

        // 12 casas em um tabuleiro de 4: três voltas completas.
        assertEquals(3, resultado.voltasCompletadas());

        // Três recompensas de 200.
        assertEquals(0, jogador.getSaldo().compareTo(
                new BigDecimal("1600")
        ));
    }
}