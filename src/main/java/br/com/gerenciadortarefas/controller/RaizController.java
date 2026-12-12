package br.com.gerenciadortarefas.controller;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/** Quem abre a URL raiz do deploy cai direto no front-end (static/index.html). */
@Hidden
@RestController
public class RaizController {

    @GetMapping("/")
    public ResponseEntity<Void> raiz() {
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create("/index.html")).build();
    }
}
