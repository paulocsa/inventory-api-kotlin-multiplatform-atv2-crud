# Estocadão API

API REST de controle de estoque construída com **Kotlin + Ktor + Supabase**.

## Stack

- **Kotlin** — linguagem principal
- **Ktor** — framework HTTP (servidor Netty)
- **Supabase** — banco de dados PostgreSQL gerenciado via REST API
- **kotlinx.serialization** — serialização JSON

## Estrutura do projeto

```
inventory-api-kotlin-multiplatform/
├── .env                              ← credenciais (não commitado)
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
└── server/src/main/kotlin/com/estocadao/
    ├── Application.kt
    ├── models/
    │   ├── Product.kt
    │   └── StockItem.kt
    ├── routes/
    │   ├── ProductRoutes.kt
    │   └── StockRoutes.kt
    └── services/
        ├── SupabaseClient.kt
        ├── ProductService.kt
        └── StockService.kt
```

## Configuração

Crie um arquivo `.env` na raiz do projeto:

```env
SUPABASE_URL=https://<seu-projeto>.supabase.co
SUPABASE_KEY=<sua-anon-key>
PORT=8080
```

O servidor procura o `.env` automaticamente nos caminhos `.env`, `../.env` e `../../.env`, com fallback para variáveis de ambiente do sistema.

## Executando

```bash
./gradlew :server:run
```

O servidor sobe em `http://localhost:8080`.

## Testes

```bash
./gradlew :server:test
```

---

## Endpoints

Base URL: `http://localhost:8080`

### Geral

| Método | Rota | Descrição |
|--------|------|-----------|
| `GET` | `/` | Health check |

```bash
curl http://localhost:8080/
# Estocadão API rodando!
```

---

### Produtos — `/products`

#### GET /products
Retorna todos os produtos.

```bash
curl http://localhost:8080/products
```

```json
[
  {
    "id": "a624c0db-d590-4fe0-9a92-052067b9ac2c",
    "name": "Caneta Azul",
    "description": "Caneta esferográfica azul",
    "sku": "CAN-001",
    "category": "Papelaria",
    "created_at": "2026-05-18T15:23:25.580091",
    "updated_at": "2026-05-18T15:23:25.580091"
  }
]
```

#### GET /products/{id}
Retorna um produto pelo ID.

```bash
curl http://localhost:8080/products/a624c0db-d590-4fe0-9a92-052067b9ac2c
```

Retorna `404` se não encontrado.

#### POST /products
Cria um novo produto.

```bash
curl -X POST http://localhost:8080/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Caneta Azul",
    "sku": "CAN-001",
    "description": "Caneta esferográfica azul",
    "category": "Papelaria"
  }'
```

Campos obrigatórios: `name`, `sku`. Retorna `201 Created` com o produto criado.

#### PUT /products/{id}
Atualiza um produto existente.

```bash
curl -X PUT http://localhost:8080/products/a624c0db-d590-4fe0-9a92-052067b9ac2c \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Caneta Azul Atualizada",
    "sku": "CAN-001",
    "description": "Nova descrição",
    "category": "Papelaria"
  }'
```

Retorna `404` se não encontrado.

#### DELETE /products/{id}
Remove um produto.

```bash
curl -X DELETE http://localhost:8080/products/a624c0db-d590-4fe0-9a92-052067b9ac2c
```

Retorna `204 No Content`.

---

### Estoque — `/stock`

#### GET /stock
Retorna todos os itens de estoque.

```bash
curl http://localhost:8080/stock
```

```json
[
  {
    "id": "f33dfd16-b60a-4a4f-a6f0-378fdad51687",
    "product_id": "a624c0db-d590-4fe0-9a92-052067b9ac2c",
    "quantity": 50,
    "unit_price": 2.5,
    "location": "Prateleira A1",
    "updated_at": "2026-05-18T15:23:43.527476"
  }
]
```

#### GET /stock/summary
Retorna o resumo do estoque agrupado por produto (via view `stock_summary` do Supabase).

```bash
curl http://localhost:8080/stock/summary
```

```json
[
  {
    "product_id": "a624c0db-d590-4fe0-9a92-052067b9ac2c",
    "product_name": "Caneta Azul",
    "total_quantity": 50
  }
]
```

#### GET /stock/{id}
Retorna um item de estoque pelo ID.

```bash
curl http://localhost:8080/stock/f33dfd16-b60a-4a4f-a6f0-378fdad51687
```

Retorna `404` se não encontrado.

#### POST /stock
Cria um novo item de estoque.

```bash
curl -X POST http://localhost:8080/stock \
  -H "Content-Type: application/json" \
  -d '{
    "product_id": "a624c0db-d590-4fe0-9a92-052067b9ac2c",
    "quantity": 50,
    "unit_price": 2.50,
    "location": "Prateleira A1"
  }'
```

Campos obrigatórios: `product_id`, `quantity`. Retorna `201 Created` com o item criado.

#### PUT /stock/{id}
Atualiza um item de estoque existente.

```bash
curl -X PUT http://localhost:8080/stock/f33dfd16-b60a-4a4f-a6f0-378fdad51687 \
  -H "Content-Type: application/json" \
  -d '{
    "product_id": "a624c0db-d590-4fe0-9a92-052067b9ac2c",
    "quantity": 100,
    "unit_price": 2.50,
    "location": "Prateleira B2"
  }'
```

Retorna `404` se não encontrado.

#### DELETE /stock/{id}
Remove um item de estoque.

```bash
curl -X DELETE http://localhost:8080/stock/f33dfd16-b60a-4a4f-a6f0-378fdad51687
```

Retorna `204 No Content`.

---

## Modelos

### Product

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id` | `String` (UUID) | Gerado pelo Supabase |
| `name` | `String` | Nome do produto (obrigatório) |
| `sku` | `String` | Código SKU (obrigatório) |
| `description` | `String?` | Descrição opcional |
| `category` | `String?` | Categoria opcional |
| `created_at` | `String?` | Timestamp de criação |
| `updated_at` | `String?` | Timestamp de atualização |

### StockItem

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `id` | `String` (UUID) | Gerado pelo Supabase |
| `product_id` | `String` (UUID) | Referência ao produto (obrigatório) |
| `quantity` | `Int` | Quantidade em estoque (obrigatório) |
| `unit_price` | `Double?` | Preço unitário opcional |
| `location` | `String?` | Localização física opcional |
| `updated_at` | `String?` | Timestamp de atualização |

### StockSummary

| Campo | Tipo | Descrição |
|-------|------|-----------|
| `product_id` | `String` (UUID) | ID do produto |
| `product_name` | `String` | Nome do produto |
| `total_quantity` | `Long` | Quantidade total consolidada |

---

## Status codes

| Código | Situação |
|--------|----------|
| `200 OK` | Leitura ou atualização bem-sucedida |
| `201 Created` | Recurso criado com sucesso |
| `204 No Content` | Exclusão bem-sucedida |
| `400 Bad Request` | Parâmetro inválido na requisição |
| `404 Not Found` | Recurso não encontrado |
| `500 Internal Server Error` | Erro inesperado (mensagem incluída no corpo) |
