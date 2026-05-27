# SmartSaldo API

API Spring Boot para organizacao financeira mensal, contas fixas, gastos diarios, dashboard e relatorios.

## Stack

- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA
- Flyway
- MySQL

## Banco de dados

A aplicacao usa a URL abaixo e cria o schema `smartsaldo` automaticamente quando o MySQL permite:

```yaml
spring.datasource.url: jdbc:mysql://localhost:3306/smartsaldo?createDatabaseIfNotExist=true
```

Usuario e senha padrao em `src/main/resources/application.yml`:

```yaml
username: root
password: root
```

Altere conforme seu ambiente local.

## Rodar

Com MySQL local instalado, ajuste `application.yml` se necessario e rode:

```bash
mvn spring-boot:run
```

Ou suba o MySQL com Docker:

```bash
docker compose up -d
mvn spring-boot:run
```

Base URL:

```text
http://localhost:8080/api
```

## Autenticacao

1. `POST /auth/register`
2. `POST /auth/login`
3. Use o token retornado no header:

```text
Authorization: Bearer <token>
```

## Endpoints v1

- `POST /auth/register`
- `POST /auth/login`
- `GET /auth/me`
- `GET|PUT /usuarios/me`
- `PATCH /usuarios/me/senha`
- CRUD de `/organizacoes-mensais`
- CRUD de `/contas-fixas`
- CRUD de `/gastos`
- CRUD de `/categorias`
- CRUD de `/formas-pagamento`
- `GET /dashboard/resumo-mensal?mes=5&ano=2026`
- `GET /relatorios/gastos-por-categoria?mes=5&ano=2026`
- `GET /relatorios/gastos-por-forma-pagamento?mes=5&ano=2026`
- `GET /relatorios/gastos-por-dia?mes=5&ano=2026`
- `GET /relatorios/gastos-por-semana?mes=5&ano=2026`
