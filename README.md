# FortunaBoard

Jogo de tabuleiro digital desenvolvido em Java, com interface gráfica Swing, para aplicação prática dos princípios SOLID, GRASP e padrões de projeto GoF.

## Sobre o projeto

O FortunaBoard é um jogo de tabuleiro inspirado em jogos de compra e negociação de propriedades. Os participantes movimentam seus personagens pelo tabuleiro, compram propriedades, recebem ou pagam aluguéis, enfrentam eventos e administram seus recursos financeiros.

O projeto foi desenvolvido como trabalho acadêmico da disciplina **Padrões de Projeto**.

## Funcionalidades

- Cadastro de jogadores e personagens.
- Tabuleiro com casas de diferentes categorias.
- Lançamento de dois dados e movimentação dos jogadores.
- Recompensa ao completar uma volta pelo tabuleiro.
- Compra e negociação de propriedades.
- Cobrança de aluguéis.
- Cartas de Sorte ou Revés.
- Cobrança de impostos.
- Penalidade de prisão, com perda do próximo turno.
- Registro e resolução de dívidas.
- Verificação de falência.
- Encerramento da partida e identificação do vencedor.
- Exibição do resumo final.

## Tecnologias utilizadas

- Java 25
- Gradle
- Swing
- JUnit 5 / JUnit Jupiter
- Git e GitHub
- IntelliJ IDEA

## Requisitos

Para executar o projeto, é necessário ter:

- JDK 25 instalado.
- Git instalado (para clonar o repositório).

O Gradle Wrapper já acompanha o projeto, portanto não é necessário instalar o Gradle separadamente.

## Como executar

### 1. Clonar o repositório

```bash
git clone https://github.com/DaviRenatoMorais/fortunaboard.git
```

### 2. Entrar na pasta

```bash
cd fortunaboard
```

### 3. Executar a aplicação

No Windows PowerShell:

```powershell
.\gradlew run
```

No Linux ou macOS:

```bash
./gradlew run
```

## Executar os testes

Para executar todos os testes automatizados:

Windows:

```powershell
.\gradlew clean test
```

Linux ou macOS:

```bash
./gradlew clean test
```

Os testes verificam comportamentos das classes de domínio, serviços, estratégias, controladores e regras de negócio.

## Organização do projeto

O código-fonte está organizado em pacotes conforme suas responsabilidades:

- `model`: entidades e objetos que representam o domínio do jogo.
- `model.enums`: enumerações utilizadas pelo domínio.
- `service`: serviços responsáveis pelas regras e operações de negócio.
- `strategy`: estratégias e comportamentos intercambiáveis.
- `factory`: fábricas responsáveis pela criação de objetos.
- `controller`: coordenação das operações da partida.
- `view`: interface gráfica desenvolvida com Swing.

Os testes automatizados estão em `src/test/java`.

## Padrões e princípios de projeto

O projeto aplica padrões GoF e princípios SOLID e GRASP, com destaque para:

- **Strategy:** encapsulamento dos comportamentos das casas e dos efeitos das cartas.
- **Factory Method:** criação de cartas por fábricas especializadas.
- **Polimorfismo:** execução de diferentes comportamentos por meio de interfaces comuns.
- **GRASP:** Controller, Information Expert e High Cohesion.
- **SOLID:** separação de responsabilidades, extensibilidade e dependência de abstrações.

A justificativa e os exemplos de implementação estão documentados em [`docs/PADROES_E_PRINCIPIOS.md`](docs/PADROES_E_PRINCIPIOS.md).