package br.com.gerenciadortarefas.dto;

public record TokenResponse(
        String token,
        String tipo,
        long expiraEmSegundos,
        UsuarioResponse usuario
) {
}
