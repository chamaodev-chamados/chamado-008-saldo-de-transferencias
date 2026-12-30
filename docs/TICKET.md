# Chamado 008: Saldo não bate depois de transferências ao mesmo tempo

| | |
|---|---|
| **ID** | 008 |
| **Tipo** | Bug |
| **Nível** | Difícil |
| **Prioridade** | Crítica |
| **Aberto por** | Renato Siqueira, responsável pela conciliação |

## Contexto

Aqui é o Renato, da conciliação. Todo fim de dia eu somo o dinheiro que entrou no Cofrinho e comparo com a soma dos saldos. Desde que lançamos o pagamento agendado, que dispara várias transferências no mesmo instante, a conta não fecha.

Um cliente nos mostrou um extrato com duas saídas seguidas em que o "saldo após" da segunda ignorava a primeira. O dinheiro chegou nos dois destinos, mas só saiu uma vez da origem. Isso é prejuízo para o banco, e o contrário (cliente que perde um valor recebido) é ainda pior.

## Descrição

**O que está acontecendo**

Quando duas operações atingem a mesma conta quase no mesmo instante, o saldo final e o extrato ficam errados. Uma de cada vez, tudo funciona.

**Passos para reproduzir**

1. Suba a aplicação (`./mvnw spring-boot:run`).
2. Anote o saldo da conta `1`: `GET /accounts/1`.
3. Dispare ao mesmo tempo duas transferências saindo dela:
   `POST /transfers` com `{"sourceAccountId": 1, "targetAccountId": 2, "amount": 100}` e com `{"sourceAccountId": 1, "targetAccountId": 3, "amount": 30}`.
4. Consulte o saldo e o extrato (`GET /accounts/1/statement`).

Na mão é difícil acertar o instante. O teste `SimultaneousOperationsTest` reproduz essa situação e outras parecidas sempre da mesma forma.

**Comportamento esperado:** o saldo diminui 130.

**Comportamento observado:** às vezes o saldo diminui só 100 ou só 30, embora os dois destinos recebam o dinheiro.

## Critérios de aceite

- **CA-01:** depois de operações simultâneas, o saldo de cada conta reflete **todas** as operações aceitas (transferências enviadas, recebidas e depósitos).
- **CA-02:** o "saldo após" de cada lançamento do extrato é coerente com os demais: não há dois lançamentos partindo do mesmo saldo anterior.
- **CA-03:** o saldo nunca fica negativo. Se o saldo só cobre uma de duas transferências simultâneas, uma é aceita e a outra é recusada com **409**.
- **CA-04:** o limite diário de transferências vale também para pedidos simultâneos, com a recusa em **409**.
- **CA-05:** uma operação válida não é recusada nem devolve erro só porque coincidiu com outra. Isso inclui duas contas transferindo uma para a outra ao mesmo tempo, que também não podem travar o sistema.
- **CA-06:** todos os testes passam, inclusive `simultaneousOperations_shouldKeepBalancesAndStatementsConsistent`, em 10 execuções seguidas.

## Fora de escopo

- Não mude os endpoints, os formatos de requisição e resposta nem os códigos de status.
- Não mude as regras de negócio (valor mínimo, casas decimais, valor do limite).
- Não troque o banco de dados nem as versões das dependências.
- Não é preciso tratar várias instâncias da aplicação ao mesmo tempo, mas explique no ADR pedido em "Restrições" se a sua solução continuaria funcionando nesse caso.

## Restrições

- Não apague nem enfraqueça testes, e não altere os arquivos em `src/test` para fazê-los passar. O teste observa o SQL enviado às tabelas, então mantenha os nomes delas.
- Se mais de um caminho resolver, a escolha é sua: registre em um ADR novo o que escolheu, o que descartou e por quê.
- Prazo fictício: o pagamento agendado está suspenso até a correção entrar.

<details>
<summary>Precisa de uma pista?</summary>

Desenhe em duas colunas, passo a passo, o que cada uma de duas requisições simultâneas lê do banco e o que grava. Em que momento o que uma delas leu deixa de ser verdade? E em que momento, exatamente, a gravação de uma passa a ser visível para a outra?

Depois de ter uma ideia, confira se ela vale para **todos** os caminhos que mexem em saldo, não só para o que aparece no título.

</details>
