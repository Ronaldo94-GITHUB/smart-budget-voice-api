# 🎙️ Smart Budget Voice API

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen)
![Spring AI](https://img.shields.io/badge/Spring%20AI-2.0-green)
![Gemini](https://img.shields.io/badge/Google-Gemini-blue)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue)
![Docker](https://img.shields.io/badge/Docker-Ready-blue)
![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-CI-success)

API financeira inteligente capaz de interpretar comandos em **texto ou voz**, executar operações reais através de **Tool Calling** e responder ao usuário também por áudio.

O projeto utiliza **Java 21, Spring Boot, Spring AI e Google Gemini**, combinando Inteligência Artificial Generativa, processamento de voz, persistência de dados e arquitetura REST.

---

## 📌 Visão Geral

O **Smart Budget Voice API** foi desenvolvido para permitir que usuários interajam com informações financeiras de maneira natural.

Em vez de preencher formulários manualmente, o usuário pode simplesmente informar:

> "Gastei 45 reais no supermercado."

A aplicação é capaz de:

1. receber o áudio;
2. transcrever a fala;
3. interpretar a intenção com IA;
4. selecionar a ferramenta adequada;
5. executar uma função Java real;
6. persistir a informação;
7. gerar uma resposta;
8. transformar a resposta em áudio.

---

# ✨ Principais Recursos

### 💰 Gestão financeira

- Cadastro de receitas
- Cadastro de despesas
- Consulta de saldo
- Consulta de transações
- Orçamento mensal por categoria
- Consulta de limite utilizado
- Consulta de valor restante

### 🤖 Inteligência Artificial

- Integração com Google Gemini
- Spring AI `ChatClient`
- Tool Calling
- Interpretação de linguagem natural
- Seleção automática de funções
- Respostas financeiras contextualizadas

### 🎙️ Recursos de voz

- Speech-to-Text
- Processamento de comandos por voz
- Text-to-Speech
- Resposta em WAV
- Áudio Base64 através da API

### 🗄️ Persistência

- H2 para desenvolvimento
- PostgreSQL para produção
- Spring Data JPA
- Hibernate

### 🛡️ Robustez

- Validação de entrada
- Tratamento global de exceções
- Proteção contra duplicidade imediata
- Retry para chamadas de IA
- Separação de profiles `dev` e `prod`

### ⚙️ DevOps

- Maven Wrapper
- Docker
- Docker Compose
- GitHub Actions
- Build automatizado
- Testes automatizados
- Health Check com Spring Boot Actuator

---

# 🏗️ Arquitetura

```text
                         ┌──────────────────────┐
                         │       Usuário        │
                         └──────────┬───────────┘
                                    │
                         Texto ou comando de voz
                                    │
                                    ▼
                      ┌─────────────────────────┐
                      │   Spring Boot REST API  │
                      └────────────┬────────────┘
                                   │
                    ┌──────────────┴──────────────┐
                    │                             │
                    ▼                             ▼
             Comando em texto                Áudio
                    │                             │
                    │                             ▼
                    │                    Gemini Speech-to-Text
                    │                             │
                    └──────────────┬──────────────┘
                                   ▼
                         Spring AI ChatClient
                                   │
                                   ▼
                            Tool Calling
                                   │
                    ┌──────────────┴───────────────┐
                    │                              │
                    ▼                              ▼
          TransactionTools                  BudgetTools
                    │                              │
                    └──────────────┬───────────────┘
                                   ▼
                           Service Layer
                                   │
                                   ▼
                          Spring Data JPA
                                   │
                         ┌─────────┴─────────┐
                         ▼                   ▼
                        H2              PostgreSQL
                      DEV                  PROD

                                   │
                                   ▼
                          Resposta textual
                                   │
                                   ▼
                          Gemini Text-to-Speech
                                   │
                                   ▼
                              WAV / Base64
```

A documentação arquitetural detalhada está disponível em:

```text
docs/architecture.md
```

---

# 🧠 Fluxo de um comando de voz

Exemplo:

```text
"Gastei 45 reais no supermercado."
```

Fluxo:

```text
Áudio
  ↓
VoiceController
  ↓
TranscriptionService
  ↓
Gemini Speech-to-Text
  ↓
"Gastei R$ 45 no supermercado."
  ↓
AiAssistantService
  ↓
Spring AI ChatClient
  ↓
Tool Calling
  ↓
TransactionTools.registrarDespesa(...)
  ↓
TransactionService
  ↓
Spring Data JPA
  ↓
Banco de dados
  ↓
Resposta textual
  ↓
Gemini Text-to-Speech
  ↓
Arquivo WAV
```

---

# 🛠️ Tecnologias

## Backend

- Java 21
- Spring Boot 4.1
- Spring MVC
- Spring Validation
- Spring Data JPA
- Hibernate

## Inteligência Artificial

- Spring AI 2.0
- Google Gemini API
- ChatClient
- Tool Calling
- Speech-to-Text
- Text-to-Speech

## Banco de Dados

- H2
- PostgreSQL

## Documentação da API

- OpenAPI
- Swagger UI

## DevOps

- Maven
- Docker
- Docker Compose
- Git
- GitHub
- GitHub Actions

## Observabilidade

- Spring Boot Actuator
- Health Checks
- Metrics

---

# 📁 Estrutura do Projeto

```text
smart-budget-voice-api
│
├── .github
│   └── workflows
│       └── ci.yml
│
├── docs
│   ├── api-examples.md
│   └── architecture.md
│
├── src
│   │
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── smartbudget
│   │   │           │
│   │   │           ├── config
│   │   │           ├── controller
│   │   │           ├── dto
│   │   │           ├── exception
│   │   │           ├── model
│   │   │           ├── repository
│   │   │           ├── service
│   │   │           └── tool
│   │   │
│   │   └── resources
│   │       ├── prompts
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-prod.yml
│   │
│   └── test
│       └── java
│
├── .dockerignore
├── .env.example
├── .gitignore
├── compose.yaml
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

# 🔌 Endpoints

## 💳 Transações

### Criar transação

```http
POST /api/transactions
```

Exemplo:

```json
{
  "description": "Supermercado",
  "amount": 150.00,
  "type": "EXPENSE",
  "category": "ALIMENTACAO"
}
```

### Listar transações

```http
GET /api/transactions
```

### Buscar transação

```http
GET /api/transactions/{id}
```

### Consultar saldo

```http
GET /api/transactions/balance
```

---

# 📊 Orçamentos

### Criar orçamento

```http
POST /api/budgets
```

### Listar orçamentos

```http
GET /api/budgets
```

### Consultar situação do orçamento

```http
GET /api/budgets/status
```

---

# 🤖 Chat com Inteligência Artificial

```http
POST /api/ai/chat
```

Exemplo:

```json
{
  "message": "Gastei 80 reais no supermercado."
}
```

A IA interpreta a solicitação e pode executar automaticamente uma Tool da aplicação.

---

# 🎙️ Voice API

## Speech-to-Text

```http
POST /api/voice/transcribe
```

Multipart:

```text
file=<arquivo-de-audio>
```

---

## Comando financeiro por voz

```http
POST /api/voice/command
```

Fluxo:

```text
Áudio
→ Speech-to-Text
→ ChatClient
→ Tool Calling
→ Serviço Java
→ Banco de dados
→ Resposta
→ Text-to-Speech
→ WAV
```

---

## Text-to-Speech

```http
POST /api/voice/speech
```

Exemplo:

```json
{
  "text": "Seu saldo atual é de dois mil reais."
}
```

---

# 📚 Swagger / OpenAPI

Com a aplicação em execução:

### Swagger UI

```text
http://localhost:8080/swagger-ui.html
```

### OpenAPI JSON

```text
http://localhost:8080/v3/api-docs
```

---

# ❤️ Health Check

```http
GET /actuator/health
```

Exemplo:

```json
{
  "status": "UP"
}
```

---

# ⚙️ Configuração

## Profile DEV

O profile padrão utiliza:

```text
H2 Database
```

Execute:

```powershell
.\mvnw.cmd spring-boot:run
```

---

## Profile PROD

O ambiente de produção utiliza PostgreSQL.

Variáveis:

```env
SPRING_PROFILES_ACTIVE=prod

GEMINI_API_KEY=your_key

DATABASE_URL=jdbc:postgresql://localhost:5432/smartbudget
DATABASE_USERNAME=smartbudget
DATABASE_PASSWORD=your_password
```

---

# 🔐 Segurança

Nunca adicione chaves reais ao código-fonte.

O projeto utiliza:

```yaml
api-key: ${GEMINI_API_KEY}
```

A chave deve ser fornecida através de variável de ambiente.

O arquivo:

```text
.env
```

não deve ser versionado.

Utilize:

```text
.env.example
```

somente como modelo.

---

# 🧪 Testes

Execute:

```powershell
.\mvnw.cmd clean test
```

O projeto possui testes para componentes como:

```text
TransactionService
BudgetService
VoiceService
```

As integrações externas de IA não precisam consumir quota real durante testes automatizados.

---

# 📦 Build

```powershell
.\mvnw.cmd clean package
```

O JAR será criado dentro de:

```text
target/
```

---

# 🐳 Docker

## Build

```powershell
docker build -t smart-budget-voice-api .
```

## Docker Compose

```powershell
docker compose up --build
```

A arquitetura Docker contém:

```text
Smart Budget Voice API
        │
        ▼
   PostgreSQL
```

---

# 🔄 CI/CD

O projeto utiliza **GitHub Actions**.

Workflow:

```text
.github/workflows/ci.yml
```

A pipeline executa automaticamente:

```text
Checkout
   ↓
Java 21
   ↓
Maven
   ↓
Testes
   ↓
Package
```

A execução ocorre em:

```text
push → main

pull request → main
```

---

# 🛡️ Proteção contra duplicidade

Operações financeiras chamadas através das Tools possuem proteção contra registros idênticos em uma pequena janela temporal.

Exemplo:

```text
"Gastei 45 reais no supermercado."
```

Se ocorrer um retry imediato provocado pela integração com IA ou pela rede, a aplicação reduz o risco de registrar a mesma operação novamente.

---

# ♻️ Resiliência Gemini

As chamadas diretas de áudio possuem retry para falhas transitórias, incluindo:

```text
HTTP 429 - Too Many Requests

HTTP 503 - Service Unavailable
```

A estratégia utiliza tentativas adicionais com atraso progressivo.

---

# 🚀 Possíveis Evoluções

O projeto foi estruturado para permitir novas funcionalidades no futuro.

### Multiusuário

```text
Autenticação
JWT / OAuth2
Perfis
Histórico individual
```

### Finanças

```text
Metas financeiras
Contas bancárias
Carteiras
Categorias personalizadas
Alertas
Fluxo de caixa
Relatórios
```

### Inteligência Artificial

```text
Classificação automática de despesas
Detecção de gastos anormais
Previsão de despesas
Recomendações personalizadas
Agentes especializados
```

### Voz

```text
Conversação contínua
Memória contextual
Streaming
Assistente financeiro por voz
```

---

# 🔗 Possível Integração com INNA

Uma evolução planejada é utilizar o **Smart Budget Voice API como serviço financeiro especializado dentro da INNA**.

Arquitetura proposta:

```text
Usuário
   │
   ▼
INNA AI Platform
   │
   ▼
Supervisor / Orquestrador
   │
   ├── RAG Agent
   ├── Financial Agent
   ├── Memory
   │
   └── Smart Budget Voice Service
                │
                ▼
        Spring Boot / Spring AI
                │
        ┌───────┼────────┐
        ▼       ▼        ▼
     Voice    Tools   PostgreSQL
```

A INNA poderia utilizar o Smart Budget para:

```text
registrar despesas
registrar receitas
consultar saldo
consultar orçamento
processar comandos por voz
gerar respostas faladas
```

A integração pode ser realizada através de APIs HTTP REST, mantendo os projetos desacoplados.

---

# 🎯 Objetivo do Projeto

O Smart Budget Voice API demonstra na prática a integração entre:

```text
Engenharia de Software
        +
Backend Java
        +
APIs REST
        +
Inteligência Artificial Generativa
        +
Tool Calling
        +
Processamento de Voz
        +
Persistência
        +
Docker
        +
CI/CD
```

O objetivo é demonstrar como modelos de linguagem podem deixar de apenas gerar texto e passar a **executar ações reais e controladas dentro de uma aplicação**.

---

# 📈 Status

```text
Spring Boot                    ✅
Spring AI                      ✅
Gemini                         ✅
ChatClient                     ✅
Tool Calling                   ✅
Speech-to-Text                 ✅
Text-to-Speech                 ✅
Financial Core                 ✅
Budget Core                    ✅
Spring Data JPA                ✅
H2                             ✅
PostgreSQL                     ✅
OpenAPI                        ✅
Swagger                        ✅
Docker                         ✅
Docker Compose                 ✅
GitHub Actions                 ✅
Automated Tests                ✅
Voice End-to-End               ✅
```

---

# 🌐 Repositório

```text
https://github.com/Ronaldo94-GITHUB/smart-budget-voice-api
```

---

# 👨‍💻 Autores

**Ronaldo Augusto Sabino**  
**Rogério Augusto Sabino**

---

Desenvolvido como projeto de **Engenharia de Software e Inteligência Artificial**, explorando Java, Spring Boot, Spring AI, Gemini, APIs REST, Tool Calling, processamento de voz, bancos de dados e práticas modernas de DevOps.
