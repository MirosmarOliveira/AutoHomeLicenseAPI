# AutoHomeLicenseAPI

Backend do sistema de licenciamento comercial para o mod Minecraft **[AutoHomeClient](https://github.com/MirosmarOliveira/AutoHomeClient)**. Este projeto é responsável por:

- autenticar usuários no painel web/admin com **JWT**;
- gerenciar planos e licenças (incluindo acúmulo de duração VIP na mesma conta);
- vincular uma licença ao **UUID** oficial de uma conta Minecraft;
- validar a licença na inicialização do cliente do jogo;
- manter o estado da sessão em tempo real por meio de `heartbeat`.

## Stack

- **Java 21**
- **Spring Boot 3** (Spring Web, Spring Data JPA, Spring Security, Bean Validation)
- **MariaDB** + **Hibernate** (`ddl-auto=update`)
- **JWT** (HMAC-SHA256) + **BCrypt**
- **Lombok**
- **Maven Wrapper** (`mvnw`)

## Requisitos

- Java 21+
- Maven Wrapper já incluso (ou Maven instalado localmente)
- MariaDB rodando localmente ou em container
- Cliente **[AutoHomeClient](https://github.com/MirosmarOliveira/AutoHomeClient)** configurado para enviar o UUID do jogador e o header `X-AH-Token`

## Configuração rápida

### 1. Banco de dados

Crie apenas o banco vazio. As tabelas são criadas automaticamente pelo Hibernate ao iniciar:

```sql
CREATE DATABASE autohome;
```

### 2. Variáveis de ambiente

Copie o arquivo `.env.example` para um arquivo `.env` local (ignorado pelo Git) ou defina as variáveis no seu ambiente antes de subir a API:

- `DB_HOST`: host do MariaDB (padrão: `localhost`)
- `DB_PORT`: porta do MariaDB (padrão: `3306`)
- `DB_NAME`: nome do banco (padrão: `autohome`)
- `DB_USER`: usuário do banco (padrão: `root`)
- `DB_PASS`: senha do banco de dados
- `JWT_SECRET`: chave secreta forte (mínimo 256 bits) usada na assinatura dos tokens JWT
- `AH_CLIENT_SECRET`: segredo compartilhado enviado pelo mod no header `X-AH-Token`

As configurações da aplicação ficam em `src/main/resources/application.properties` e leem todas as credenciais exclusivamente de variáveis de ambiente.

### 3. Rodar a API

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Ao iniciar, o Hibernate cria e atualiza o schema automaticamente. Não é necessário executar scripts SQL manuais.

## Como funciona o fluxo de licença

1. O usuário se cadastra na API (ou um admin registra a conta).
2. O primeiro usuário registrado recebe automaticamente o papel de `ADMIN`.
3. O admin cria um plano (com nome, descrição, duração em dias e valor).
4. O admin gera uma licença para esse usuário/plano.
5. O cliente do jogo usa a `licenseKey` e o `minecraftUuid` para ativar a licença.
6. Durante a execução, o cliente chama `validate` para confirmar se a licença continua ativa.
7. O cliente também envia `heartbeat` em intervalos regulares para manter a sessão viva e detectar revogações em tempo real.

**Importante:**
- `licenseKey` é a chave única da licença gerada pelo backend.
- `minecraftUuid` é o identificador oficial da conta Minecraft.
- O jogo não deve usar apenas o nickname do jogador para validar a licença — o UUID é a fonte da verdade no backend.

## Endpoints principais

A API escuta por padrão na porta `8080`.

### Autenticação
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`

### Licenças (Client Mod)
- `POST /api/v1/licenses/activate`
- `POST /api/v1/licenses/validate`
- `POST /api/v1/licenses/heartbeat`
- `GET /api/v1/licenses/version`

### Administração (`ROLE_ADMIN`)
- `POST /api/v1/admin/plans`
- `POST /api/v1/admin/licenses/generate`

## Fluxo completo para testar localmente

### 1. Registrar o primeiro usuário admin

O primeiro usuário registrado na base vira `ADMIN`:

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@example.com",
    "password": "sua_senha_segura"
  }'
```

Você recebe um `accessToken`. Guarde esse token para os próximos passos.

### 2. Criar um plano

```bash
curl -X POST http://localhost:8080/api/v1/admin/plans \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <accessToken>" \
  -d '{
    "name": "Plano VIP Mensal",
    "description": "Acesso VIP por 30 dias",
    "durationDays": 30,
    "price": 15.00
  }'
```

A resposta retorna o plano criado com seu `id` (por exemplo, `1`).

### 3. Gerar uma licença

Substitua `planId` pelo ID do plano e `userId` pelo usuário que vai receber a licença:

```bash
curl -X POST http://localhost:8080/api/v1/admin/licenses/generate \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <accessToken>" \
  -d '{
    "planId": 1,
    "userId": 1
  }'
```

Resposta esperada:

```json
{
  "id": 1,
  "licenseKey": "AHC-XXXX-XXXX-XXXX-XXXX",
  "status": "PENDING"
}
```

### 4. Configurar o cliente do jogo

No cliente do mod (`AutoHomeClient`), configure o mesmo valor de `AH_CLIENT_SECRET` definido no servidor. Ele é enviado no header:

```http
X-AH-Token: <seu-client-secret>
```

### 5. Obter o UUID do jogador

No jogo, o UUID do jogador deve ser enviado como `minecraftUuid` na ativação. Esse UUID é a identidade principal usada pela API para verificar se a licença pertence à conta correta — não substitua pelo nome do jogador.

### 6. Ativar a licença no jogo

```bash
curl -X POST http://localhost:8080/api/v1/licenses/activate \
  -H "Content-Type: application/json" \
  -H "X-AH-Token: <seu-client-secret>" \
  -d '{
    "licenseKey": "AHC-XXXX-XXXX-XXXX-XXXX",
    "minecraftUuid": "<uuid-do-jogador>",
    "minecraftName": "<nome-do-jogador>"
  }'
```

Se tudo estiver correto, a API responde com status `ACTIVE`.

### 7. Validar a licença na inicialização do cliente

```bash
curl -X POST http://localhost:8080/api/v1/licenses/validate \
  -H "Content-Type: application/json" \
  -H "X-AH-Token: <seu-client-secret>" \
  -d '{
    "licenseKey": "AHC-XXXX-XXXX-XXXX-XXXX",
    "minecraftUuid": "<uuid-do-jogador>",
    "clientVersion": "1.0.0"
  }'
```

Resposta esperada em caso de sucesso:

```json
{
  "status": "ACTIVE",
  "message": "Licença válida.",
  "expiresAt": "2026-08-31T00:00:00Z"
}
```

### 8. Heartbeat da sessão

O cliente envia `heartbeat` em segundo plano para manter a sessão ativa e detectar revogações:

```bash
curl -X POST http://localhost:8080/api/v1/licenses/heartbeat \
  -H "Content-Type: application/json" \
  -H "X-AH-Token: <seu-client-secret>" \
  -d '{
    "licenseKey": "AHC-XXXX-XXXX-XXXX-XXXX",
    "minecraftUuid": "<uuid-do-jogador>"
  }'
```

Resposta esperada:

```json
{
  "status": "ACTIVE"
}
```

## Simulação de compra em ambiente local

No estado atual da API, o checkout público de pagamentos ainda é uma camada futura. Para simular o fluxo completo localmente:

1. Registre a conta do usuário em `POST /api/v1/auth/register`.
2. Crie um plano em `POST /api/v1/admin/plans`.
3. Gere a licença via `POST /api/v1/admin/licenses/generate`.
4. Use a `licenseKey` gerada no cliente do jogo com o `minecraftUuid` correspondente.

## Regras de negócio

- **1 licença = 1 conta Minecraft** (vincular novamente renova/acumula a duração VIP na mesma conta).
- A licença não fica presa a hardware nem a IP fixo.
- `minecraftUuid` é a fonte da verdade para vinculação da conta.
- Status possíveis: `PENDING`, `ACTIVE`, `EXPIRED`, `REVOKED` e `SUSPENDED`.

## Segurança

- Autenticação **JWT** em endpoints de painel/administração.
- Filtro dedicado `ClientSecretFilter` validando `X-AH-Token` nos endpoints do cliente.
- Senhas de usuários armazenadas com hash **BCrypt**.
- Todas as credenciais sensíveis (`DB_PASS`, `JWT_SECRET`, `AH_CLIENT_SECRET`) são lidas exclusivamente de variáveis de ambiente — nunca versionadas no código.

## Dicas de teste local

- Use exatamente o mesmo `AH_CLIENT_SECRET` no backend e no cliente do jogo.
- Envie o UUID oficial do jogador, não o nickname.
- Teste na ordem: `activate` → `validate` → `heartbeat`.
- Se o cliente receber `ACCOUNT_MISMATCH`, verifique se o UUID enviado corresponde ao UUID vinculado à licença.
