# Sistema de Gestão e Agendamento — Mostra de Ciências (IFRS / PW2)

Projeto acadêmico de **Sistemas para Internet (IFRS)** desenvolvido com **Java 25**, **Maven**, **Quarkus 3.40.1**, **PostgreSQL** e **Docker**, adaptado a partir do modelo de microsserviços `BookStorePW2` (`catalog`, `management` e `users`).

## Arquitetura de Microsserviços

| Microsserviço | Porta | Banco PostgreSQL (isolado) | Porta DB no Host | Responsabilidade |
| --- | :---: | --- | :---: | --- |
| `users` | `8080` | — | — | Emissão de tokens JWT (`issuer=users`, assinado com `privateKey.pem`) |
| `project-service` | `8081` | `project_db` | `5433` | Gerenciamento de trabalhos/projetos inscritos (`/projects`) |
| `infrastructure-service` | `8082` | `infrastructure_db` | `5434` | Gerenciamento de salas e espaços físicos (`/rooms`) |
| `scheduling-service` | `8083` | `scheduling_db` | `5435` | Alocação e grade de apresentações (`/schedules`), consumindo os outros dois serviços via REST Client com `@CircuitBreaker` e `@Fallback` |

## Tecnologias e Requisitos Não Funcionais

- **Persistência isolada por microsserviço**: `quarkus-hibernate-orm-panache` + `quarkus-jdbc-postgresql` (3 bancos PostgreSQL 16 independentes).
- **Comunicação entre serviços**: `quarkus-rest-client` + `quarkus-rest-client-jackson` + `quarkus-rest-client-oidc-token-propagation` (`@AccessToken`).
- **Segurança JWT**: `quarkus-smallrye-jwt` validando `publicKey.pem` (`issuer=users`). Endpoints de escrita (`POST`, `PUT`, `DELETE`) exigem `@RolesAllowed("Admin")`; consultas (`GET`) são públicas (`@PermitAll`).
- **Tolerância a falhas**: `@CircuitBreaker` e `@Fallback` (`quarkus-smallrye-fault-tolerance`) no `scheduling-service` para responder com HTTP `503` caso `project-service` ou `infrastructure-service` fique indisponível.
- **Observabilidade**: `quarkus-smallrye-health` (`/q/health`, `/q/health/live`, `/q/health/ready`) e `quarkus-micrometer-registry-prometheus` (`/q/metrics`).

---

## Como rodar no Windows usando WSL 2 + Docker

### Pré-requisitos no WSL (Ubuntu)
1. **Docker Desktop** no Windows com **WSL 2 Integration** habilitada para sua distro Ubuntu.
2. **Java 25** e **Maven** no WSL (caso queira rodar testes ou `quarkus:dev` fora dos containers):
   ```bash
   sudo apt update
   sudo apt install -y openjdk-25-jdk maven curl jq
   java -version
   mvn -version
   ```

### Configuração de Variáveis de Ambiente (`.env`)
Os arquivos `.env` (ignorados pelo Git) controlam os acessos aos bancos PostgreSQL e portas:
- **Raiz (`./.env`)**: lido automaticamente pelo `docker compose` para configurar os 3 bancos PostgreSQL (`PROJECT_DB_*`, `INFRASTRUCTURE_DB_*`, `SCHEDULING_DB_*`) e os containers dos microsserviços.
- **Por microsserviço (`<servico>/.env`)**: lido automaticamente pelo Quarkus ao rodar localmente com `mvn quarkus:dev`, apontando para `localhost` nas portas expostas (`5433`, `5434` e `5435`).

### Opção 1 — Subir tudo com Docker Compose (mais rápido)
Na raiz do projeto (`mostra-ciencias/`):

```bash
docker compose up --build -d
```

Acompanhar os logs:
```bash
docker compose logs -f
```

Parar e remover containers (mantendo volumes dos bancos):
```bash
docker compose down
```

Parar e zerar os bancos PostgreSQL:
```bash
docker compose down -v
```

### Opção 2 — Bancos no Docker + Microsserviços em modo dev (`quarkus:dev`) no WSL
Suba apenas os 3 bancos PostgreSQL:
```bash
docker compose up -d project-db infrastructure-db scheduling-db
```

Em terminais separados do WSL, execute cada serviço:
```bash
cd users && mvn quarkus:dev
cd project-service && mvn quarkus:dev
cd infrastructure-service && mvn quarkus:dev
cd scheduling-service && mvn quarkus:dev
```

---

## Endpoints Disponíveis

### 1. `users` (`http://localhost:8080`)
- `POST /users/getJwt` (`application/x-www-form-urlencoded`: `email`, `password`, opcional `role=User|Admin`) — Retorna token JWT em texto puro.

### 2. `project-service` (`http://localhost:8081`)
- `POST /projects` *(Admin)* — Cadastra um novo projeto.
- `GET /projects` — Lista projetos (filtros opcionais: `?knowledgeArea=...&educationalLevel=...`).
- `GET /projects/{id}` — Detalhes de um projeto.
- `PUT /projects/{id}` *(Admin)* — Atualiza dados de um projeto.
- `DELETE /projects/{id}` *(Admin)* — Remove um projeto.

### 3. `infrastructure-service` (`http://localhost:8082`)
- `POST /rooms` *(Admin)* — Cadastra uma nova sala/espaço físico.
- `GET /rooms` — Lista todas as salas.
- `GET /rooms/{id}` — Detalhes e recursos de uma sala.
- `PUT /rooms/{id}` *(Admin)* — Atualiza dados de uma sala.
- `DELETE /rooms/{id}` *(Admin)* — Remove uma sala.

### 4. `scheduling-service` (`http://localhost:8083`)
- `POST /schedules` *(Admin)* — Agenda um projeto em uma sala (valida via REST Client se projeto e sala existem e impede conflito de sala/data/horário).
- `GET /schedules` — Lista todos os agendamentos.
- `GET /schedules/room/{roomId}` — Agenda de uma sala específica.
- `GET /schedules/project/{projectId}` — Agenda de um projeto específico.
- `DELETE /schedules/{id}` *(Admin)* — Cancela um agendamento.

### Observabilidade (em todos os microsserviços)
- `GET /q/health` — Liveness + Readiness (inclui conexão com PostgreSQL)
- `GET /q/metrics` — Métricas no formato Prometheus

---

## Testando a Aplicação

### Testes automatizados (JUnit 5 + RestAssured + Mockito)
Em cada pasta (`users`, `project-service`, `infrastructure-service`, `scheduling-service`):
```bash
mvn test
```

### Teste ponta a ponta (com Docker Compose rodando)
```bash
chmod +x scripts/test-endpoints.sh
./scripts/test-endpoints.sh
```
