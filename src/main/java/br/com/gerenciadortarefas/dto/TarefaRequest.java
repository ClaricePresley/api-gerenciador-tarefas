package br.com.gerenciadortarefas.dto;

import br.com.gerenciadortarefas.domain.Prioridade;
import br.com.gerenciadortarefas.domain.StatusTarefa;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TarefaRequest(
        @Schema(example = "Estudar Spring Security")
        @NotBlank(message = "O título é obrigatório")
        @Size(min = 3, max = 120, message = "O título deve ter entre 3 e 120 caracteres")
        String titulo,

        @Schema(example = "Revisar filtros JWT e tratamento de exceções")
        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
        String descricao,

        @Schema(description = "Opcional. Padrão: PENDENTE", example = "PENDENTE")
        StatusTarefa status,

        @Schema(example = "ALTA")
        @NotNull(message = "A prioridade é obrigatória (BAIXA, MEDIA ou ALTA)")
        Prioridade prioridade,

        @Schema(example = "2026-12-20")
        @FutureOrPresent(message = "A data limite não pode estar no passado")
        LocalDate dataLimite
) {
}
