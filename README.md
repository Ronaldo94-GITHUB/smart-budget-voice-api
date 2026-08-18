# Smart Budget Voice API

API inteligente de orcamento financeiro desenvolvida com
Java 21, Spring Boot, Spring AI e Gemini.

O projeto executa operacoes financeiras por texto ou por voz
usando Tool Calling.

## Recursos

- Cadastro de receitas e despesas
- Consulta de saldo
- Orcamento mensal por categoria
- Chat em linguagem natural
- Speech-to-Text
- Text-to-Speech
- Tool Calling com funcoes Java reais
- H2 no profile `dev`
- PostgreSQL no profile `prod`
- Swagger / OpenAPI
- Spring Boot Actuator
- Docker e Docker Compose
- Testes automatizados
- GitHub Actions

## Fluxo principal

```text
Audio
  |
  v
Gemini Speech-to-Text
  |
  v
Spring AI ChatClient
  |
  v
Tool Calling
  |
  +--> TransactionTools
  +--> BudgetTools
  |
  v
Services
  |
  v
Spring Data JPA
  |
  +--> H2
  +--> PostgreSQL
  |
  v
Resposta textual
  |
  v
Gemini Text-to-Speech
  |
  v
WAV
```

## Tecnologias

- Java 21
- Spring Boot 4.1
- Spring AI 2.0
- Gemini API
- Spring Data JPA
- H2
- PostgreSQL
- Maven
- Springdoc OpenAPI
- Docker
- GitHub Actions

## Endpoints

### Transacoes

- `POST /api/transactions`
- `GET /api/transactions`
- `GET /api/transactions/{id}`
- `GET /api/transactions/balance`

### Orcamentos

- `POST /api/budgets`
- `GET /api/budgets`
- `GET /api/budgets/status`

### Inteligencia Artificial

- `POST /api/ai/chat`

Exemplo:

```json
{
  "message": "Gastei 80 reais no supermercado."
}
```

### Voz

- `POST /api/voice/transcribe`
- `POST /api/voice/command`
- `POST /api/voice/speech`

## Swagger

- `http://localhost:8080/swagger-ui.html`
- `http://localhost:8080/v3/api-docs`

## Health

- `GET /actuator/health`

## Executar em desenvolvimento

O profile padrao e `dev`.

```powershell
.\mvnw.cmd spring-boot:run
```

## Executar testes

```powershell
.\mvnw.cmd clean test
```

## Build

```powershell
.\mvnw.cmd clean package
```

## Docker Compose

Crie um `.env` local usando `.env.example` como referencia.

```powershell
docker compose up --build
```

## Variaveis de producao

- `SPRING_PROFILES_ACTIVE=prod`
- `GEMINI_API_KEY`
- `DATABASE_URL`
- `DATABASE_USERNAME`
- `DATABASE_PASSWORD`

Nunca coloque a Gemini API Key no codigo ou no Git.

## Protecao contra duplicidade

As Tools financeiras possuem janela de 10 segundos contra
registros identicos provocados por retry imediato.

## Arquitetura detalhada

Consulte `docs/architecture.md`.