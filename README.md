# Voll.med — plataforma clínica

Aplicação de demonstração em Java 25, Spring Boot 4, React/TypeScript e PostgreSQL. Os três portais são aplicações independentes, cada um com seu próprio build e container; todos consomem a API exclusivamente por HTTP/REST.

## Arquitetura e portas

| Serviço | Diretório/imagem | Endereço local |
|---|---|---|
| Portal Administrativo | `frontend-admin/` | http://localhost:8081 |
| Portal do Paciente | `frontend-patient/` | http://localhost:8082 |
| Portal Médico | `frontend-doctor/` | http://localhost:8083 |
| API Spring Boot | `backend/` | http://localhost:8080 |
| Mailpit — inspeção de e-mails | container `mail` | http://localhost:8025 |
| SMTP Mailpit | rede Docker interna | `mail:1025` |
| Redis — cache interno | container `redis` | somente rede Docker |
| PostgreSQL | container `postgres` | localhost:5432 |

O Compose mantém os serviços na rede `vollmed`. Os portais são servidos separadamente por Nginx com fallback de navegação SPA. O banco usa o volume nomeado `postgres_data`; a API aplica as migrations Flyway ao iniciar. Redis é autenticado e não publica porta no host. Mailpit captura as mensagens para desenvolvimento e demonstração, sem enviá-las a destinatários externos.

## Executar com Docker

Pré-requisito: Docker Desktop/Engine com Docker Compose v2.

1. Copie `.env.example` para `.env`.
2. Substitua `POSTGRES_PASSWORD` e `JWT_SECRET` por valores fortes locais. `JWT_SECRET` deve ter pelo menos 32 caracteres. `DEMO_ACCOUNT_PASSWORD` define a senha comum das contas de demonstração.
3. Na raiz do projeto, execute:

```powershell
docker compose up --build
```

O PostgreSQL e o Mailpit precisam estar saudáveis antes da API; os três portais aguardam a API. Para parar mantendo o volume: `docker compose down`. `docker compose down -v` também apaga permanentemente o banco local.

Portas publicadas podem ser alteradas no `.env` por `BACKEND_PORT`, `ADMIN_PORTAL_PORT`, `PATIENT_PORTAL_PORT`, `DOCTOR_PORTAL_PORT`, `POSTGRES_HOST_PORT` e `MAILPIT_WEB_PORT`. O SMTP não é publicado no host; a API o acessa pela rede Docker.

## Contas de demonstração

Com `DEMO_DATA_ENABLED=true` (padrão do exemplo), carregue os dados pelo botão **Preparar contas de demonstração** na entrada administrativa ou por:

```powershell
curl.exe -X POST http://localhost:8080/api/seed
```

O seed cria médicos, pacientes, consultas e contas vinculadas para os três perfis:

| Perfil / portal | Usuário |
|---|---|
| ADMIN — Portal Administrativo | `admin@vollmed.demo.invalid` |
| MEDICO — Portal Médico | `ana.costa.demo@example.invalid`, `rafael.nogueira.demo@example.invalid`, `juliana.freitas.demo@example.invalid` |
| PACIENTE — Portal do Paciente | `lia.martins.demo@example.invalid`, `caio.ribeiro.demo@example.invalid`, `nina.carvalho.demo@example.invalid` |

A senha padrão local é `Demo@12345` (ou o valor de `DEMO_ACCOUNT_PASSWORD`). Troque-a antes de compartilhar o ambiente. Esses usuários e dados são exclusivamente fictícios; os endereços `.invalid` são reservados e não recebem mensagens reais.

## Funcionalidades por perfil

- **Administrativo:** visão geral da clínica, médicos, pacientes, consultas, painel diário com filtros por data/médico/status/prioridade, priorização e encaminhamento manual para outro profissional, além do controle de dados de demonstração. O acesso às rotas de gestão exige `ADMIN`.
- **Paciente:** cadastro próprio em `/api/auth/register`, catálogo de especialidades/profissionais, agendamento, remarcação/cancelamento de consultas futuras próprias, histórico, documentos clínicos liberados e avaliação pós-consulta. Evoluções e documentos aparecem somente quando liberados após conclusão; o backend deriva o paciente do JWT.
- **Médico:** agenda filtrada pela identidade do JWT e data selecionada, listas de consultas aguardando, em atendimento, aguardando retorno e concluídas, controle independente de início/fim do turno, prioridade, evolução e emissão de documentos clínicos. Retornos podem ser indicados com data sem reservar um novo horário e permanecem vinculados ao médico responsável, salvo encaminhamento administrativo. Evoluções/documentos só são liberados ao paciente após a conclusão.
- **Cache:** catálogo, painel operacional, agendas e consultas/documentos do paciente usam cache-aside do Spring Cache com Redis e TTLs configurados no backend. Escritas de agenda, prioridade, encaminhamento, turno, seed e documentos invalidam os caches correspondentes.
- Todos os portais compartilham o mesmo favicon, permitem alternar entre tema claro/escuro e guardam o tema no `localStorage`, respeitando a preferência do sistema no primeiro acesso. Tokens JWT ficam em `sessionStorage` e são removidos ao sair.

## API e segurança

- `POST /login` — autenticação; retorna JWT, perfil e nome.
- `POST /api/auth/register` — cadastro de paciente.
- `GET /api/auth/me` — perfil da sessão autenticada.
- `GET /api/catalogo/medicos` e `/api/catalogo/especialidades` — catálogo público sem dados pessoais desnecessários.
- `GET/POST /api/paciente/me/consultas`, `DELETE /api/paciente/me/consultas/{id}`, `PATCH /api/paciente/me/consultas/{id}/remarcar` — agenda do paciente autenticado.
- `POST /api/paciente/me/consultas/{id}/avaliacao` e `GET /api/paciente/me/documentos` — satisfação e documentos liberados para o paciente.
- `GET /api/medico/me/consultas?data=AAAA-MM-DD`, `PATCH /api/medico/me/consultas/{id}` — agenda por data (inclui retornos previstos) e atualizações do médico autenticado; estados incluem `Agendada`, `EmAtendimento`, `AguardandoRetorno` e `Realizada`.
- `GET /api/medico/me/turno`, `POST /api/medico/me/turno/iniciar` e `POST /api/medico/me/turno/encerrar` — turno independente da fila.
- `PATCH /api/medico/me/consultas/{id}/prioridade` e `GET/POST /api/medico/me/consultas/{id}/documentos` — prioridade e documentos clínicos do atendimento do próprio médico.
- `GET /api/admin/dashboard`, `GET /api/admin/consultas`, `PATCH /api/admin/consultas/{id}/prioridade` e `PATCH /api/admin/consultas/{id}/medico` — painel e manejo operacional administrativo.
- `GET/POST /api/seed` — consultar/carregar demonstração quando habilitada; `DELETE /api/seed` exige perfil administrativo.
- Rotas administrativas preexistentes (`/medicos`, `/pacientes`, `/consultas` e `/usuarios`) exigem `ADMIN`. CORS usa a lista `FRONTEND_ORIGINS`.

Desative `DEMO_DATA_ENABLED` em produção, configure segredos exclusivos, restrinja as origens CORS e substitua o Mailpit por um relay SMTP autenticado antes de enviar e-mails reais. Mailpit não é um servidor de entrega de e-mail.

## Limites funcionais atuais

Este workspace cobre os fluxos operacionais e clínicos listados acima, mas ainda não implementa módulos persistidos de convênios, tabela de procedimentos/preços, cobrança/faturamento, repasses, estoque, gateway de pagamento, anexos/baixar arquivos ou integração com laboratórios. O agendamento também não oferece uma grade dinâmica de disponibilidade: o formulário apresenta horários de demonstração e o backend valida conflitos e antecedência. Documentos clínicos são registros informativos em texto; não substituem assinatura digital, receita regulamentada ou integração com prontuário certificado.

## E-mails de notificação

O backend usa `spring-boot-starter-mail` e envia mensagens HTML para cadastro, confirmação e cancelamento de consulta. O serviço Mailpit recebe as mensagens via SMTP na porta interna `1025`; visualize conteúdo e templates renderizados em http://localhost:8025.

## Desenvolvimento local

- Backend: JDK 25 e PostgreSQL disponíveis; configure as mesmas variáveis de banco, `JWT_SECRET`, `FRONTEND_ORIGINS`, `SMTP_HOST` e `SMTP_PORT`, então execute `cd backend` e `.\mvnw.cmd spring-boot:run`.
- Cada frontend: Node.js 24 ou superior; dentro de `frontend-admin/`, `frontend-patient/` ou `frontend-doctor/`, execute `npm ci` e `npm run dev`. Configure `VITE_API_BASE_URL` para a URL local da API.
- Swagger/OpenAPI não está configurado neste projeto.
