# Evidências de funcionamento

Salve os prints/GIFs em `docs/img/` com **exatamente estes nomes**, porque o README já aponta para eles.
Cada print deve mostrar a **URL**, o **status code** e o **JSON de resposta**.

| Arquivo | O que mostrar | Requisição na coleção Postman |
|---|---|---|
| `demo.gif` | GIF curto (20–40 s): login → copiar token → criar tarefa → listar | — |
| `01-cadastro-201.png` | Cadastro com **201 Created** | 1. Sucesso → 1. Cadastro de usuário |
| `02-login-200.png` | Login com **200** e o campo `token` | 1. Sucesso → 2. Login |
| `03-rota-protegida-200.png` | `/api/auth/me` com **200** | 1. Sucesso → 3. Rota protegida |
| `04-sem-token-401.png` | `/api/tarefas` sem token → **401** | 2. Erros → 401 - sem token |
| `05-perfil-errado-403.png` | USER em `/api/usuarios` → **403** | 2. Erros → 403 - USER em rota de ADMIN |
| `06-dados-invalidos-400.png` | Cadastro inválido → **400** com a lista `campos` | 2. Erros → 400 - Cadastro inválido |
| `07-nao-encontrado-404.png` | `/api/tarefas/999999` → **404** | 2. Erros → 404 |
| `08-collection-runner.png` | Resultado do **Run collection** com todos os testes passando | Coleção inteira |
| `09-swagger-producao.png` | Swagger aberto na **URL pública** do Render | — |

## Dicas para capturar

- **Prints no Windows:** `Win + Shift + S`.
- **GIF:** [ScreenToGif](https://www.screentogif.com/) (gratuito). Grave só a janela do Postman ou do navegador.
- Faça os prints com o ambiente **Produção** selecionado no Postman: assim eles provam que o deploy funciona.
- Antes de gravar, faça uma requisição de "aquecimento" (`GET /actuator/health`) para o Render acordar.
