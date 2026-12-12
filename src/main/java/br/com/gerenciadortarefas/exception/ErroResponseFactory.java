package br.com.gerenciadortarefas.exception;

import br.com.gerenciadortarefas.dto.ErroResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Monta o JSON de erro padronizado. Usado pelo GlobalExceptionHandler e também
 * pelos handlers de segurança (401/403), que rodam antes dos controllers.
 */
@Component
public class ErroResponseFactory {

    private final ObjectMapper objectMapper;

    public ErroResponseFactory(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ErroResponse criar(HttpStatus status, String mensagem, HttpServletRequest request,
                              List<ErroResponse.CampoInvalido> campos) {
        return new ErroResponse(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                request.getRequestURI(),
                campos);
    }

    public void escrever(HttpServletResponse response, HttpStatus status, String mensagem,
                         HttpServletRequest request) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getOutputStream(), criar(status, mensagem, request, null));
    }
}
