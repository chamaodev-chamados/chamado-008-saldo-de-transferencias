# Arquitetura

Aplicação Spring Boot em camadas, com banco H2 em memória.

## Pacotes

Tudo está em `com.cofrinho.banco`:

| Pacote | Responsabilidade |
|---|---|
| `controller` | Recebe as requisições HTTP e devolve as respostas. Não tem regra de negócio |
| `service` | Regras de negócio e coordenação das operações |
| `repository` | Acesso ao banco (interfaces Spring Data JPA) |
| `entity` | Entidades JPA: `Account`, `Transfer`, `StatementEntry` e o enum `EntryType` |
| `dto` | Objetos de entrada e saída da API |
| `exception` | Exceções de negócio e o tratamento global de erros |
| `config` | Relógio da aplicação (`Clock`) |

## Serviços

| Classe | O que faz |
|---|---|
| `AccountService` | Abre contas, deposita, consulta conta e extrato |
| `TransferService` | Valida e executa transferências |
| `DailyLimitService` | Confere o limite diário a partir das transferências do dia |
| `StatementService` | Grava e lista os lançamentos do extrato |

## Modelo de dados

```
Account (1) ────< StatementEntry (N)
  id                id, account_id
  holderName        type (DEPOSIT | TRANSFER_IN | TRANSFER_OUT)
  balance           amount, balanceAfter, createdAt
  dailyTransferLimit
  createdAt

Account (1) ────< Transfer (N) >──── (1) Account
   origem           id, amount, createdAt     destino
```

## Fluxo de uma transferência

```
POST /transfers
  -> TransferController
     -> TransferService
          valida valor e contas
          AccountService: carrega origem e destino
          confere o saldo
          DailyLimitService: soma o que a origem já enviou hoje
          grava a Transfer, debita, credita
          StatementService: um lançamento para cada conta
     <- TransferResponse (201)
```

Exceções de negócio viram JSON de erro no `GlobalExceptionHandler`.

## Endpoints

| Método | Rota | O que faz |
|---|---|---|
| POST | `/accounts` | Abre uma conta (`holderName`, `initialDeposit`, `dailyTransferLimit`) |
| GET | `/accounts/{id}` | Detalha a conta e o saldo |
| POST | `/accounts/{id}/deposits` | Deposita (`amount`) |
| GET | `/accounts/{id}/statement` | Extrato |
| POST | `/transfers` | Transfere (`sourceAccountId`, `targetAccountId`, `amount`) |
| GET | `/transfers/{id}` | Detalha uma transferência |

## Testes

- `BankingFlowTest`: regras de negócio, uma requisição de cada vez.
- `SimultaneousOperationsTest`: pares de requisições simultâneas.

## Dados iniciais

O arquivo `src/main/resources/data.sql` cria 3 contas. Os testes criam as próprias contas.
