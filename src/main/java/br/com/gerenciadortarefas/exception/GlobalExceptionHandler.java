package br.com.gerenciadortarefas.exception;

import br.com.gerenciadortarefas.dto.ErroResponse;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tratamento global de exceções: toda falha vira um ErroResponse com o
 * status HTTP correto, em vez de stack trace ou página HTML de erro.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ErroResponseFactory fabrica;

    public GlobalExceptionHandler(ErroResponseFactory fabrica) {
        this.fabrica = fabrica;
    }

    // 400 — campos do corpo não passaram na validação (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<ErroResponse.CampoInvalido> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ErroResponse.CampoInvalido(e.getField(), e.getDefaultMessage()))
                .toList();
        return responder(HttpStatus.BAD_REQUEST, "Dados inválidos. Verifique os campos informados.", req, campos);
    }

    // 400 — JSON mal formado ou valor de enum/data inválido no corpo
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> corpoIlegivel(HttpMessageNotReadableException ex, HttpServletRequest req) {
        String mensagem = "Corpo da requisição ausente ou com JSON mal formado.";
        if (ex.getCause() instanceof InvalidFormatException ife && !ife.getPath().isEmpty()) {
            String campo = ife.getPath().get(ife.getPath().size() - 1).getFieldName();
            Class<?> tipo = ife.getTargetType();
            if (tipo != null && tipo.isEnum()) {
                String aceitos = Arrays.stream(tipo.getEnumConstants()).map(Object::toString)
                        .collect(Collectors.joining(", "));
                mensagem = "Valor inválido para '" + campo + "'. Valores aceitos: " + aceitos + ".";
            } else {
                mensagem = "Valor inválido para '" + campo + "'.";
            }
        }
        return responder(HttpStatus.BAD_REQUEST, mensagem, req, null);
    }

    // 400 — parâmetro de URL com tipo errado (ex.: status=XYZ ou id=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        String mensagem = "Valor inválido para o parâmetro '" + ex.getName() + "'.";
        Class<?> tipo = ex.getRequiredType();
        if (tipo != null && tipo.isEnum()) {
            String aceitos = Arrays.stream(tipo.getEnumConstants()).map(Object::toString)
                    .collect(Collectors.joining(", "));
            mensagem += " Valores aceitos: " + aceitos + ".";
        }
        return responder(HttpStatus.BAD_REQUEST, mensagem, req, null);
    }

    // 400 — parâmetro obrigatório faltando
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> parametroFaltando(MissingServletRequestParameterException ex,
                                                          HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST,
                "Parâmetro obrigatório ausente: '" + ex.getParameterName() + "'.", req, null);
    }

    // 400 — ordenação por campo que não existe (ex.: sort=xyz)
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErroResponse> ordenacaoInvalida(PropertyReferenceException ex, HttpServletRequest req) {
        return responder(HttpStatus.BAD_REQUEST,
                "Não é possível ordenar pelo campo '" + ex.getPropertyName() + "'.", req, null);
    }

    // 400 — Spring Data às vezes embrulha o erro de ordenação inválida
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ResponseEntity<ErroResponse> usoInvalido(InvalidDataAccessApiUsageException ex, HttpServletRequest req) {
        if (ex.getCause() instanceof PropertyReferenceException pre) {
            return ordenacaoInvalida(pre, req);
        }
        return inesperado(ex, req);
    }

    // 401 — login com e-mail ou senha errados
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErroResponse> credenciais(BadCredentialsException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNAUTHORIZED, ex.getMessage(), req, null);
    }

    // 403 — caso algum controller lance AccessDeniedException diretamente
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErroResponse> acessoNegado(AccessDeniedException ex, HttpServletRequest req) {
        return responder(HttpStatus.FORBIDDEN, "Você não tem permissão para acessar este recurso.", req, null);
    }

    // 404 — recurso não encontrado
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
    }

    // 404 — rota que não existe
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> rotaInexistente(NoResourceFoundException ex, HttpServletRequest req) {
        return responder(HttpStatus.NOT_FOUND, "Rota não encontrada.", req, null);
    }

    // 405 — método HTTP não suportado na rota
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErroResponse> metodo(HttpRequestMethodNotSupportedException ex, HttpServletRequest req) {
        return responder(HttpStatus.METHOD_NOT_ALLOWED,
                "Método " + ex.getMethod() + " não é suportado nesta rota.", req, null);
    }

    // 415 — Content-Type diferente de JSON
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErroResponse> midia(HttpMediaTypeNotSupportedException ex, HttpServletRequest req) {
        return responder(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content-Type não suportado. Use application/json.", req, null);
    }

    // 409 — conflito de dados (ex.: e-mail já cadastrado)
    @ExceptionHandler(ConflitoException.class)
    public ResponseEntity<ErroResponse> conflito(ConflitoException ex, HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, ex.getMessage(), req, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> integridade(DataIntegrityViolationException ex, HttpServletRequest req) {
        return responder(HttpStatus.CONFLICT, "A operação viola uma regra de integridade dos dados.", req, null);
    }

    // 500 — qualquer outra coisa: registra no log e não expõe detalhes internos
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> inesperado(Exception ex, HttpServletRequest req) {
        log.error("Erro inesperado em {} {}", req.getMethod(), req.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno inesperado. Tente novamente mais tarde.", req, null);
    }

    private ResponseEntity<ErroResponse> responder(HttpStatus status, String mensagem, HttpServletRequest req,
                                                   List<ErroResponse.CampoInvalido> campos) {
        return ResponseEntity.status(status).body(fabrica.criar(status, mensagem, req, campos));
    }
}
