# ADR 0001: Saldo gravado na conta

**Status:** aceito

## Contexto

O aplicativo consulta o saldo o tempo todo. Somar todos os lançamentos de uma conta a cada consulta ficaria mais caro a cada mês.

## Decisão

Guardar o saldo atual em `Account.balance` e atualizá-lo na mesma transação que grava o lançamento no extrato. O extrato registra o saldo após cada lançamento.

## Consequências

- A consulta de saldo é uma leitura simples.
- Saldo e extrato precisam ser mantidos coerentes por quem escreve.
- A conciliação diária compara os dois para detectar divergências.
