# toolsJava

API REST em **Java 17 + Spring Boot 3.3** para processamento de pagamentos com
cartão. O projeto segue uma **arquitetura limpa em camadas** (Controller →
Service → Repository) e aplica o padrão **Strategy** para decidir a regra de
autorização de acordo com a forma de pagamento (à vista, parcelado loja ou
parcelado emissor).

---


## Stack e requisitos

- **Java 17**
- **Maven 3.9+**
- **Spring Boot 3.3.4**
  - `spring-boot-starter-web` — API REST
  - `spring-boot-starter-validation` — validação
  - `spring-boot-starter-test` — JUnit 5, Mockito, AssertJ, MockMvc
- Persistência **em memória** (`ConcurrentHashMap`), sem banco de dados.

## Como executar

```bash
cd toolsJava
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

Para rodar os testes:

```bash
./mvnw test
```

---

## Estrutura do projeto

```
toolsJava/
└── src/
    ├── main/java/com/toolsjava/
    │   ├── ToolsJavaApplication.java
    │   ├── controller/      # Camada REST
    │   │   └── PagamentoController.java
    │   ├── service/         # Regras de negócio
    │   │   ├── PagamentoService.java
    │   │   └── strategy/    # Strategy Pattern
    │   │       ├── ProcessadorPagamento.java          (interface)
    │   │       ├── AvistaProcessador.java
    │   │       ├── ParceladoLojaProcessador.java
    │   │       └── ParceladoEmissorProcessador.java
    │   ├── repository/      # Persistência em memória
    │   │   └── PagamentoRepository.java
    │   ├── model/           # Entidades de domínio
    │   │   ├── Pagamento.java
    │   │   ├── Descricao.java
    │   │   ├── FormaPagamento.java
    │   │   ├── TipoFormaPagamento.java   (enum)
    │   │   └── StatusTransacao.java      (enum)
    │   ├── dto/             # DTOs de entrada/saída
    │   │   ├── PagamentoRequest/Response.java
    │   │   ├── TransacaoRequest/Response.java
    │   │   ├── DescricaoRequest/Response.java
    │   │   └── FormaPagamentoRequest/Response.java
    │   └── exception/       # Exceções e handler global
    │       ├── DadosInvalidosException.java
    │       ├── PagamentoNaoEncontradoException.java
    │       ├── ErroResponse.java
    │       └── GlobalExceptionHandler.java
    └── test/java/com/toolsjava/
        ├── controller/PagamentoControllerTest.java
        ├── service/PagamentoServiceTest.java
        └── service/strategy/
            ├── AvistaProcessadorTest.java
            ├── ParceladoLojaProcessadorTest.java
            └── ParceladoEmissorProcessadorTest.java
```

---

## Endpoints da API

| Método | Rota                        | Descrição                                     | Status OK |
|--------|-----------------------------|-----------------------------------------------|-----------|
| POST   | `/pagamentos`               | Cria um novo pagamento                        | `201`     |
| GET    | `/pagamentos`               | Lista todos os pagamentos                     | `200`/`204` |
| GET    | `/pagamentos/{id}`          | Busca um pagamento pelo id                    | `200`     |
| POST   | `/pagamentos/{id}/estorno`  | Cancela (estorna) um pagamento                | `200`     |

### Exemplo de requisição — `POST /pagamentos`

```json
{
  "transacao": {
    "cartao": "4444********1234",
    "id": "100023568900001",
    "descricao": {
      "valor": "500.50",
      "dataHora": "01/05/2021 18:30:00",
      "estabelecimento": "PetShop Mundo cão"
    },
    "formaPagamento": {
      "tipo": "AVISTA",
      "parcelas": "1"
    }
  }
}
```

### Exemplo de resposta — `201 Created`

```json
{
  "transacao": {
    "cartao": "4444********1234",
    "id": "100023568900001",
    "descricao": {
      "valor": 500.50,
      "dataHora": "01/05/2021 18:30:00",
      "estabelecimento": "PetShop Mundo cão",
      "nsu": "1234567890",
      "codigoAutorizacao": "147258369",
      "status": "AUTORIZADO"
    },
    "formaPagamento": {
      "tipo": "AVISTA",
      "parcelas": 1
    }
  }
}
```

---

## Regras de negócio

Após a validação, o `PagamentoService` delega para um **processador** (Strategy)
escolhido de acordo com o `tipo` informado. O processador retorna um
`StatusTransacao` que pode ser `AUTORIZADO`, `NEGADO` ou `CANCELADO`.

Em **todas** as transações processadas o serviço gera:

- `nsu` — número sequencial único (sempre preenchido).
- `codigoAutorizacao` — **somente** quando o status é `AUTORIZADO`.

### O que faz um pagamento ser NEGADO

Um pagamento é persistido com `status = NEGADO` quando a forma de pagamento é
válida (ou seja, não caiu em exceção), mas a quantidade de parcelas viola a
regra do processador correspondente. Nesse caso:

- a resposta HTTP ainda é **`201 Created`** (a transação foi registrada);
- `descricao.status` vem como `"NEGADO"`;
- `descricao.nsu` é gerado;
- `descricao.codigoAutorizacao` fica `null` (não há autorização).

Regras que provocam `NEGADO`:

| Tipo (`formaPagamento.tipo`) | Parcelas aceitas | Parcelas que NEGAM a transação |
|------------------------------|------------------|--------------------------------|
| `AVISTA`                     | exatamente `1`   | `null`, `0`, `2+`              |
| `PARCELADO LOJA`             | de `2` a `12`    | `null`, `< 2` ou `> 12`        |
| `PARCELADO EMISSOR`          | de `2` a `18`    | `null`, `< 2` ou `> 18`        |

Origem no código:

- `AvistaProcessador` — nega se `parcelas == null || parcelas != 1`.
- `ParceladoLojaProcessador` — nega se fora do intervalo `[2, 12]`.
- `ParceladoEmissorProcessador` — nega se fora do intervalo `[2, 18]`.

> Um pagamento `NEGADO` **não pode ser estornado** — a tentativa dispara
> `DadosInvalidosException` e retorna `400 Bad Request`.

### O que faz um pagamento ser AUTORIZADO

A transação recebe `status = AUTORIZADO` quando:

1. Passa por todas as validações de entrada do `PagamentoService`.
2. Existe um `ProcessadorPagamento` registrado para o `tipo` informado.
3. A quantidade de parcelas está dentro do intervalo aceito pelo processador.

Nesse cenário, `codigoAutorizacao` é gerado aleatoriamente e retornado no
payload.

### Estorno (CANCELADO)

`POST /pagamentos/{id}/estorno` altera o status para `CANCELADO`:

- `AUTORIZADO` → `CANCELADO` (persiste e retorna `200`).
- `CANCELADO` → permanece `CANCELADO` (idempotente, **não** chama `salvar`).
- `NEGADO` → lança `DadosInvalidosException` (`400`).
- `id` inexistente → lança `PagamentoNaoEncontradoException` (`404`).

---

## Tratamento de exceções

O projeto usa exceções de negócio **customizadas** (estendem
`RuntimeException`) tratadas em um **handler global** (`@RestControllerAdvice`)
que padroniza a resposta HTTP no formato:

```json
{ "status": 400, "mensagem": "id da transação é obrigatório" }
```

### Exceções e quando são lançadas

| Exceção                              | Onde é lançada                                             | Motivo / mensagem                                                    | HTTP |
|--------------------------------------|------------------------------------------------------------|----------------------------------------------------------------------|------|
| `DadosInvalidosException`            | `PagamentoService#processar` — `id` nulo ou vazio          | `"id da transação é obrigatório"`                                    | 400  |
| `DadosInvalidosException`            | `PagamentoService#processar` — `id` já existente           | `"Já existe um pagamento com o id {id}"`                             | 400  |
| `DadosInvalidosException`            | `PagamentoService#processar` — sem `formaPagamento`        | `"formaPagamento é obrigatorio"`                                     | 400  |
| `DadosInvalidosException`            | `PagamentoService#processar` — sem `descricao`             | `"Descrição é obrigatorio"`                                          | 400  |
| `DadosInvalidosException`            | `PagamentoService#processar` — tipo sem processador        | `"Tipo de forma de pagamento não suportado: {tipo}"`                 | 400  |
| `DadosInvalidosException`            | `PagamentoService#estornar` — pagamento com status `NEGADO`| `"Não é possível estornar um pagamento com status NEGADO"`           | 400  |
| `PagamentoNaoEncontradoException`    | `PagamentoService#buscarPorId` / `#estornar`               | `"Pagamento não encontrado para o id: {id}"`                         | 404  |
| `IllegalArgumentException`           | `TipoFormaPagamento#fromValor` — string fora do enum       | `"Tipo de forma de pagamento invalido: {valor}"`                     | 400  |
| `HttpMessageNotReadableException`    | Spring, quando o JSON do body é inválido                   | `"Requisição inválida: {detalhe}"`                                   | 400  |

### Fluxo de mapeamento no `GlobalExceptionHandler`

```java
@ExceptionHandler(PagamentoNaoEncontradoException.class) -> 404
@ExceptionHandler(DadosInvalidosException.class)         -> 400
@ExceptionHandler(HttpMessageNotReadableException.class) -> 400 ("Requisição inválida: ...")
@ExceptionHandler(IllegalArgumentException.class)        -> 400
```

Todas produzem um corpo `ErroResponse(status, mensagem)` coerente, o que
**desacopla** o Controller das regras de tradução erro → HTTP.

---

### 2. Validação semântica de negócio (no `PagamentoService`)

Ocorre **antes** de acionar o Strategy, garantindo que nenhum dado
inconsistente chegue às regras de autorização:

```java
if (pagamento.getId() == null || pagamento.getId().isBlank()) { ... }
if (pagamentoRepository.existePorId(pagamento.getId()))         { ... }
if (pagamento.getFormaPagamento() == null)                      { ... }
if (pagamento.getDescricao() == null)                           { ... }
if (processadoresPorTipo.get(tipo) == null)                     { ... }
```

Cada falha lança `DadosInvalidosException`, interrompe o fluxo e **não**
persiste a transação.
---

## Design Pattern: Strategy

O padrão **Strategy** encapsula cada regra de autorização em uma classe
separada, permitindo adicionar novas formas de pagamento sem alterar o
`PagamentoService` (princípio **aberto/fechado**).

### Contrato

```java
public interface ProcessadorPagamento {
    TipoFormaPagamento getTipoSuportado();
    StatusTransacao processar(Pagamento pagamento);
}
```

### Implementações

| Classe                         | `tipoSuportado`       | Regra                         |
|--------------------------------|------------------------|-------------------------------|
| `AvistaProcessador`            | `AVISTA`              | `parcelas == 1`               |
| `ParceladoLojaProcessador`     | `PARCELADO_LOJA`      | `2 <= parcelas <= 12`         |
| `ParceladoEmissorProcessador`  | `PARCELADO_EMISSOR`   | `2 <= parcelas <= 18`         |


