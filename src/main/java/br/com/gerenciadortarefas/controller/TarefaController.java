package br.com.gerenciadortarefas.controller;

import br.com.gerenciadortarefas.domain.Prioridade;
import br.com.gerenciadortarefas.domain.StatusTarefa;
import br.com.gerenciadortarefas.domain.Usuario;
import br.com.gerenciadortarefas.dto.ErroResponse;
import br.com.gerenciadortarefas.dto.PaginaResponse;
import br.com.gerenciadortarefas.dto.StatusRequest;
import br.com.gerenciadortarefas.dto.TarefaRequest;
import br.com.gerenciadortarefas.dto.TarefaResponse;
import br.com.gerenciadortarefas.service.TarefaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/tarefas")
@Tag(name = "2. Tarefas", description = "CRUD de tarefas com paginação e filtros")
@ApiResponse(responseCode = "401", description = "Sem token ou token inválido",
        content = @Content(schema = @Schema(implementation = ErroResponse.class)))
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    @Operation(summary = "Listar tarefas (paginado, com filtros)",
            description = "Paginação: page (começa em 0), size (máx. 50), sort=campo,asc|desc. "
                    + "Ex.: /api/tarefas?status=PENDENTE&prioridade=ALTA&page=0&size=5&sort=dataLimite,asc")
    @ApiResponse(responseCode = "200", description = "Página de tarefas")
    @ApiResponse(responseCode = "400", description = "Filtro ou ordenação inválidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public PaginaResponse<TarefaResponse> listar(
            @AuthenticationPrincipal Usuario logado,
            @Parameter(description = "Filtra por status") @RequestParam(required = false) StatusTarefa status,
            @Parameter(description = "Filtra por prioridade") @RequestParam(required = false) Prioridade prioridade,
            @Parameter(description = "Busca no título (contém, sem diferenciar maiúsculas)")
            @RequestParam(required = false) String titulo,
            @Parameter(description = "Tarefas com data limite até esta data (yyyy-MM-dd)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate venceAte,
            @ParameterObject @PageableDefault(size = 10, sort = "criadoEm", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return tarefaService.listar(logado, status, prioridade, titulo, venceAte, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarefa por id")
    @ApiResponse(responseCode = "200", description = "Tarefa encontrada")
    @ApiResponse(responseCode = "404", description = "Tarefa não existe ou é de outro usuário",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public TarefaResponse buscar(@AuthenticationPrincipal Usuario logado, @PathVariable Long id) {
        return tarefaService.buscar(logado, id);
    }

    @PostMapping
    @Operation(summary = "Criar tarefa")
    @ApiResponse(responseCode = "201", description = "Tarefa criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public ResponseEntity<TarefaResponse> criar(@AuthenticationPrincipal Usuario logado,
                                                @RequestBody @Valid TarefaRequest dados) {
        TarefaResponse criada = tarefaService.criar(logado, dados);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(local).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tarefa inteira")
    @ApiResponse(responseCode = "200", description = "Tarefa atualizada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public TarefaResponse atualizar(@AuthenticationPrincipal Usuario logado, @PathVariable Long id,
                                    @RequestBody @Valid TarefaRequest dados) {
        return tarefaService.atualizar(logado, id, dados);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Alterar só o status da tarefa")
    @ApiResponse(responseCode = "200", description = "Status alterado")
    @ApiResponse(responseCode = "400", description = "Status inválido",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public TarefaResponse alterarStatus(@AuthenticationPrincipal Usuario logado, @PathVariable Long id,
                                        @RequestBody @Valid StatusRequest dados) {
        return tarefaService.alterarStatus(logado, id, dados.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir tarefa")
    @ApiResponse(responseCode = "204", description = "Tarefa excluída")
    @ApiResponse(responseCode = "404", description = "Tarefa não encontrada",
            content = @Content(schema = @Schema(implementation = ErroResponse.class)))
    public void excluir(@AuthenticationPrincipal Usuario logado, @PathVariable Long id) {
        tarefaService.excluir(logado, id);
    }
}
