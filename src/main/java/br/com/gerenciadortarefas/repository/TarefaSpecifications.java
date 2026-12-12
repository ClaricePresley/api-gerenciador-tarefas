package br.com.gerenciadortarefas.repository;

import br.com.gerenciadortarefas.domain.Prioridade;
import br.com.gerenciadortarefas.domain.StatusTarefa;
import br.com.gerenciadortarefas.domain.Tarefa;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/**
 * Filtros dinâmicos da listagem de tarefas. Cada método devolve null quando o
 * filtro não foi informado, e o Spring Data simplesmente ignora esse pedaço.
 */
public final class TarefaSpecifications {

    private TarefaSpecifications() {
    }

    public static Specification<Tarefa> doUsuario(Long usuarioId) {
        return usuarioId == null ? null
                : (root, query, cb) -> cb.equal(root.get("usuario").get("id"), usuarioId);
    }

    public static Specification<Tarefa> comStatus(StatusTarefa status) {
        return status == null ? null
                : (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Tarefa> comPrioridade(Prioridade prioridade) {
        return prioridade == null ? null
                : (root, query, cb) -> cb.equal(root.get("prioridade"), prioridade);
    }

    public static Specification<Tarefa> tituloContem(String texto) {
        return texto == null || texto.isBlank() ? null
                : (root, query, cb) -> cb.like(cb.lower(root.get("titulo")), "%" + texto.trim().toLowerCase() + "%");
    }

    public static Specification<Tarefa> venceAte(LocalDate data) {
        return data == null ? null
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("dataLimite"), data);
    }
}
