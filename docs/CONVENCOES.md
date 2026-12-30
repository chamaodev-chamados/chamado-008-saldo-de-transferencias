# Convenções

## Código

- Código e nomes de classes, métodos e variáveis em **inglês**. Documentação em português.
- Pacotes por camada (`controller`, `service`, `repository`, `entity`, `dto`, `exception`).
- DTOs terminam em `Request` ou `Response` e são `record` (o erro da API é o `ApiError`).
- Valores em dinheiro são `BigDecimal` com duas casas.
- O horário vem do `Clock` injetado.
- Injeção de dependências pelo **construtor**, sem `@Autowired` em campos de classes de produção.
- Controllers não contêm regra de negócio.

## Erros

Regras de negócio violadas lançam `BusinessRuleException` (resposta **409**). Recursos inexistentes lançam `ResourceNotFoundException` (resposta **404**). O formato da resposta de erro é sempre:

```json
{ "status": 404, "message": "Conta não encontrada." }
```

## Testes

- JUnit 5 e AssertJ.
- Nome no formato `metodo_shouldComportamento`, por exemplo `deposit_shouldIncreaseBalance`.
- Cada teste cria os próprios dados e não depende da ordem de execução.

## Commits

Estilo Conventional Commits, em inglês: `fix: ...`, `feat: ...`, `test: ...`, `docs: ...`.
