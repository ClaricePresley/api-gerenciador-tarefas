package br.com.gerenciadortarefas.service;

import br.com.gerenciadortarefas.dto.PaginaResponse;
import br.com.gerenciadortarefas.dto.UsuarioResponse;
import br.com.gerenciadortarefas.exception.RecursoNaoEncontradoException;
import br.com.gerenciadortarefas.repository.UsuarioRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<UsuarioResponse> listar(Pageable pageable) {
        return PaginaResponse.de(usuarioRepository.findAll(pageable), UsuarioResponse::de);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return usuarioRepository.findById(id)
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário com id " + id + " não encontrado."));
    }
}
