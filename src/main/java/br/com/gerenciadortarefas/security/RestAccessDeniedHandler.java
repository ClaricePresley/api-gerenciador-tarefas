package br.com.gerenciadortarefas.security;

import br.com.gerenciadortarefas.exception.ErroResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 403 — usuário autenticado, mas sem o perfil exigido pela rota.
 */
@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    private final ErroResponseFactory fabrica;

    public RestAccessDeniedHandler(ErroResponseFactory fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        fabrica.escrever(response, HttpStatus.FORBIDDEN,
                "Acesso negado: seu perfil não tem permissão para este recurso.", request);
    }
}
