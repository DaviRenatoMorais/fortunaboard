# FortunaBoard — Padrões e Princípios de Projeto

## 1. Introdução

O FortunaBoard foi desenvolvido com o objetivo de aplicar conceitos de Engenharia de Software, especialmente padrões de projeto GoF, princípios SOLID e princípios GRASP.

A organização do código busca separar as responsabilidades, facilitar a manutenção, permitir a extensão dos comportamentos e reduzir o acoplamento entre os componentes.

## 2. Padrões GoF implementados

### 2.1 Strategy

O padrão Strategy permite definir uma família de comportamentos, encapsulá-los em classes diferentes e torná-los intercambiáveis por meio de uma abstração comum.

No FortunaBoard, esse padrão é aplicado principalmente aos comportamentos das casas do tabuleiro.

A interface `AcaoCasa` define o contrato:

```java
public interface AcaoCasa {
    ResultadoAcaoCasa executar(ContextoAcaoCasa contexto);
}
```

Cada implementação representa um comportamento específico:

- `AcaoInicio`: concede recompensa ao completar uma volta.
- `AcaoPropriedade`: trata a compra ou a cobrança de aluguel.
- `AcaoImposto`: realiza a cobrança de impostos.
- `AcaoSorteOuReves`: aplica os efeitos de uma carta.
- `AcaoDescanso`: representa uma casa sem efeito financeiro.
- `AcaoPrisao`: aplica a penalidade de prisão.

A classe `ExecutorAcaoCasa` recebe as estratégias por meio de um mapa associado ao tipo de casa e executa o comportamento correspondente.

O padrão também aparece nos efeitos das cartas. A interface `EfeitoCarta` permite que diferentes implementações, como `ReceberDinheiro` e `PagarDinheiro`, definam efeitos distintos.

**Benefícios obtidos:**

- Evita concentrar todos os comportamentos em uma única classe.
- Permite adicionar novas ações sem modificar a estrutura principal do executor.
- Favorece o polimorfismo.
- Facilita a realização de testes individuais para cada comportamento.

### 2.2 Factory Method

O padrão Factory Method permite delegar a criação de objetos a fábricas especializadas.

No FortunaBoard, a abstração `FabricaCarta` define o método responsável pela criação de cartas.

As implementações concretas são:

- `FabricaCartaPremio`: cria cartas com efeitos positivos.
- `FabricaCartaPenalidade`: cria cartas com efeitos de penalidade.

O método `criarCarta()` permite que o restante do sistema solicite uma carta sem precisar conhecer todos os detalhes de sua construção.

**Benefícios obtidos:**

- Centralização da lógica de criação.
- Redução do acoplamento entre a utilização e a construção dos objetos.
- Facilidade para adicionar novas categorias de cartas.
- Separação das responsabilidades de criação e execução dos efeitos.

## 3. Aplicação de polimorfismo

O polimorfismo é utilizado em diferentes partes do sistema.

Um exemplo é a interface `AcaoCasa`, que permite que o executor trabalhe com diferentes implementações sem precisar conhecer suas classes concretas.

Outro exemplo é `EfeitoCarta`, que permite executar efeitos diferentes por meio do mesmo contrato.

Dessa forma, o sistema pode chamar:

```java
acao.executar(contexto);
```

sem precisar verificar manualmente se a ação representa uma propriedade...

Esse mecanismo reduz condicionais, favorece a extensibilidade e demonstra a utilização de abstrações no projeto.

## 4. Princípios SOLID

### 4.1 Single Responsibility Principle (SRP)

O princípio da responsabilidade única estabelece que uma classe deve possuir uma responsabilidade principal.

Exemplos:

- `Jogador`: controla informações e operações próprias do jogador, como saldo, posição e estado de prisão.
- `Propriedade`: controla informações e operações relacionadas à propriedade.
- `ServicoMovimentacao`: concentra a lógica de movimentação.
- `ServicoCompraPropriedade`: concentra a lógica de compra.
- `ServicoResolucaoDivida`: trata a quitação de dívidas.
- `ServicoResumoPartida`: produz o resumo final.
- `ControladorPartida`: coordena as operações da partida.

Essa separação evita que uma única classe concentre responsabilidades de diferentes partes do sistema.

### 4.2 Open/Closed Principle (OCP)

O princípio Aberto/Fechado estabelece que componentes devem permitir extensão sem exigir modificações constantes em sua estrutura.

O uso de `AcaoCasa` permite adicionar novas estratégias de comportamento para casas do tabuleiro por meio de novas implementações da interface.

O executor trabalha com a abstração, em vez de depender diretamente de cada comportamento concreto.

### 4.3 Liskov Substitution Principle (LSP)

As implementações concretas das interfaces devem respeitar os contratos estabelecidos pelas abstrações.

As diferentes ações de casas podem ser utilizadas pelo executor por meio de `AcaoCasa`, mantendo o contrato de execução definido pela interface.

### 4.4 Dependency Inversion Principle (DIP)

O princípio da inversão de dependência recomenda que componentes dependam de abstrações em vez de implementações concretas sempre que apropriado.

O `ExecutorAcaoCasa` utiliza a interface `AcaoCasa`, permitindo que diferentes comportamentos sejam fornecidos sem alterar sua lógica de execução.

Da mesma forma, `CartaSorteOuReves` utiliza a abstração `EfeitoCarta`, em vez de depender diretamente de uma única implementação de efeito.

## 5. Princípios GRASP

### 5.1 Controller

O princípio Controller atribui a coordenação de operações do sistema a um objeto responsável por receber e encaminhar solicitações.

No projeto, `ControladorPartida` coordena operações como movimentação, compra de propriedades, negociação, resolução de dívidas, avaliação de falência e finalização de turnos.

### 5.2 Information Expert

O princípio Information Expert recomenda atribuir uma responsabilidade à classe que possui as informações necessárias para executá-la.

Exemplos:

- `Jogador` controla seu próprio saldo e sua posição.
- `Propriedade` conhece seu proprietário, valor de compra e aluguel.
- `Partida` conhece os jogadores, o estado e a ordem dos turnos.

### 5.3 High Cohesion

O princípio High Cohesion busca manter responsabilidades relacionadas dentro de uma mesma classe.

A divisão entre modelos, serviços, estratégias, fábricas, controladores e interface contribui para que cada componente tenha um conjunto de responsabilidades coerente.

### 5.4 Low Coupling

O princípio Low Coupling busca reduzir as dependências entre classes.

O uso de interfaces como `AcaoCasa` e `EfeitoCarta` reduz a dependência de implementações concretas e permite substituir comportamentos sem modificar os componentes que os utilizam.

### 5.5 Polymorphism

O princípio GRASP Polymorphism recomenda utilizar operações polimórficas para tratar comportamentos que variam conforme o tipo de objeto.

No FortunaBoard, as diferentes ações de casas e efeitos de cartas implementam interfaces comuns. O comportamento executado depende da implementação concreta recebida.

## 6. Organização arquitetural

O projeto separa o domínio, as regras de negócio, a coordenação e a interface gráfica.

- **Model:** representa os elementos e estados do jogo.
- **Service:** implementa operações e regras de negócio.
- **Strategy:** contém comportamentos intercambiáveis.
- **Factory:** concentra a criação de objetos.
- **Controller:** coordena o fluxo da partida.
- **View:** apresenta a interface gráfica Swing.

Essa organização aproxima o projeto de uma arquitetura em camadas com separação entre modelo, visão e controle.

## 7. Testes automatizados

O projeto utiliza JUnit para verificar o comportamento das classes e regras de negócio.

Os testes contemplam, entre outros aspectos:

- Operações de saldo dos jogadores.
- Movimentação pelo tabuleiro.
- Compra e aluguel de propriedades.
- Execução de ações das casas.
- Efeitos das cartas.
- Registro e resolução de dívidas.
- Negociação e falência.
- Encerramento e resumo da partida.
- Penalidade e liberação da prisão.

A execução completa pode ser realizada com:

```powershell
.\gradlew clean test
```

## 8. Considerações finais

A aplicação dos padrões e princípios contribuiu para estruturar o FortunaBoard de forma modular, extensível e testável.

O uso de Strategy e Factory Method, aliado ao polimorfismo, permite representar diferentes comportamentos sem concentrar toda a lógica em estruturas condicionais extensas.

Os princípios SOLID e GRASP orientaram a distribuição das responsabilidades e a organização das dependências, contribuindo para a manutenção e evolução do sistema.