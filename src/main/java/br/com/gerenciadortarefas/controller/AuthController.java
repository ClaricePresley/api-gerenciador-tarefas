package br.com.gerenciadortarefas.controller;

import br.com.gerenciadortarefas.domain.Usuario;
import br.com.gerenciadortarefas.dto.ErroResponse;
import br.com.gerenciadortarefas.dto.LoginRequest;
import br.com.gerenciadortarefas.dto.RegistroRequest;
import br.com.gerenciadortarefas.dto.TokenResponse;
import br.com.gerenciadortarefas.dto.UsuarioResponse;
import br.com.gerenciadortarefas.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Autenticação", description = "Cadastro, login e dados do usuário logado")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements // rota pública: sem cadeado no Swagger
    @Operation(summary = "Cadastrar novo usuário (perfil USER)")
    @ApiResponse(responseCode = "201", description = "Usuário criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public UsuarioResponse registrar(@RequestBody @Valid RegistroRequest dados) {
        return authService.registrar(dados);
    }

    @PostMapping("/login")
    @SecurityRequirements
    @Operation(summary = "Fazer login e receber o token JWT")
    @ApiResponse(responseCode = "200", description = "Login realizado, token no campo 'token'")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public TokenResponse login(@RequestBody @Valid LoginRequest dados) {
        return authService.login(dados);
    }

    @GetMapping("/me")
    @Operation(summary = "Dados do usuário autenticado (rota protegida)")
    @ApiResponse(responseCode = "200", description = "Usuário autenticado")
    @ApiResponse(responseCode = "401", description = "Sem token ou token inválido",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public UsuarioResponse eu(@AuthenticationPrincipal Usuario logado) {
        return UsuarioResponse.de(logado);
    }
}
