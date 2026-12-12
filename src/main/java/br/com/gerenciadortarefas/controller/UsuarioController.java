package br.com.gerenciadortarefas.controller;

import br.com.gerenciadortarefas.dto.ErroResponse;
import br.com.gerenciadortarefas.dto.PaginaResponse;
import br.com.gerenciadortarefas.dto.UsuarioResponse;
import br.com.gerenciadortarefas.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "3. Usuários (ADMIN)", description = "Rotas exclusivas do perfil ADMIN")
@ApiResponse(responseCode = "401", description = "Sem token ou token inválido",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
@ApiResponse(responseCode = "403", description = "Usuário sem perfil ADMIN",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Listar usuários (paginado)")
    public PaginaResponse<UsuarioResponse> listar(@ParameterObject @PageableDefault(size = 10, sort = "id")
                                                  Pageable pageable) {
        return usuarioService.listar(pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por id")
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public UsuarioResponse buscar(@PathVariable Long id) {
        return usuarioService.buscar(id);
    }
}
