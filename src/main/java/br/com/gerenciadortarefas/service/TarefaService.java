package br.com.gerenciadortarefas.service;

import br.com.gerenciadortarefas.domain.Prioridade;
import br.com.gerenciadortarefas.domain.StatusTarefa;
import br.com.gerenciadortarefas.domain.Tarefa;
import br.com.gerenciadortarefas.domain.Usuario;
import br.com.gerenciadortarefas.dto.PaginaResponse;
import br.com.gerenciadortarefas.dto.TarefaRequest;
import br.com.gerenciadortarefas.dto.TarefaResponse;
import br.com.gerenciadortarefas.exception.RecursoNaoEncontradoException;
import br.com.gerenciadortarefas.repository.TarefaRepository;
import br.com.gerenciadortarefas.repository.UsuarioRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;

import static br.com.gerenciadortarefas.repository.TarefaSpecifications.*;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final UsuarioRepository usuarioRepository;

    public TarefaService(TarefaRepository tarefaRepository, UsuarioRepository usuarioRepository) {
        this.tarefaRepository = tarefaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /** USER vê só as próprias tarefas; ADMIN vê todas. */
    @Transactional(readOnly = true)
    public PaginaResponse<TarefaResponse> listar(Usuario logado, StatusTarefa status, Prioridade prioridade,
                                                 String titulo, LocalDate venceAte, Pageable pageable) {
        Specification<Tarefa> filtro = Specification.allOf(Arrays.asList(
                logado.isAdmin() ? null : doUsuario(logado.getId()),
                comStatus(status),
                comPrioridade(prioridade),
                tituloContem(titulo),
                venceAte(venceAte)));

        return PaginaResponse.de(tarefaRepository.findAll(filtro, pageable), TarefaResponse::de);
    }

    @Transactional(readOnly = true)
    public TarefaResponse buscar(Usuario logado, Long id) {
        return TarefaResponse.de(buscarComPermissao(logado, id));
    }

    @Transactional
    public TarefaResponse criar(Usuario logado, TarefaRequest dados) {
        Usuario dono = usuarioRepository.getReferenceById(logado.getId());
        Tarefa tarefa = new Tarefa(dono);
        tarefa.atualizar(dados.titulo().trim(), dados.descricao(), dados.status(),
                dados.prioridade(), dados.dataLimite());
        Tarefa salva = tarefaRepository.saveAndFlush(tarefa);
        return TarefaResponse.de(salva);
    }

    @Transactional
    public TarefaResponse atualizar(Usuario logado, Long id, TarefaRequest dados) {
        Tarefa tarefa = buscarComPermissao(logado, id);
        tarefa.atualizar(dados.titulo().trim(), dados.descricao(), dados.status(),
                dados.prioridade(), dados.dataLimite());
        return TarefaResponse.de(tarefaRepository.saveAndFlush(tarefa));
    }

    @Transactional
    public TarefaResponse alterarStatus(Usuario logado, Long id, StatusTarefa status) {
        Tarefa tarefa = buscarComPermissao(logado, id);
        tarefa.alterarStatus(status);
        return TarefaResponse.de(tarefaRepository.saveAndFlush(tarefa));
    }

    @Transactional
    public void excluir(Usuario logado, Long id) {
        tarefaRepository.delete(buscarComPermissao(logado, id));
    }

    /**
     * Tarefa de outro usuário responde 404 (e não 403) para não revelar
     * que aquele id existe.
     */
    private Tarefa buscarComPermissao(Usuario logado, Long id) {
        return tarefaRepository.findById(id)
                .filter(t -> logado.isAdmin() || t.pertenceA(logado))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarefa com id " + id + " não encontrada."));
    }
}
