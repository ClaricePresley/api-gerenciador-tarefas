package br.com.gerenciadortarefas.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Formato padrão de TODAS as respostas de erro da API.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(
        OffsetDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoInvalido> campos
) {
    public record CampoInvalido(String campo, String mensagem) {
    }
}
