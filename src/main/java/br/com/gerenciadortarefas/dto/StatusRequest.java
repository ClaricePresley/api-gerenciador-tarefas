package br.com.gerenciadortarefas.dto;

import br.com.gerenciadortarefas.domain.StatusTarefa;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(
        @Schema(example = "CONCLUIDA")
        @NotNull(message = "O status é obrigatório (PENDENTE, EM_ANDAMENTO ou CONCLUIDA)")
        StatusTarefa status
) {
}
