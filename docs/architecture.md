# Arquitetura - Smart Budget Voice API

## Visao geral

```mermaid
flowchart TD
    CLIENT[Cliente / Aplicativo]
    TEXT[Comando em texto]
    AUDIO[Comando de voz]
    REST[Spring MVC REST API]
    STT[Gemini Audio Understanding]
    CHAT[Spring AI ChatClient]
    TOOLS[Tool Calling]
    TX[TransactionTools]
    BUDGET[BudgetTools]
    SERVICES[Camada de Servicos]
    JPA[Spring Data JPA]
    DB[(H2 Dev / PostgreSQL Prod)]
    TTS[Gemini Text-to-Speech]
    WAV[Resposta WAV]

    CLIENT --> TEXT
    CLIENT --> AUDIO
    TEXT --> REST
    AUDIO --> REST
    REST --> STT
    STT --> CHAT
    TEXT --> CHAT
    CHAT --> TOOLS
    TOOLS --> TX
    TOOLS --> BUDGET
    TX --> SERVICES
    BUDGET --> SERVICES
    SERVICES --> JPA
    JPA --> DB
    SERVICES --> CHAT
    CHAT --> TTS
    TTS --> WAV
    WAV --> CLIENT
```

## Fluxo de voz

1. Cliente envia arquivo de audio.
2. `VoiceController` recebe o multipart.
3. `TranscriptionService` envia o audio ao Gemini.
4. O texto transcrito vai para `AiAssistantService`.
5. `ChatClient` interpreta a intencao.
6. Spring AI executa as Tools adequadas.
7. A camada de servico consulta ou altera dados reais.
8. A resposta textual segue para TTS.
9. O PCM retornado e encapsulado em WAV.
10. A API devolve transcricao, texto e audio Base64.

## Profiles

### dev
- H2 em memoria.
- H2 Console habilitado.
- Desenvolvimento e testes locais.

### prod
- PostgreSQL.
- Credenciais por variaveis de ambiente.
- H2 Console desabilitado.

## Resiliencia

O cliente direto do Gemini possui retry para HTTP 429 e 503,
com no maximo 4 tentativas e exponential backoff.

## Protecao contra duplicidade

As Tools financeiras verificam uma janela de 10 segundos para
evitar que retry imediato grave a mesma transacao novamente.

## Observabilidade

- `/actuator/health`
- `/actuator/info`
- `/actuator/metrics`

## OpenAPI

- `/v3/api-docs`
- `/swagger-ui.html`