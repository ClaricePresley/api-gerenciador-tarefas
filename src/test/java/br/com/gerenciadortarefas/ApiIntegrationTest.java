package br.com.gerenciadortarefas;

import br.com.gerenciadortarefas.domain.Perfil;
import br.com.gerenciadortarefas.domain.Usuario;
import br.com.gerenciadortarefas.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração dos fluxos principais. O JWT_SECRET de teste é gerado
 * aleatoriamente a cada execução, então nenhum segredo fica no repositório.
 */
@SpringBootTest(properties = {
        "app.jwt.secret=${random.uuid}${random.uuid}",
        "app.admin.email=",
        "app.admin.senha="
})
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ---------- utilitários ----------

    private String emailUnico() {
        return "user-" + UUID.randomUUID() + "@teste.com";
    }

    private ResultActions enviar(MockHttpServletRequestBuilder req, Object corpo, String token) throws Exception {
        if (corpo != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(corpo));
        }
        if (token != null) {
            req.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return mvc.perform(req);
    }

    private String cadastrarELogar(String email) throws Exception {
        enviar(post("/api/auth/register"), Map.of("nome", "Teste", "email", email, "senha", "senha123"), null)
                .andExpect(status().isCreated());
        return logar(email, "senha123");
    }

    private String logar(String email, String senha) throws Exception {
        String resposta = enviar(post("/api/auth/login"), Map.of("email", email, "senha", senha), null)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(resposta).get("token").asText();
    }

    private long criarTarefa(String token, String titulo, String prioridade) throws Exception {
        String resposta = enviar(post("/api/tarefas"),
                Map.of("titulo", titulo, "prioridade", prioridade), token)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode no = json.readTree(resposta);
        return no.get("id").asLong();
    }

    // ---------- fluxos de sucesso ----------

    @Nested
    @DisplayName("Fluxos de sucesso")
    class Sucesso {

        @Test
        @DisplayName("Cadastro retorna 201 sem expor a senha")
        void cadastro() throws Exception {
            String email = emailUnico();
            enviar(post("/api/auth/register"), Map.of("nome", "Clarice", "email", email, "senha", "senha123"), null)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.email").value(email))
                    .andExpect(jsonPath("$.perfil").value("USER"))
                    .andExpect(jsonPath("$.senha").doesNotExist());
        }

        @Test
        @DisplayName("Login retorna token JWT")
        void login() throws Exception {
            String email = emailUnico();
            enviar(post("/api/auth/register"), Map.of("nome", "Clarice", "email", email, "senha", "senha123"), null);
            enviar(post("/api/auth/login"), Map.of("email", email, "senha", "senha123"), null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isString())
                    .andExpect(jsonPath("$.tipo").value("Bearer"))
                    .andExpect(jsonPath("$.usuario.email").value(email));
        }

        @Test
        @DisplayName("Rota protegida com token retorna 200")
        void rotaProtegida() throws Exception {
            String email = emailUnico();
            String token = cadastrarELogar(email);
            enviar(get("/api/auth/me"), null, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value(email));
        }

        @Test
        @DisplayName("CRUD completo de tarefa")
        void crud() throws Exception {
            String token = cadastrarELogar(emailUnico());

            long id = criarTarefa(token, "Estudar JWT", "ALTA");

            enviar(get("/api/tarefas/" + id), null, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.titulo").value("Estudar JWT"))
                    .andExpect(jsonPath("$.status").value("PENDENTE"));

            enviar(put("/api/tarefas/" + id), Map.of(
                    "titulo", "Estudar JWT e Swagger",
                    "prioridade", "MEDIA",
                    "status", "EM_ANDAMENTO",
                    "dataLimite", LocalDate.now().plusDays(5).toString()), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.titulo").value("Estudar JWT e Swagger"))
                    .andExpect(jsonPath("$.status").value("EM_ANDAMENTO"));

            enviar(patch("/api/tarefas/" + id + "/status"), Map.of("status", "CONCLUIDA"), token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CONCLUIDA"));

            enviar(delete("/api/tarefas/" + id), null, token)
                    .andExpect(status().isNoContent());

            enviar(get("/api/tarefas/" + id), null, token)
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Listagem paginada com filtros")
        void paginacaoEFiltros() throws Exception {
            String token = cadastrarELogar(emailUnico());
            criarTarefa(token, "Tarefa alta 1", "ALTA");
            criarTarefa(token, "Tarefa alta 2", "ALTA");
            criarTarefa(token, "Tarefa baixa", "BAIXA");

            enviar(get("/api/tarefas?prioridade=ALTA&size=1&page=0"), null, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.conteudo", hasSize(1)))
                    .andExpect(jsonPath("$.totalElementos").value(2))
                    .andExpect(jsonPath("$.totalPaginas").value(2))
                    .andExpect(jsonPath("$.pagina").value(0));

            enviar(get("/api/tarefas?titulo=BAIXA"), null, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElementos").value(1))
                    .andExpect(jsonPath("$.conteudo[0].titulo").value("Tarefa baixa"));
        }

        @Test
        @DisplayName("ADMIN acessa a lista de usuários")
        void adminListaUsuarios() throws Exception {
            String email = "admin-" + UUID.randomUUID() + "@teste.com";
            usuarioRepository.save(new Usuario("Admin", email, passwordEncoder.encode("admin123"), Perfil.ADMIN));
            String token = logar(email, "admin123");

            enviar(get("/api/usuarios"), null, token)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.conteudo").isArray());
        }

        @Test
        @DisplayName("Swagger está acessível sem token")
        void swagger() throws Exception {
            mvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("bearerAuth")));
        }
    }

    // ---------- erros esperados ----------

    @Nested
    @DisplayName("Erros esperados")
    class Erros {

        @Test
        @DisplayName("401 sem token")
        void semToken() throws Exception {
            enviar(get("/api/tarefas"), null, null)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.mensagem").isString())
                    .andExpect(jsonPath("$.caminho").value("/api/tarefas"));
        }

        @Test
        @DisplayName("401 com token inválido")
        void tokenInvalido() throws Exception {
            enviar(get("/api/tarefas"), null, "token.falso.123")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.mensagem").value("Token inválido ou expirado."));
        }

        @Test
        @DisplayName("401 no login com senha errada")
        void senhaErrada() throws Exception {
            String email = emailUnico();
            cadastrarELogar(email);
            enviar(post("/api/auth/login"), Map.of("email", email, "senha", "errada!!"), null)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.mensagem").value("E-mail ou senha inválidos."));
        }

        @Test
        @DisplayName("403 quando USER acessa rota de ADMIN")
        void perfilErrado() throws Exception {
            String token = cadastrarELogar(emailUnico());
            enviar(get("/api/usuarios"), null, token)
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.status").value(403));
        }

        @Test
        @DisplayName("400 com dados inválidos no cadastro (lista os campos)")
        void cadastroInvalido() throws Exception {
            enviar(post("/api/auth/register"), Map.of("nome", "", "email", "nao-e-email", "senha", "123"), null)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos", hasSize(3)))
                    .andExpect(jsonPath("$.campos[*].campo", containsInAnyOrder("nome", "email", "senha")));
        }

        @Test
        @DisplayName("400 com prioridade inexistente na tarefa")
        void enumInvalido() throws Exception {
            String token = cadastrarELogar(emailUnico());
            enviar(post("/api/tarefas"), Map.of("titulo", "Teste", "prioridade", "URGENTISSIMA"), token)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.mensagem", containsString("BAIXA, MEDIA, ALTA")));
        }

        @Test
        @DisplayName("400 com filtro de status inválido")
        void filtroInvalido() throws Exception {
            String token = cadastrarELogar(emailUnico());
            enviar(get("/api/tarefas?status=XYZ"), null, token)
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("400 com ordenação por campo inexistente")
        void ordenacaoInvalida() throws Exception {
            String token = cadastrarELogar(emailUnico());
            enviar(get("/api/tarefas?sort=campoQueNaoExiste"), null, token)
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("404 para tarefa inexistente")
        void naoEncontrada() throws Exception {
            String token = cadastrarELogar(emailUnico());
            enviar(get("/api/tarefas/999999"), null, token)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.mensagem").value("Tarefa com id 999999 não encontrada."));
        }

        @Test
        @DisplayName("404 para tarefa de outro usuário")
        void tarefaDeOutroUsuario() throws Exception {
            String tokenDono = cadastrarELogar(emailUnico());
            long id = criarTarefa(tokenDono, "Privada", "BAIXA");
            String tokenOutro = cadastrarELogar(emailUnico());
            enviar(get("/api/tarefas/" + id), null, tokenOutro)
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("409 com e-mail já cadastrado")
        void emailDuplicado() throws Exception {
            String email = emailUnico();
            cadastrarELogar(email);
            enviar(post("/api/auth/register"), Map.of("nome", "Outra", "email", email, "senha", "senha123"), null)
                    .andExpect(status().isConflict());
        }
    }
}
