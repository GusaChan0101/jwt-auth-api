# jwt-auth-api

> A stateless authentication REST API built with **Spring Boot 3** and **Spring Security**, issuing short-lived JWT access tokens and long-lived refresh tokens (HS256). In-memory H2 database, so it runs with zero external dependencies.

![CI](https://github.com/GusaChan0101/jwt-auth-api/actions/workflows/ci.yml/badge.svg)

---

## English

### What it is

`jwt-auth-api` is a compact, production-shaped reference for token-based authentication:

- **Registration** with BCrypt-hashed passwords and bean-validated input.
- **Login** returning a pair of JWTs: a short-lived *access token* (15 min) and a longer-lived *refresh token* (7 days).
- **Refresh** that exchanges a refresh token for a new access token — and refuses to let an access token stand in for a refresh token (or vice-versa) via a `type` claim.
- **Stateless** security: no server-side sessions, `SessionCreationPolicy.STATELESS`, a `OncePerRequestFilter` that validates the Bearer token on every request, and JSON error bodies (never stack traces).
- **Role-based** authorization: `/api/admin` requires `ROLE_ADMIN`.

### Auth flow (access vs refresh)

```
  Client                                 API
    │   POST /api/auth/register           │
    │────────────────────────────────────►  store user (BCrypt), role USER
    │            201 { username, roles }  │
    │                                     │
    │   POST /api/auth/login              │
    │────────────────────────────────────►  verify BCrypt hash
    │   200 { accessToken(15m, type=ACCESS),
    │         refreshToken(7d, type=REFRESH) }
    │                                     │
    │   GET /api/me                       │
    │   Authorization: Bearer <access>    │
    │────────────────────────────────────►  filter verifies signature + type=ACCESS
    │            200 { username, roles }  │
    │                                     │
    │   ... access token expires ...      │
    │   POST /api/auth/refresh            │
    │   { refreshToken }                  │
    │────────────────────────────────────►  verify signature + type=REFRESH
    │   200 { new accessToken, ... }      │
```

An **access token** is sent on every protected request and is deliberately short-lived to limit the blast radius if it leaks. A **refresh token** lives longer, is sent only to `/api/auth/refresh`, and is the only token that can mint new access tokens. Because each token carries a `type` claim, presenting one where the other is expected is rejected with `401`.

### Endpoints

| Method | Path                 | Auth            | Description                                           | Success |
|--------|----------------------|-----------------|-------------------------------------------------------|---------|
| POST   | `/api/auth/register` | none            | Create a user (role `USER`). Duplicate → 409.         | 201     |
| POST   | `/api/auth/login`    | none            | Verify credentials, return access + refresh tokens.   | 200     |
| POST   | `/api/auth/refresh`  | refresh token   | Exchange a refresh token for a new access token.      | 200     |
| GET    | `/api/me`            | access token    | Current user's username and roles.                    | 200     |
| GET    | `/api/admin`         | access + ADMIN  | Admin-only resource. Plain `USER` → 403.              | 200     |

Error responses share one JSON shape:

```json
{ "timestamp": "2026-12-22T00:00:00Z", "status": 401, "error": "Unauthorized", "message": "..." }
```

### Build & run

Requires JDK 17+. Uses the bundled Maven Wrapper — no local Maven needed.

```bash
# run the test suite
./mvnw -B verify

# start the API on http://localhost:8080
./mvnw spring-boot:run
```

A default admin user (`admin` / `admin12345`) is seeded on startup for convenience — **change it in any real deployment**.

### curl examples

```bash
# 1. Register
curl -s -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"password123"}'

# 2. Login — capture tokens
curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"password123"}'
# => { "accessToken":"...", "refreshToken":"...", "tokenType":"Bearer", "expiresIn":900 }

ACCESS="<accessToken from above>"
REFRESH="<refreshToken from above>"

# 3. Call a protected endpoint
curl -s http://localhost:8080/api/me -H "Authorization: Bearer $ACCESS"

# 4. Refresh the access token
curl -s -X POST http://localhost:8080/api/auth/refresh \
  -H 'Content-Type: application/json' \
  -d "{\"refreshToken\":\"$REFRESH\"}"

# 5. Admin resource (as the seeded admin)
ADMIN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin12345"}' | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')
curl -s http://localhost:8080/api/admin -H "Authorization: Bearer $ADMIN"
```

### Security notes

- **BCrypt** — passwords are stored only as BCrypt hashes; the clear-text value never touches the database.
- **Stateless JWT** — no server-side session store; every request is authenticated from the Bearer token alone, which scales horizontally and simplifies deployment.
- **Token types** — a `type` claim (`ACCESS` / `REFRESH`) prevents a refresh token from being used as an access token and vice-versa.
- **Short-lived access tokens** — 15 minutes by default, limiting exposure if a token leaks; refresh tokens (7 days) are only accepted at the refresh endpoint.
- **Configurable secret via env** — the HS256 signing secret and token lifetimes come from `application.properties` and are overridable by environment variables (`SECURITY_JWT_SECRET`, `SECURITY_JWT_ACCESS_TTL`, `SECURITY_JWT_REFRESH_TTL`). The secret must be at least 32 bytes; the app fails fast otherwise.
- **No leaked internals** — all errors return a uniform JSON body, never a stack trace.

### Configuration

| Property                                   | Env var                          | Default (dev)            |
|--------------------------------------------|----------------------------------|--------------------------|
| `security.jwt.secret`                      | `SECURITY_JWT_SECRET`            | dev placeholder (32B)    |
| `security.jwt.access-token-ttl-seconds`    | `SECURITY_JWT_ACCESS_TTL`        | `900` (15 min)           |
| `security.jwt.refresh-token-ttl-seconds`   | `SECURITY_JWT_REFRESH_TTL`       | `604800` (7 days)        |
| `security.seed.admin-username`             | `SECURITY_SEED_ADMIN_USERNAME`   | `admin`                  |
| `security.seed.admin-password`             | `SECURITY_SEED_ADMIN_PASSWORD`   | `admin12345`             |

### Tech stack

Spring Boot 3.3 · Spring Security · Spring Data JPA · H2 (in-memory) · jjwt 0.12 · Bean Validation · JUnit 5 + MockMvc · Java 17 · Maven Wrapper.

---

## Português

### O que é

`jwt-auth-api` é uma API REST de autenticação *stateless* com **Spring Boot 3** e **Spring Security**, pensada como peça de portfólio em engenharia de segurança:

- **Registro** com senhas em hash **BCrypt** e validação dos campos de entrada.
- **Login** devolvendo dois JWTs: um *access token* de vida curta (15 min) e um *refresh token* de vida mais longa (7 dias).
- **Refresh** que troca o refresh token por um novo access token — e recusa usar um access token como refresh (e vice-versa) por meio de uma claim `type`.
- Segurança **stateless**: sem sessão no servidor, `SessionCreationPolicy.STATELESS`, um `OncePerRequestFilter` que valida o Bearer token em toda requisição e respostas de erro em JSON (nunca stack trace).
- Autorização **por papel**: `/api/admin` exige `ROLE_ADMIN`.

### Fluxo de autenticação (access vs refresh)

O **access token** acompanha toda requisição protegida e é propositalmente curto, para reduzir o impacto caso vaze. O **refresh token** dura mais, é enviado apenas para `/api/auth/refresh` e é o único capaz de gerar novos access tokens. Como cada token carrega a claim `type`, apresentar um no lugar do outro resulta em `401`. (Veja o diagrama na seção em inglês acima.)

### Endpoints

| Método | Rota                 | Autenticação     | Descrição                                               | Sucesso |
|--------|----------------------|------------------|---------------------------------------------------------|---------|
| POST   | `/api/auth/register` | nenhuma          | Cria usuário (papel `USER`). Duplicado → 409.           | 201     |
| POST   | `/api/auth/login`    | nenhuma          | Valida credenciais, retorna access + refresh tokens.    | 200     |
| POST   | `/api/auth/refresh`  | refresh token    | Troca o refresh token por um novo access token.         | 200     |
| GET    | `/api/me`            | access token     | Usuário atual: username e papéis.                       | 200     |
| GET    | `/api/admin`         | access + ADMIN   | Recurso exclusivo de admin. `USER` comum → 403.         | 200     |

### Build & execução

Requer JDK 17+. Usa o Maven Wrapper incluído — não precisa de Maven instalado.

```bash
./mvnw -B verify          # roda os testes
./mvnw spring-boot:run    # sobe a API em http://localhost:8080
```

Um usuário admin padrão (`admin` / `admin12345`) é criado na inicialização por conveniência — **troque em qualquer ambiente real**. Os exemplos de `curl` estão na seção em inglês acima.

### Notas de segurança

- **BCrypt** — a senha é guardada apenas como hash; o texto puro nunca chega ao banco.
- **JWT stateless** — sem store de sessão no servidor; cada requisição é autenticada só pelo token, o que escala horizontalmente.
- **Tipos de token** — a claim `type` (`ACCESS` / `REFRESH`) impede usar um token no lugar do outro.
- **Access token curto** — 15 min por padrão; refresh tokens (7 dias) só são aceitos no endpoint de refresh.
- **Segredo via variável de ambiente** — segredo HS256 e tempos de expiração vêm do `application.properties` e podem ser sobrescritos por env vars. O segredo precisa ter no mínimo 32 bytes, senão a aplicação falha na inicialização.

---

## License

[MIT](LICENSE) © 2026 GusaChan0101
