# FinTrack API

API REST para controlar receitas, despesas e categorias por usuário. O projeto usa Java 21, Spring Boot, Spring Security, JWT, Spring Data JPA, PostgreSQL e Flyway.

## Requisitos

- Java 21
- Docker com Docker Compose

## Executar localmente

1. Copie `.env.example` para `.env` e ajuste as credenciais locais. O arquivo `.env` não deve ser versionado.
2. Inicie o PostgreSQL:

   ```bash
   docker compose up -d database
   ```

3. Inicie a API:

   ```bash
   ./mvnw spring-boot:run
   ```

No Windows, use `.\mvnw.cmd spring-boot:run`. O Flyway aplica as migrations ao iniciar.

## Testes

Com o banco do Compose em execução, rode:

```bash
./mvnw test
```

No Windows, use `.\mvnw.cmd test`. O GitHub Actions executa a mesma suíte com PostgreSQL.

## Autenticação

Registre-se em `POST /auth/register` e faça login em `POST /auth/login`. Use o token retornado no cabeçalho das rotas protegidas:

```text
Authorization: Bearer <token>
```

O segredo JWT é configurado por `JWT_SECRET` e precisa ter pelo menos 32 bytes para HS256. Use um valor aleatório próprio fora do ambiente local/CI.

## Documentação Swagger

Com a aplicação em execução, acesse:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Especificação OpenAPI: `http://localhost:8080/v3/api-docs`

## Rotas

| Método | Rota | Descrição |
| --- | --- | --- |
| `POST` | `/auth/register` | Cadastra usuário |
| `POST` | `/auth/login` | Autentica e retorna JWT |
| `GET` | `/users/me` | Consulta o usuário autenticado |
| `PUT` | `/users/me` | Atualiza o nome |
| `DELETE` | `/users/me` | Exclui usuário sem categorias ou transações |
| `GET` | `/categories` | Lista categorias |
| `POST` | `/categories` | Cria categoria |
| `PUT` | `/categories/{id}` | Atualiza categoria |
| `DELETE` | `/categories/{id}` | Exclui categoria sem transações |
| `GET` | `/transactions` | Lista transações; aceita `start` e `end` no formato `YYYY-MM-DD` |
| `POST` | `/transactions` | Cria transação |
| `PUT` | `/transactions/{id}` | Atualiza transação |
| `DELETE` | `/transactions/{id}` | Exclui transação |
| `GET` | `/reports?start=YYYY-MM-DD&end=YYYY-MM-DD` | Consulta totais e saldo no intervalo |
| `GET` | `/reports/total?start=YYYY-MM-DD&end=YYYY-MM-DD&type=EXPENSE` | Agrupa valores por categoria |

As datas `start` e `end` de transações devem ser informadas juntas; sem ambas, a API lista todas as transações. O início do intervalo deve ser anterior ou igual ao fim.

Erros de validação, autenticação e regras de negócio usam o formato `{ "status": 400, "message": "..." }`. Dados inválidos retornam `400`, recursos inexistentes `404` e conflitos (como excluir categoria com transações) `409`.

## Exemplos

Cadastro:

```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Thiago","email":"thiago@example.com","password":"senha-segura-123"}'
```

Login:

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"thiago@example.com","password":"senha-segura-123"}'
```

Com o token recebido no login:

```bash
curl -X POST http://localhost:8080/categories \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Alimentação"}'
```
