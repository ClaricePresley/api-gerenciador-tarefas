package br.com.gerenciadortarefas.dto;

import br.com.gerenciadortarefas.domain.Prioridade;
import br.com.gerenciadortarefas.domain.StatusTarefa;
import br.com.gerenciadortarefas.domain.Tarefa;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TarefaResponse(
        Long id,
        String titulo,
        String descricao,
        StatusTarefa status,
        Prioridade prioridade,
        LocalDate dataLimite,
        Long usuarioId,
        String usuarioNome,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm
) {
    public static TarefaResponse de(Tarefa tarefa) {
        return new TarefaResponse(
                tarefa.getId(),
                tarefa.getTitulo(),
                tarefa.getDescricao(),
                tarefa.getStatus(),
                tarefa.getPrioridade(),
                tarefa.getDataLimite(),
                tarefa.getUsuario().getId(),
                tarefa.getUsuario().getNome(),
                tarefa.getCriadoEm(),
                tarefa.getAtualizadoEm());
    }
}
