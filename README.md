# Cofrinho: contas e transferências

O **Cofrinho** é um banco digital para quem quer juntar dinheiro sem complicação. Este sistema cuida das contas, dos depósitos, das transferências e do extrato.

> Este repositório é um **chamado** do [Chama o Dev](https://github.com/obrenoxs/chama-o-dev): um problema de uma empresa fictícia para você resolver como em um trabalho real.

## Como rodar

```bash
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080` com um banco H2 em memória, já populado com três contas. É preciso ter o **JDK 25**.

## Como testar

```bash
./mvnw test
```

## Como começar o chamado

Leia **[`docs/TICKET.md`](docs/TICKET.md)**.

Para se situar no código, os documentos de apoio são:
[`docs/EMPRESA.md`](docs/EMPRESA.md), [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md) e [`docs/CONVENCOES.md`](docs/CONVENCOES.md).

## Como entregar

1. Clique em **Use this template** e crie um repositório **seu** a partir deste.
2. Resolva o chamado e faça `push` no branch principal.
3. Confira se o workflow **CI** ficou verde na aba *Actions* do seu repositório.
4. Informe o link do seu repositório na plataforma Chama o Dev.
