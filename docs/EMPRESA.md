# Cofrinho

O Cofrinho é um banco digital voltado a quem está começando a guardar dinheiro. Tem cerca de 40 mil contas, sem agências: tudo acontece pelo aplicativo, que conversa com este sistema.

## O que o sistema faz

- Abre **contas**, com um depósito inicial opcional.
- Recebe **depósitos**.
- Faz **transferências** entre contas do próprio Cofrinho, respeitando o saldo e o limite diário.
- Mostra o **extrato**, com o saldo após cada lançamento.

## Regras

- Valores são positivos e têm no máximo duas casas decimais.
- Não existe cheque especial: o saldo nunca fica abaixo de zero.
- Cada conta tem um limite diário de transferências enviadas (padrão: R$ 5.000,00). O dia vira à meia-noite de São Paulo.

## Vocabulário

| Termo | Significado |
|---|---|
| Conta (`Account`) | Conta de um cliente, com saldo e limite diário |
| Transferência (`Transfer`) | Envio de dinheiro de uma conta para outra |
| Lançamento (`StatementEntry`) | Linha do extrato: depósito, saída ou entrada |
| Saldo após (`balanceAfter`) | Saldo da conta logo depois do lançamento |
| Conciliação | Conferência diária entre o dinheiro que entrou e a soma dos saldos |

## Quem usa

Os clientes pelo aplicativo e a equipe de conciliação, liderada por Renato Siqueira.
