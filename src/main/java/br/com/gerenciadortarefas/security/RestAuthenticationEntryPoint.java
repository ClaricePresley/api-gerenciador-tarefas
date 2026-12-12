package br.com.gerenciadortarefas.security;

import br.com.gerenciadortarefas.exception.ErroResponseFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 401 — chamado quando uma rota protegida é acessada sem token válido.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ErroResponseFactory fabrica;

    public RestAuthenticationEntryPoint(ErroResponseFactory fabrica) {
        this.fabrica = fabrica;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object erroToken = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERRO_TOKEN);
        String mensagem = erroToken != null
                ? erroToken.toString()
                : "Autenticação necessária. Envie o header Authorization: Bearer <token>.";
        fabrica.escrever(response, HttpStatus.UNAUTHORIZED, mensagem, request);
    }
}
