# API Gerenciador de Tarefas

> 🖥️ **Front-end:** https://api-gerenciador-tarefas-hv5r.onrender.com
> 🌐 **API (URL base):** https://api-gerenciador-tarefas-hv5r.onrender.com
> 📘 **Swagger:** https://api-gerenciador-tarefas-hv5r.onrender.com/swagger-ui.html
>
> ⏳ O plano gratuito do Render "dorme" depois de 15 min sem uso. A primeira requisição pode levar cerca de 1 minuto.

![Swagger da API em produção](docs/img/09-swagger-producao.png)

API REST para gerenciar tarefas pessoais, com cadastro e login via **JWT**, perfis de acesso (**USER** e **ADMIN**), CRUD completo, **paginação**, **filtros**, **tratamento global de exceções** com mensagens padronizadas e documentação **Swagger/OpenAPI**.

Projeto final da disciplina, desenvolvido por **Clarice**.

---

## Sumário

- [Stack](#stack)
- [Arquitetura](#arquitetura)
- [Front-end](#front-end)
- [Endpoints](#endpoints)
- [Formato padrão de erro](#formato-padrão-de-erro)
- [Segurança e variáveis de ambiente](#segurança-e-variáveis-de-ambiente)
- [Como rodar localmente](#como-rodar-localmente)
- [Testes](#testes)
- [Deploy (Render)](#deploy-render)
- [Evidências](#evidências)
- [Reflexão: "funciona na minha máquina" × "pronto para produção"](#reflexão)

---

## Stack

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.5 (Web, Data JPA, Security, Validation, Actuator) |
| Autenticação | JWT (jjwt 0.12) + BCrypt |
| Banco | PostgreSQL (produção) · H2 em memória (desenvolvimento) |
| Documentação | springdoc-openapi (Swagger UI) |
| Front-end | HTML, CSS e JavaScript puro, servido pela própria API |
| Testes | JUnit 5 + MockMvc · Coleção Postman · arquivo `.http` |
| Deploy | Docker + Render (Blueprint `render.yaml`) · CI no GitHub Actions |

## Arquitetura

Arquitetura em camadas: cada uma tem uma responsabilidade só.

```
Requisição HTTP
   │
   ▼
JwtAuthenticationFilter ──► valida o token e identifica o usuário
   │                        (sem token / token inválido → 401, perfil errado → 403)
   ▼
Controller  ──► recebe a requisição, valida o corpo (@Valid) e devolve DTOs
   │
   ▼
Service     ──► regras de negócio (ex.: USER só vê as próprias tarefas)
   │
   ▼
Repository  ──► acesso ao banco com Spring Data JPA (+ Specifications para filtros)
   │
   ▼
PostgreSQL / H2

GlobalExceptionHandler ──► transforma qualquer exceção em JSON padronizado (400, 401, 403, 404, 409, 500)
```

```
src/main/java/br/com/gerenciadortarefas
├── config/       SecurityConfig, OpenApiConfig, AdminSeeder
├── controller/   AuthController, TarefaController, UsuarioController
├── domain/       Usuario, Tarefa e enums (Perfil, StatusTarefa, Prioridade)
├── dto/          Requests/Responses (records), PaginaResponse, ErroResponse
├── exception/    GlobalExceptionHandler e exceções de negócio
├── repository/   Repositórios JPA e TarefaSpecifications (filtros dinâmicos)
├── security/     JwtService, filtro JWT, handlers de 401 e 403
└── service/      AuthService, TarefaService, UsuarioService
```

Algumas decisões de projeto:

- **DTOs separados das entidades**: a senha nunca aparece numa resposta.
- **Tarefa de outro usuário responde 404, não 403**, para não revelar que aquele id existe.
- **Login com e-mail inexistente e com senha errada dão a mesma mensagem**, pelo mesmo motivo.
- **Todo cadastro público recebe perfil USER.** O ADMIN é criado só por variável de ambiente.

## Front-end

Uma página simples em `src/main/resources/static/index.html` (HTML, CSS e JavaScript puro, sem framework) para visualizar a API funcionando. Ela é servida pelo próprio Spring Boot, então abre no mesmo endereço do deploy e não precisa de servidor separado.

| Funcionalidade | Endpoint usado |
|---|---|
| Criar conta | `POST /api/auth/register` |
| Entrar (guarda o token JWT no navegador) | `POST /api/auth/login` |
| Listar tarefas com busca, filtros e paginação | `GET /api/tarefas` |
| Criar tarefa | `POST /api/tarefas` |
| Mudar o status | `PATCH /api/tarefas/{id}/status` |
| Excluir tarefa | `DELETE /api/tarefas/{id}` |

As mensagens de erro da API (400, 401, 404…) aparecem na própria tela, usando o formato padrão de erro. Se o token expirar, a página volta para a tela de login.

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| POST | `/api/auth/register` | Público | Cadastra usuário (perfil USER) |
| POST | `/api/auth/login` | Público | Faz login e retorna o token JWT |
| GET | `/api/auth/me` | Autenticado | Dados do usuário logado |
| GET | `/api/tarefas` | Autenticado | Lista com paginação e filtros |
| GET | `/api/tarefas/{id}` | Autenticado | Busca por id |
| POST | `/api/tarefas` | Autenticado | Cria tarefa |
| PUT | `/api/tarefas/{id}` | Autenticado | Atualiza tarefa |
| PATCH | `/api/tarefas/{id}/status` | Autenticado | Altera só o status |
| DELETE | `/api/tarefas/{id}` | Autenticado | Exclui tarefa |
| GET | `/api/usuarios` | **ADMIN** | Lista usuários (paginado) |
| GET | `/api/usuarios/{id}` | **ADMIN** | Busca usuário |
| GET | `/actuator/health` | Público | Health check (usado pelo Render) |

**Paginação e filtros** em `GET /api/tarefas`:

| Parâmetro | Exemplo | Descrição |
|---|---|---|
| `status` | `PENDENTE`, `EM_ANDAMENTO`, `CONCLUIDA` | Filtra por status |
| `prioridade` | `BAIXA`, `MEDIA`, `ALTA` | Filtra por prioridade |
| `titulo` | `relatorio` | Busca parcial no título, sem diferenciar maiúsculas |
| `venceAte` | `2027-01-31` | Data limite até a data informada |
| `page` / `size` | `0` / `10` | Página (começa em 0) e tamanho (máx. 50) |
| `sort` | `dataLimite,asc` | Ordenação |

Exemplo: `GET /api/tarefas?status=PENDENTE&prioridade=ALTA&page=0&size=5&sort=dataLimite,asc`

```json
{
  "conteudo": [
    {
      "id": 1,
      "titulo": "Preparar apresentação final",
      "status": "PENDENTE",
      "prioridade": "ALTA",
      "dataLimite": "2027-01-31",
      "usuarioId": 3,
      "usuarioNome": "Clarice"
    }
  ],
  "pagina": 0,
  "tamanho": 5,
  "totalElementos": 1,
  "totalPaginas": 1,
  "primeira": true,
  "ultima": true
}
```

## Formato padrão de erro

Toda resposta de erro segue o mesmo formato, gerado pelo `GlobalExceptionHandler` (e pelos handlers de segurança, no caso de 401 e 403):

```json
{
  "timestamp": "2026-12-09T14:32:10.123-03:00",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos. Verifique os campos informados.",
  "caminho": "/api/auth/register",
  "campos": [
    { "campo": "email", "mensagem": "Informe um e-mail válido" },
    { "campo": "senha", "mensagem": "A senha deve ter entre 6 e 72 caracteres" }
  ]
}
```

| Status | Quando acontece |
|---|---|
| 400 | Campos inválidos, JSON mal formado, enum inexistente, filtro ou ordenação inválidos |
| 401 | Sem token, token inválido/expirado, login com credenciais erradas |
| 403 | Usuário USER acessando rota de ADMIN |
| 404 | Tarefa/usuário inexistente (ou tarefa de outro usuário), rota inexistente |
| 409 | E-mail já cadastrado |
| 500 | Erro inesperado (registrado no log, sem expor detalhes internos) |

## Segurança e variáveis de ambiente

Nenhuma senha ou chave fica no código nem no repositório. Tudo que é sensível vem de variáveis de ambiente:

| Variável | Obrigatória | Descrição |
|---|---|---|
| `JWT_SECRET` | Sim | Chave de assinatura do JWT (mín. 32 caracteres). A API não sobe sem ela. |
| `JWT_EXPIRACAO_MINUTOS` | Não | Validade do token (padrão 120) |
| `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Não | Se definidas, criam um usuário ADMIN ao iniciar |
| `DB_URL` ou `DB_HOST`/`DB_PORT`/`DB_NAME` | Em produção | Conexão com o PostgreSQL |
| `DB_USERNAME` / `DB_PASSWORD` | Em produção | Credenciais do banco |
| `SPRING_PROFILES_ACTIVE` | Em produção | `prod` |

- Localmente, os valores ficam num arquivo `.env` (listado no `.gitignore`). O modelo é o [`.env.example`](.env.example).
- No Render, o `JWT_SECRET` é **gerado automaticamente** pelo Blueprint e as credenciais do banco são injetadas pela própria plataforma.
- Os testes automatizados geram um segredo aleatório a cada execução.
- Senhas são salvas com **BCrypt**.

## Como rodar localmente

Pré-requisitos: **JDK 21** e Maven (o IntelliJ já traz o Maven embutido).

```bash
# 1. Clonar
git clone https://github.com/ClaricePresley/api-gerenciador-tarefas.git
cd api-gerenciador-tarefas

# 2. Criar o .env a partir do modelo e preencher o JWT_SECRET
cp .env.example .env

# 3. Rodar (usa H2 em memória, não precisa instalar banco)
mvn spring-boot:run
```

No IntelliJ: abra a pasta do projeto, espere o Maven baixar as dependências e rode a classe `GerenciadorTarefasApplication`.

Acesse http://localhost:8080/swagger-ui.html.

Para usar **PostgreSQL local**, preencha `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` no `.env` e rode com o perfil `prod`.

## Testes

### Testes automatizados (JUnit + MockMvc)

```bash
mvn test
```

O arquivo [`ApiIntegrationTest`](src/test/java/br/com/gerenciadortarefas/ApiIntegrationTest.java) cobre:

- **Sucesso:** cadastro, login com token, rota protegida, CRUD completo, paginação com filtros, acesso de ADMIN e Swagger disponível.
- **Erros esperados:** 401 sem token e com token inválido, 401 com senha errada, 403 com perfil errado, 400 com dados, enum, filtro e ordenação inválidos, 404 para tarefa inexistente e de outro usuário, 409 com e-mail duplicado.

Os testes também rodam a cada push no GitHub Actions ([`.github/workflows/ci.yml`](.github/workflows/ci.yml)).

### Coleção Postman

Arquivos em [`postman/`](postman):

- `colecao-api-tarefas.postman_collection.json` — coleção com testes automáticos em cada requisição
- `ambiente-local.postman_environment.json` — `baseUrl = http://localhost:8080`
- `ambiente-producao.postman_environment.json` — `baseUrl` apontando para o deploy

Como usar: **Import** dos três arquivos → escolha o ambiente no canto superior direito → clique com o botão direito na coleção → **Run collection**. Rode as pastas na ordem (1. Sucesso → 2. Erros esperados → 3. Limpeza). O e-mail do cadastro é gerado automaticamente a cada execução, e o token do login é guardado sozinho.

### Arquivo `.http` (bônus)

[`http/api-tarefas.http`](http/api-tarefas.http) já aponta para a URL do deploy. É só abrir no IntelliJ e clicar no ▶ de cada requisição, de cima para baixo.

## Deploy (Render)

1. Suba o repositório para o GitHub.
2. No [Render](https://render.com): **New → Blueprint** → selecione o repositório.
3. O Render lê o [`render.yaml`](render.yaml) e cria:
   - o banco PostgreSQL gratuito `tarefas-db`;
   - o serviço web via [`Dockerfile`](Dockerfile), com `JWT_SECRET` gerado e as credenciais do banco injetadas.
4. Preencha `ADMIN_EMAIL` e `ADMIN_PASSWORD` quando o Render pedir.
5. Depois do deploy, acesse `https://api-gerenciador-tarefas-hv5r.onrender.com/swagger-ui.html`.

> O PostgreSQL gratuito do Render expira depois de 30 dias. Se isso acontecer, crie outro banco e atualize as variáveis `DB_*`.

## Evidências

Prints e GIFs dos fluxos principais (status code + JSON) ficam em [`docs/`](docs). A lista completa está em [`docs/EVIDENCIAS.md`](docs/EVIDENCIAS.md).

| Fluxo | Evidência |
|---|---|
| Cadastro (201) | ![](docs/img/01-cadastro-201.png) |
| Login com token (200) | ![](docs/img/02-login-200.png) |
| Rota protegida (200) | ![](docs/img/03-rota-protegida-200.png) |
| Sem token (401) | ![](docs/img/04-sem-token-401.png) |
| Perfil errado (403) | ![](docs/img/05-perfil-errado-403.png) |
| Dados inválidos (400) | ![](docs/img/06-dados-invalidos-400.png) |
| Não encontrado (404) | ![](docs/img/07-nao-encontrado-404.png) |
| Collection Runner | ![](docs/img/08-collection-runner.png) |
| Swagger em produção | ![](docs/img/09-swagger-producao.png) |
| Criar tarefa (201) | ![](docs/img/11-criar-tarefa-201.png) |
| Criar segunda tarefa (201) | ![](docs/img/12-criar-segunda-tarefa-201.png) |
| Listar com paginação e filtro (200) | ![](docs/img/13-listar-paginacao-200.png) |
| Buscar tarefa por id (200) | ![](docs/img/14-buscar-por-id-200.png) |
| Atualizar tarefa - PUT (200) | ![](docs/img/15-atualizar-put-200.png) |
| Alterar status - PATCH (200) | ![](docs/img/16-alterar-status-patch-200.png) |

---

## Reflexão

> **Qual a diferença entre "funciona na minha máquina" e "está pronto para produção"? Por que a tríade Documentação (Swagger), Testes (Coleções/QA) e Deploy (Nuvem) separa um projeto de estudante de um projeto profissional?**

"Funciona na minha máquina" quer dizer que o código rodou **num ambiente perfeito e controlado**: um único usuário (eu), banco local sempre ligado, rede sem latência, as variáveis configuradas na mão, a versão certa do Java instalada e nenhuma pessoa tentando quebrar nada. Nesse cenário quase tudo funciona.

"Pronto para produção" quer dizer que o sistema **continua funcionando quando essas garantias somem**:

- **Rede:** o banco pode estar em outro servidor, demorar para responder ou "dormir", como acontece no plano gratuito. O proxy da nuvem muda o protocolo (HTTP → HTTPS), e a aplicação precisa respeitar isso (aqui, com `forward-headers-strategy`).
- **Segurança:** a API fica exposta na internet. Segredos não podem estar no código, senhas precisam de hash, rotas precisam de autenticação e autorização, e mensagens de erro não podem vazar detalhes internos.
- **Concorrência:** vários usuários usam ao mesmo tempo. Um não pode ver os dados do outro, e o sistema precisa ser *stateless* (por isso JWT, em vez de sessão em memória).
- **Configuração:** o ambiente é diferente (outro banco, outra porta, outro sistema operacional). Por isso a configuração vem de variáveis de ambiente e a aplicação roda num container Docker, que é igual em qualquer lugar.

A tríade é o que **prova** que o sistema está pronto, em vez de apenas afirmar:

- **Documentação (Swagger):** um contrato público e sempre atualizado. Outra pessoa (o professor, um front-end, outra equipe) consegue usar a API sem me perguntar nada.
- **Testes (JUnit + Postman):** mostram que o sistema é **previsível**. Ele não só acerta no caminho feliz, como também erra do jeito certo: 400 para dado inválido, 401 sem token, 403 sem permissão, 404 para o que não existe, e nunca um 500 inesperado. E como os testes rodam no CI, qualquer alteração que quebre algo é detectada na hora.
- **Deploy (nuvem):** tira o projeto do ambiente perfeito e o coloca no mundo real, onde qualquer pessoa pode acessar.


