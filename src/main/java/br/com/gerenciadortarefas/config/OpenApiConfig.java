package br.com.gerenciadortarefas.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gerenciador de Tarefas")
                        .version("1.0.0")
                        .description("""
                                API REST para gerenciar tarefas pessoais, com autenticação JWT e perfis de acesso.

                                **Como testar:**
                                1. `POST /api/auth/register` para criar uma conta;
                                2. `POST /api/auth/login` e copie o `token` da resposta;
                                3. Clique em **Authorize** (cadeado) e cole o token;
                                4. Use as rotas de tarefas.

                                Usuários comuns (USER) só enxergam as próprias tarefas. \
                                Rotas `/api/usuarios` são exclusivas do perfil ADMIN."""))
                .components(new Components().addSecuritySchemes(ESQUEMA, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
