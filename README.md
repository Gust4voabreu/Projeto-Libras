# LibrasSign — Arquitetura de Microsserviços

Sistema de tradução de Libras com IA, reescrito como arquitetura de
microsserviços em Spring Boot para fins de aprendizado. Este documento
mapeia exatamente o que entra, o que sai, e como cada peça se conecta.

> Projeto de aprendizado: várias tecnologias aqui (Eureka, Gateway,
> RabbitMQ) seriam dispensáveis num MVP enxuto. Estão presentes
> propositalmente para praticar microsserviços Spring na prática.

---

## 1. Visão geral da arquitetura

```
                                   Eureka Server  :8761
                                   (Service Discovery)
                                            ▲
                                            │ todos se registram aqui
                    ┌───────────────────────┼───────────────────────┐
                    │                       │                       │
            Auth Service           Chat Service            Dictionary Service
               :8081                  :8082                     :8083
                    │                       │                        │
                    │              Log Service :8084 ◄────────────────┘
                    │              (consome fila "log.events")
                    │                       │
                    │                  RabbitMQ
                    │              :5672 (AMQP) / :15672 (painel)
                    │
            ┌───────┴────────────────────────────────────┐
            │              API Gateway  :8080              │
            │  (valida JWT, roteia, injeta X-User-Id)       │
            └───────────────────▲────────────────────────┘
                                 │
                        Frontend React
                   :3000 (Docker) / :5173 (dev)
                       (Axios + Vite)

Cada serviço de domínio (Auth, Chat, Dictionary, Log) tem seu PRÓPRIO
banco Postgres: auth_db | chat_db | dict_db (+ pgvector) | log_db
```

### Por que cada peça existe

| Peça | Papel | Por que está aqui |
|---|---|---|
| Eureka Server | Registro de serviços | Os serviços se descobrem pelo nome lógico (chat-service), não por IP fixo |
| API Gateway | Porta única de entrada | Valida JWT uma vez só; os serviços internos confiam no header injetado |
| Auth Service | Login/registro/JWT | Único serviço que emite tokens |
| Chat Service | Orquestra IA + VLibras | O "cérebro" do sistema — chama IA, dicionário e VLibras |
| Dictionary Service | Busca vetorial (RAG) | pgvector para encontrar sinais semanticamente parecidos |
| Log Service | Auditoria assíncrona | Consumer único da fila RabbitMQ — não atrasa o fluxo principal |
| RabbitMQ | Mensageria assíncrona | Logs não bloqueiam login/chat — publicação é "fire and forget" |

---

## 2. Mapa de portas

| Serviço | Porta | URL local |
|---|---|---|
| Eureka Server (dashboard) | 8761 | http://localhost:8761 |
| API Gateway | 8080 | http://localhost:8080 |
| Auth Service | 8081 | http://localhost:8081 |
| Chat Service | 8082 | http://localhost:8082 |
| Dictionary Service | 8083 | http://localhost:8083 |
| Log Service | 8084 | http://localhost:8084 |
| Postgres | 5432 | localhost:5432 |
| RabbitMQ (AMQP) | 5672 | localhost:5672 |
| RabbitMQ (painel admin) | 15672 | http://localhost:15672 (guest/guest) |
| Frontend (Docker/Nginx) | 3000 | http://localhost:3000 |
| Frontend (dev/Vite) | 5173 | http://localhost:5173 |
| Swagger — Auth | 8081 | http://localhost:8081/swagger-ui.html |
| Swagger — Chat | 8082 | http://localhost:8082/swagger-ui.html |
| Swagger — Dictionary | 8083 | http://localhost:8083/swagger-ui.html |
| Swagger — Log | 8084 | http://localhost:8084/swagger-ui.html |

Regra de ouro: o frontend SEMPRE fala com a porta 8080 (Gateway).
Nunca chama 8081/8082/8083/8084 diretamente — isso quebraria a validação
centralizada de JWT.

---

## 3. Autenticação — fluxo completo

### 3.1 Registro

```
POST http://localhost:8080/auth/register
Content-Type: application/json

{
  "name": "Maria José",
  "email": "maria@exemplo.com",
  "password": "senha12345"
}
```

Resposta 201:
```json
{
  "user": {
    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "name": "Maria José",
    "email": "maria@exemplo.com",
    "role": "USER",
    "createdAt": "2026-06-18T14:30:00Z"
  },
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer"
}
```

### 3.2 Login

```
POST http://localhost:8080/auth/login
Content-Type: application/json

{ "email": "maria@exemplo.com", "password": "senha12345" }
```
Resposta: idêntica ao registro (mesmo formato AuthResponse).

### 3.3 Uso do token nas requisições

Toda rota protegida exige o header:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

O Gateway valida esse token e, se válido, adiciona internamente
(antes de rotear ao microsserviço):
```
X-User-Id: a1b2c3d4-e5f6-7890-abcd-ef1234567890
X-User-Email: maria@exemplo.com
X-User-Role: USER
```

Os serviços internos (Chat, Dictionary) leem o X-User-Id, nunca
revalidam o JWT — só o Gateway tem essa responsabilidade.

### 3.4 Refresh token

```
POST http://localhost:8080/auth/refresh
Content-Type: application/json

{ "refreshToken": "eyJhbGciOiJIUzI1NiJ9..." }
```
Resposta 200:
```json
{ "accessToken": "eyJhbGciOiJIUzI1NiJ9...(novo)", "tokenType": "Bearer" }
```

O frontend já faz isso automaticamente via interceptor do Axios
(frontend/src/api/client.ts) — se uma requisição retorna 401, ele
tenta renovar o token e refaz a chamada original, sem o usuário perceber.

### 3.5 Expiração dos tokens

| Token | Duração | Uso |
|---|---|---|
| accessToken | 15 minutos | Toda requisição autenticada |
| refreshToken | 7 dias | Apenas para obter novo accessToken |

---

## 4. Endpoints — referência completa

### 4.1 Auth Service (/auth/**)

| Método | Path | Auth | Body | Resposta |
|---|---|---|---|---|
| POST | /auth/register | Não | {name, email, password} | AuthResponse (201) |
| POST | /auth/login | Não | {email, password} | AuthResponse (200) |
| POST | /auth/refresh | Não | {refreshToken} | {accessToken, tokenType} (200) |
| POST | /auth/logout | Sim | — | 204 No Content |
| GET | /auth/me | Sim | — | UserResponse (200) |

### 4.2 Chat Service (/chat/**)

| Método | Path | Auth | Body | Resposta |
|---|---|---|---|---|
| POST | /chat/conversations | Sim | {title?} | ConversationDetail (201) |
| GET | /chat/conversations | Sim | — | ConversationSummary[] (200) |
| GET | /chat/conversations/{id} | Sim | — | ConversationDetail (200) |
| DELETE | /chat/conversations/{id} | Sim | — | 204 No Content |
| POST | /chat/messages | Sim | SendMessageRequest | MessageResponse (200) |

SendMessageRequest:
```json
{
  "conversationId": "uuid",
  "content": "eu ir igreja domingo passado",
  "inputMode": "TEXT",
  "mediaBase64": null,
  "mediaType": null
}
```
inputMode aceita: TEXT | IMAGE | VIDEO | AUDIO.
mediaBase64/mediaType só são preenchidos quando inputMode != TEXT.

MessageResponse:
```json
{
  "message": "Você foi à igreja no último domingo!",
  "translationPT": "Eu fui à igreja no último domingo.",
  "translationGloss": "EU IR IGREJA DOMINGO PASSADO",
  "vilibrasUrl": "https://vlibras.gov.br/video/abc123.mp4",
  "provider": "gemini"
}
```

### 4.3 Dictionary Service (/dictionary/**)

| Método | Path | Auth | Query/Body | Resposta |
|---|---|---|---|---|
| GET | /dictionary/search | Sim | ?q=texto&limit=5&region=PB | SignResponse[] (200) |
| GET | /dictionary/signs/{gloss} | Sim | — | SignResponse (200) |
| POST | /dictionary/signs | Sim (ADMIN) | CreateSignRequest | SignResponse (201) |

SignResponse:
```json
{
  "id": "uuid",
  "gloss": "IGREJA",
  "portuguese": "Igreja",
  "description": "Mãos em formato de telhado, uma sobre a outra",
  "region": null,
  "videoUrl": null
}
```

### 4.4 Log Service (/logs/**) — apenas ADMIN

| Método | Path | Auth | Query | Resposta |
|---|---|---|---|---|
| GET | /logs/events | Sim (ADMIN) | ?type=&from=&to= | LogEntryResponse[] (200) |
| GET | /logs/metrics | Sim (ADMIN) | — | MetricsResponse (200) |

MetricsResponse:
```json
{
  "totalLogins": 142,
  "totalRegistrations": 38,
  "totalChatMessages": 891,
  "totalAiErrors": 4,
  "totalDictSearches": 256
}
```

### 4.5 Formato de erro (todos os serviços)

Toda falha retorna o mesmo formato, independente do serviço:
```json
{
  "timestamp": "2026-06-18T14:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Email já cadastrado: maria@exemplo.com",
  "path": "/auth/register",
  "fieldErrors": null
}
```
fieldErrors só é preenchido em erros de validação (400), no formato
{"email": "Email inválido", "password": "Senha deve ter no mínimo 8 caracteres"}.

---

## 5. Fluxo interno — envio de uma mensagem de chat

Passo a passo do que acontece entre o clique em "Enviar" e a resposta
aparecer na tela:

```
1. React (InputBar) -> chatApi.sendMessage(...)
   POST http://localhost:8080/chat/messages
   Header: Authorization: Bearer <accessToken>
   Body: {conversationId, content, inputMode}

2. API Gateway (JwtAuthenticationFilter)
   - Valida o JWT
   - Injeta X-User-Id, X-User-Email, X-User-Role
   - Roteia para lb://chat-service (resolvido via Eureka)

3. Chat Service (ChatController -> ChatService.sendMessage)
   a. Busca a Conversation no chat_db (valida que pertence ao userId)
   b. Salva a Message do usuário no banco
   c. Chama DictionaryClient.search(content) via Feign
      -> GET http://dictionary-service/dictionary/search?q=...
      (Feign resolve "dictionary-service" via Eureka, não é URL fixa)
   d. Monta o array de mensagens (system prompt + histórico + contexto RAG)
   e. Chama AiClient.chat(messages)
      -> POST https://generativelanguage.googleapis.com/.../chat/completions
        (ou OpenAI / Groq, dependendo de AI_PROVIDER)
   f. Extrai o JSON da resposta da IA (3 estratégias de parsing)
   g. Se houver "gloss" na resposta, chama VLibrasClient.generateVideoUrl(gloss)
      -> POST https://vlibras.gov.br/api/video
   h. Salva a Message da IA no banco (com translationPt, translationGloss, vlibrasUrl)
   i. Publica evento "CHAT_MESSAGE" no RabbitMQ (não bloqueia a resposta)

4. RabbitMQ (fila log.events) -> Log Service (LogEventListener)
   - Consome a mensagem de forma assíncrona
   - Persiste no log_db (acontece em paralelo, sem o usuário esperar)

5. Chat Service retorna MessageResponse -> Gateway -> React
   React atualiza a tela com: texto, tradução PT, gloss e vídeo VLibras
```

Pontos de falha tolerados sem quebrar o fluxo:
- Dictionary Service fora do ar -> segue sem contexto RAG (log de warning)
- VLibras fora do ar -> vilibrasUrl fica null, resto funciona normal
- RabbitMQ fora do ar -> log não é publicado, mas a mensagem é salva e respondida normalmente

---

## 6. RabbitMQ — topologia de mensageria

```
Exchange: libras.logs (tipo: direct, durable: true)
   -> Routing Key: log.events
         -> Queue: log.events (durable: true)
               -> Consumer: Log Service (LogEventListener)
```

### Producers (quem publica)

| Serviço | Evento (type) | Quando |
|---|---|---|
| Auth Service | LOGIN | Login bem-sucedido |
| Auth Service | REGISTER | Novo usuário criado |
| Auth Service | LOGOUT | Logout |
| Chat Service | CHAT_MESSAGE | Mensagem processada com sucesso |
| Chat Service | AI_ERROR | Falha na chamada à IA |

### Formato da mensagem (LogEvent)

```json
{
  "type": "CHAT_MESSAGE",
  "service": "chat-service",
  "userId": "a1b2c3d4-...",
  "timestamp": "2026-06-18T14:30:00Z",
  "metadata": {
    "provider": "gemini",
    "tokensUsed": 342,
    "latencyMs": 1850,
    "inputMode": "TEXT"
  }
}
```

### Consumer único: Log Service

LogEventListener.handleLogEvent() usa @RabbitListener — o Spring AMQP
faz ACK automático após o método retornar sem erro. Em caso de exceção,
a mensagem volta para a fila (até 3 tentativas, configurado em
log-service/application.yml).

---

## 7. Comunicação entre serviços (Feign + Eureka)

O Chat Service chama o Dictionary Service usando Feign Client, não
uma URL fixa:

```java
@FeignClient(name = "dictionary-service")  // nome registrado no Eureka
public interface DictionaryClient {
    @GetMapping("/dictionary/search")
    List<SignDto> search(@RequestParam String q, ...);
}
```

Em tempo de execução, o Eureka resolve "dictionary-service" para o
host:porta real da instância disponível (com balanceamento de carga
automático, se houver múltiplas instâncias rodando).

Por que isso importa para aprendizado: se você escalar o Dictionary
Service para 3 instâncias (docker compose up --scale dictionary-service=3),
o Chat Service continua funcionando sem nenhuma mudança de código — o
Eureka + Feign cuidam do balanceamento.

---

## 8. Bancos de dados — isolamento por serviço

| Banco | Dono | Tabelas | Script DDL |
|---|---|---|---|
| auth_db | Auth Service | users | docs/database/02-auth-db-schema.sql |
| chat_db | Chat Service | conversations, messages | docs/database/03-chat-db-schema.sql |
| dict_db | Dictionary Service | signs (com coluna vector(1536)) | docs/database/01-dict-db-schema.sql |
| log_db | Log Service | log_entries | docs/database/04-log-db-schema.sql |

Regra de microsserviços respeitada: nenhum serviço acessa o banco
de outro diretamente. Toda comunicação é via API REST (Feign) ou
eventos assíncronos (RabbitMQ). Por isso Message.userId em chat_db
não tem foreign key física para users.id em auth_db — são bancos
fisicamente separados.

Os scripts em docs/database/ rodam automaticamente na primeira subida
do Postgres via Docker Compose (volume docker-entrypoint-initdb.d),
em ordem alfabética (00 → 04). Eles documentam o schema exato gerado
pelo Hibernate (ddl-auto: update) — úteis para montar o banco
manualmente, inspecionar sem rodar a aplicação, ou usar ddl-auto:
validate em produção.

### 8.1 Schema — auth_db.users

| Coluna | Tipo | Constraints |
|---|---|---|
| id | UUID | PK, gerado automaticamente |
| name | VARCHAR(120) | NOT NULL |
| email | VARCHAR(180) | NOT NULL, UNIQUE |
| password_hash | VARCHAR(255) | NOT NULL — hash bcrypt, nunca texto puro |
| role | VARCHAR(20) | NOT NULL, default 'USER' — USER \| ADMIN |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | NOT NULL |

### 8.2 Schema — chat_db.conversations

| Coluna | Tipo | Constraints |
|---|---|---|
| id | UUID | PK |
| user_id | UUID | NOT NULL — referência lógica a auth_db.users.id (sem FK física) |
| title | VARCHAR(200) | NOT NULL |
| created_at | TIMESTAMP | NOT NULL |
| updated_at | TIMESTAMP | NOT NULL |

### 8.3 Schema — chat_db.messages

| Coluna | Tipo | Constraints |
|---|---|---|
| id | UUID | PK |
| conversation_id | UUID | NOT NULL, FK → conversations(id) ON DELETE CASCADE |
| role | VARCHAR(20) | NOT NULL — USER \| ASSISTANT |
| content | TEXT | NOT NULL |
| input_mode | VARCHAR(20) | nullable — TEXT \| IMAGE \| VIDEO \| AUDIO (null em mensagens da IA) |
| translation_pt | TEXT | nullable — preenchido quando role=ASSISTANT e entrada era gloss |
| translation_gloss | TEXT | nullable — preenchido quando role=ASSISTANT e entrada era português |
| vlibras_url | VARCHAR(500) | nullable |
| provider | VARCHAR(20) | nullable — gemini \| openai \| groq (só em mensagens ASSISTANT) |
| created_at | TIMESTAMP | NOT NULL |

### 8.4 Schema — dict_db.signs

| Coluna | Tipo | Constraints |
|---|---|---|
| id | UUID | PK |
| gloss | VARCHAR(120) | NOT NULL — ex: "IGREJA", "BOM-DIA" |
| portuguese | VARCHAR(255) | NOT NULL |
| description | TEXT | nullable |
| region | VARCHAR(40) | nullable — ex: "PB", "SP"; null = uso nacional |
| video_url | VARCHAR(500) | nullable |
| embedding | VECTOR(1536) | nullable — gerado via EmbeddingClient ao cadastrar o sinal |
| created_at | TIMESTAMP | NOT NULL |

Índice `ivfflat (embedding vector_cosine_ops)` para busca aproximada por similaridade.

### 8.5 Schema — log_db.log_entries

| Coluna | Tipo | Constraints |
|---|---|---|
| id | UUID | PK |
| type | VARCHAR(40) | NOT NULL — LOGIN \| REGISTER \| LOGOUT \| CHAT_MESSAGE \| AI_ERROR \| DICT_SEARCH |
| service | VARCHAR(40) | NOT NULL — auth-service \| chat-service \| dictionary-service |
| user_id | UUID | nullable — referência lógica a auth_db.users.id |
| metadata | TEXT | nullable — payload JSON serializado como string |
| event_timestamp | TIMESTAMP | NOT NULL — momento do evento na origem |
| received_at | TIMESTAMP | NOT NULL — momento em que o Log Service consumiu da fila |

### Busca vetorial (pgvector) — como funciona

```sql
-- Query executada pelo SignRepository.findNearestBySimilarity()
SELECT * FROM signs
ORDER BY embedding <=> CAST('[0.012, -0.045, ...]' AS vector)  -- 1536 números
LIMIT 5;
```

O operador <=> calcula distância de cosseno — quanto menor, mais
similar semanticamente. O índice ivfflat acelera essa busca para não
precisar comparar com todos os registros sequencialmente.

---

## 9. Variáveis de ambiente — referência completa

Arquivo .env na raiz (copiar de .env.example):

```bash
JWT_SECRET=...                  # idêntico em auth-service e api-gateway
AI_PROVIDER=gemini              # gemini | openai | groq
GEMINI_API_KEY=...
OPENAI_API_KEY=...
GROQ_API_KEY=...
EMBEDDING_API_KEY=...           # usado pelo dictionary-service
EMBEDDING_API_BASE_URL=https://api.openai.com/v1
VLIBRAS_API_BASE_URL=https://vlibras.gov.br/api
```

Frontend (frontend/.env):
```bash
VITE_GATEWAY_URL=http://localhost:8080
```

---

## 10. Como rodar tudo

### Opção A — Docker Compose (recomendado)

```bash
cp .env.example .env
# edite .env e preencha pelo menos AI_PROVIDER + a chave correspondente

docker compose up --build
```

Aguarde todos os serviços ficarem "healthy" (o Eureka Dashboard em
http://localhost:8761 mostra quais já se registraram). Acesse:
http://localhost:3000

### Opção B — Rodando localmente sem Docker (para debug)

Requer: Java 21, Maven, Node 20+, Postgres 16 com pgvector, RabbitMQ.

```bash
# 1. Suba Postgres e RabbitMQ manualmente (ou via docker compose up postgres rabbitmq)
# 2. Rode os scripts em docs/database/ manualmente no Postgres

# 3. Em terminais separados, na ordem:
cd eureka-server && mvn spring-boot:run
cd auth-service && mvn spring-boot:run
cd dictionary-service && mvn spring-boot:run
cd log-service && mvn spring-boot:run
cd chat-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run

# 4. Frontend
cd frontend && npm install && npm run dev
```

### Verificando que tudo subiu

```bash
curl http://localhost:8761/eureka/apps   # deve listar os 5 serviços + gateway
curl http://localhost:8080/auth/register -X POST -H "Content-Type: application/json" \
  -d '{"name":"Teste","email":"teste@teste.com","password":"senha1234"}'
```

---

## 11. Estrutura de pastas

```
libras-microservices/
├── docker-compose.yml
├── .env.example
├── eureka-server/             Service Discovery (:8761)
├── api-gateway/                Gateway (:8080) - JWT, CORS, roteamento
│   └── src/main/java/.../gateway/
│       ├── config/             JwtValidator, CorsConfig
│       └── filter/             JwtAuthenticationFilter
├── auth-service/                 (:8081)
│   └── src/main/java/.../auth/
│       └── controller/ dto/ entity/ repository/ service/ security/ config/ exception/
├── chat-service/                  (:8082) - orquestra IA + VLibras + Dictionary
│   └── src/main/java/.../chat/
│       ├── client/               AiClient, DictionaryClient (Feign), VLibrasClient
│       └── controller/ dto/ entity/ repository/ service/ messaging/ config/ exception/
├── dictionary-service/              (:8083) - RAG com pgvector
│   └── src/main/java/.../dictionary/
│       ├── client/                 EmbeddingClient
│       └── controller/ dto/ entity/ repository/ service/
├── log-service/                       (:8084) - consumer RabbitMQ
│   └── src/main/java/.../log/
│       ├── messaging/                LogEventListener
│       └── controller/ dto/ entity/ repository/ service/ config/
├── frontend/                            React + Vite + Axios
│   └── src/
│       ├── api/                        client.ts (Axios+interceptors), auth.ts, chat.ts
│       ├── components/chat/            Sidebar, ChatWindow, MessageBubble, InputBar
│       ├── hooks/                      useAuth, useChat
│       ├── pages/                      LoginPage, RegisterPage, ChatPage
│       └── types/
└── docs/
    └── database/                        Scripts SQL (rodam em ordem alfabética)
        ├── 00-init-databases.sql        Cria os 4 bancos vazios
        ├── 01-dict-db-schema.sql        Tabela signs + extensão pgvector + seed
        ├── 02-auth-db-schema.sql        Tabela users
        ├── 03-chat-db-schema.sql        Tabelas conversations + messages
        └── 04-log-db-schema.sql         Tabela log_entries
```

---

## 12. O que fica de fora do escopo deste MVP de aprendizado

Para manter o projeto gerenciável, estes pontos foram propositalmente
simplificados — válido revisitar depois que os fundamentos estiverem
sólidos:

- Blacklist de tokens no logout — hoje o logout é "stateless" (cliente
  só descarta os tokens localmente). Um logout "real" exigiria uma tabela
  de tokens revogados ou Redis com TTL.
- Rate limiting no Gateway — Spring Cloud Gateway suporta isso nativamente
  (RequestRateLimiter + Redis), mas foi deixado de fora para reduzir
  peças móveis no aprendizado inicial.
- Múltiplas instâncias por serviço — o Eureka já suporta, mas o
  docker-compose sobe 1 instância de cada para simplificar.
- Circuit breaker (Resilience4j) — as chamadas entre serviços (Feign,
  VLibras, IA) têm tratamento de erro básico, mas não têm circuit breaker
  formal. Boa próxima tecnologia para adicionar.
