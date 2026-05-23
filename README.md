# Reembolso360 API

Backend corporativo do **Reembolso360**, uma API REST em **Java 21 + Spring Boot 3** para gestão ponta a ponta de solicitações de reembolso: autenticação JWT, perfis de acesso, upload de comprovantes, fluxo de aprovação, ordens de pagamento, auditoria e dashboard.

> Este repositório pode ser publicado separadamente do frontend. O frontend React se conecta a esta API pela variável `VITE_API_URL`.

## Stack

- Java 21
- Spring Boot 3.3
- Spring Web, Spring Security e Spring Data JPA
- JWT com JJWT
- PostgreSQL, com suporte a Neon
- Flyway para versionamento do banco
- Swagger/OpenAPI
- Maven
- Docker e Docker Compose
- JUnit 5, Mockito e Spring Security Test

## Funcionalidades

- Login corporativo com JWT.
- Perfis `ADMIN`, `EMPLOYEE`, `HR`, `MANAGER` e `FINANCE`.
- Cadastro e consulta de usuários.
- Solicitações de reembolso com categorias corporativas.
- Upload e download de comprovantes em PDF, JPG e PNG.
- Aprovação por RH e por gestor para valores acima de R$300.
- Geração de ordem de pagamento pelo financeiro.
- Baixa de pagamento e histórico completo da solicitação.
- Dashboard com totais, pendências e indicadores por categoria/mês.

## Arquitetura

```text
src/main/java/com/reembolso360
├── config        # Segurança, CORS, Swagger, seeds e properties
├── controller    # Endpoints REST
├── dto           # Contratos de entrada e saída
├── entity        # Entidades JPA e enums
├── exception     # Exceções e tratamento global
├── mapper        # Conversão entre entidades e DTOs
├── repository    # Spring Data JPA
├── security      # JWT, filtros e usuário autenticado
├── service       # Regras de negócio
├── util          # Utilitários
└── validation    # Validações de arquivos e domínio
```

## Fluxo de Reembolso

```mermaid
flowchart LR
    A["Colaborador cria rascunho"] --> B["Anexa comprovante"]
    B --> C["Envia para análise do RH"]
    C --> D{"Valor > R$300?"}
    D -- "Não" --> F["Financeiro gera ordem"]
    D -- "Sim" --> E["Gestor aprova"]
    E --> F
    F --> G["Financeiro marca como pago"]
    C --> H["Rejeição"]
    E --> H
    G --> I["Histórico auditável"]
    H --> I
```

## Variáveis de Ambiente

Copie `backend/.env.example` como referência. O Spring Boot lê variáveis do sistema operacional; em produção, configure-as no provedor de deploy.

| Variável | Exemplo | Descrição |
|---|---|---|
| `SERVER_PORT` | `8080` | Porta da API |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/reembolso360` | URL JDBC do PostgreSQL/Neon |
| `SPRING_DATASOURCE_USERNAME` | `reembolso360` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | `reembolso360` | Senha do banco |
| `JWT_SECRET` | `troque-por-uma-chave-forte...` | Chave de assinatura JWT |
| `JWT_EXPIRATION_MS` | `86400000` | Expiração do token em milissegundos |
| `FRONTEND_URL` | `http://localhost:5173` | Origem principal permitida no CORS |
| `RECEIPTS_UPLOAD_DIR` | `uploads/receipts` | Diretório físico dos comprovantes |
| `HIBERNATE_DDL_AUTO` | `validate` | Estratégia do Hibernate |

Importante: não versione `.env`, credenciais da Neon, senhas reais ou arquivos enviados em `uploads/`.

## Como Rodar Localmente

### Opção 1: Docker Compose

Sobe API + PostgreSQL local.

```bash
cd backend
docker compose up --build
```

Serviços:

- API: `http://localhost:8080`
- PostgreSQL: `localhost:5432`
- Banco: `reembolso360`
- Usuário: `reembolso360`
- Senha: `reembolso360`

### Opção 2: Maven

Use um PostgreSQL local ou Neon e configure as variáveis necessárias.

PowerShell:

```powershell
cd backend
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/reembolso360"
$env:SPRING_DATASOURCE_USERNAME="reembolso360"
$env:SPRING_DATASOURCE_PASSWORD="reembolso360"
$env:JWT_SECRET="troque-por-uma-chave-forte-com-mais-de-32-caracteres"
mvn spring-boot:run
```

Bash:

```bash
cd backend
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/reembolso360"
export SPRING_DATASOURCE_USERNAME="reembolso360"
export SPRING_DATASOURCE_PASSWORD="reembolso360"
export JWT_SECRET="troque-por-uma-chave-forte-com-mais-de-32-caracteres"
mvn spring-boot:run
```

## Banco de Dados

O schema é criado pelo Flyway em:

```text
src/main/resources/db/migration/V1__create_reembolso360_schema.sql
```

Por padrão, `HIBERNATE_DDL_AUTO=validate`, evitando alterações automáticas de schema em ambientes mais próximos de produção. Para desenvolvimento local, use Docker Compose ou configure um banco PostgreSQL limpo.

## Upload de Comprovantes

Os comprovantes são gravados no diretório definido por `RECEIPTS_UPLOAD_DIR`, com padrão local:

```text
uploads/receipts
```

O `.gitignore` mantém apenas `uploads/receipts/.gitkeep` e ignora todo arquivo enviado pelo usuário. Se algum comprovante já tiver sido adicionado ao Git por engano, remova apenas do índice:

```bash
git rm --cached -r uploads/receipts
git add uploads/receipts/.gitkeep .gitignore
```

Para produção real, prefira armazenamento externo como S3, Cloudflare R2, Supabase Storage ou volume persistente gerenciado.

## Usuários Demo

Todos os usuários seed usam a senha `123456`.

| Perfil | Nome | Departamento | E-mail |
|---|---|---|---|
| `ADMIN` | Beatriz Albuquerque | Administração Corporativa | `admin@demo.com` |
| `EMPLOYEE` | Lucas Fernandes | Operações | `employee@demo.com` |
| `HR` | Marina Costa | Recursos Humanos | `hr@demo.com` |
| `MANAGER` | Rafael Almeida | Engenharia e Projetos | `manager@demo.com` |
| `FINANCE` | Juliana Rocha | Controladoria Financeira | `finance@demo.com` |

Os seeds são sincronizados na inicialização para manter nome, departamento, perfil, status ativo e senha demo consistentes.

## Autenticação

Login:

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@demo.com","password":"123456"}'
```

Usando o token:

```bash
curl http://localhost:8080/auth/me \
  -H "Authorization: Bearer SEU_TOKEN"
```

## Endpoints Principais

### Auth

- `POST /auth/register`
- `POST /auth/login`
- `GET /auth/me`

### Users

- `GET /users`
- `GET /users/{id}`
- `PATCH /users/{id}/status`

### Reimbursements

- `POST /reimbursements`
- `GET /reimbursements`
- `GET /reimbursements/{id}`
- `PUT /reimbursements/{id}`
- `POST /reimbursements/{id}/submit`
- `POST /reimbursements/{id}/cancel`
- `POST /reimbursements/{id}/hr-approve`
- `POST /reimbursements/{id}/manager-approve`
- `POST /reimbursements/{id}/reject`
- `GET /reimbursements/{id}/history`

### Receipts

- `POST /reimbursements/{id}/receipts`
- `GET /reimbursements/{id}/receipts`
- `GET /receipts/{id}/download`

### Payments

- `POST /reimbursements/{id}/payment-order`
- `POST /payment-orders/{id}/mark-as-paid`
- `GET /payment-orders`

### Dashboard

- `GET /dashboard/summary`

Documentação interativa:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Integração com o Frontend

O frontend deve apontar para a API usando:

```env
VITE_API_URL=http://localhost:8080
```

O CORS permite por padrão:

- `http://localhost:5173`
- `http://127.0.0.1:5173`
- `http://localhost:3000`
- `http://127.0.0.1:3000`
- `https://*.vercel.app`

Em produção, configure `FRONTEND_URL` com o domínio real do frontend.

## Testes e Build

```bash
cd backend
mvn test
mvn package
```

## Checklist Antes de Publicar no Git

- Conferir se `.env` não está versionado.
- Conferir se `uploads/` não entrou no commit.
- Trocar `JWT_SECRET` em qualquer ambiente público.
- Configurar banco por variável de ambiente, não por credencial hardcoded.
- Rodar `mvn test` e `mvn package`.
- Validar Swagger em `http://localhost:8080/swagger-ui.html`.
