# Roteiro do pitch (10 minutos)

**Antes de começar (5 min antes):** abra `https://api-gerenciador-tarefas-hv5r.onrender.com/actuator/health` para acordar o servidor. Deixe abertos: Swagger em produção, Postman com o ambiente **Produção**, README no GitHub e o IntelliJ com o projeto.

| Tempo | Parte | O que mostrar / falar |
|---|---|---|
| 0:00–1:00 | **Problema e solução** | "Uma API para organizar tarefas pessoais, com login, perfis de acesso e paginação, publicada na nuvem." Mostre o README (link do deploy no topo e o GIF). |
| 1:00–3:00 | **Arquitetura** | No IntelliJ, mostre as pastas: controller → service → repository. Explique o fluxo de uma requisição passando pelo filtro JWT. Destaque os DTOs (a senha nunca sai na resposta) e o `GlobalExceptionHandler`. |
| 3:00–6:00 | **Demo no Swagger (produção)** | 1) `register` → 201. 2) `login` → copiar o token. 3) **Authorize** com o token. 4) Criar tarefa → 201. 5) Listar com `prioridade=ALTA&size=5` → mostrar a paginação no JSON. 6) PATCH status → CONCLUIDA. |
| 6:00–8:00 | **Erros planejados** | No Postman: 401 sem token, 403 com USER em `/api/usuarios`, 400 com cadastro inválido (mostrar a lista `campos`), 404 com id inexistente. Frase-chave: *"A API nunca devolve 500 para erro do cliente: cada erro tem status e mensagem padronizados."* |
| 8:00–9:00 | **Qualidade e segurança** | Rode a coleção inteira no **Collection Runner**: todos os testes verdes. Mostre o `.env.example` e o `render.yaml`: nenhum segredo no código, e o `JWT_SECRET` é gerado pelo Render. Mencione o CI no GitHub Actions rodando os testes. |
| 9:00–10:00 | **Fechamento** | Responda a reflexão em uma frase: *"Na minha máquina o ambiente é perfeito; em produção há rede, segurança e vários usuários. Swagger, testes e deploy provam que o sistema é previsível fora do ambiente perfeito."* Abra para perguntas. |

## Perguntas prováveis

- **Por que a tarefa de outro usuário dá 404 e não 403?** Para não revelar que aquele id existe.
- **Onde fica o JWT_SECRET?** Em variável de ambiente: no `.env` local (fora do Git) e gerado pelo Render em produção.
- **Por que H2 local e PostgreSQL em produção?** Para qualquer pessoa rodar o projeto sem instalar banco. O perfil `prod` troca para PostgreSQL só por configuração, sem mudar código.
- **Como a paginação funciona?** O Spring Data recebe `page`, `size` e `sort` e gera o `LIMIT/OFFSET` e o `ORDER BY` no SQL. Os filtros são `Specifications` combinadas dinamicamente.
