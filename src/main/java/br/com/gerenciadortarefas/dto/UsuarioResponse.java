package br.com.gerenciadortarefas.dto;

import br.com.gerenciadortarefas.domain.Perfil;
import br.com.gerenciadortarefas.domain.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        Perfil perfil,
        LocalDateTime criadoEm
) {
    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getNome(), usuario.getEmail(),
                usuario.getPerfil(), usuario.getCriadoEm());
    }
}
