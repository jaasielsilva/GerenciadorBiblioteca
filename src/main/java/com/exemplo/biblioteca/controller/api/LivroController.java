package com.exemplo.biblioteca.controller.api;

import com.exemplo.biblioteca.model.dto.LivroRequestDTO;
import com.exemplo.biblioteca.model.dto.LivroResponseDTO;
import com.exemplo.biblioteca.service.LivroService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/livros")
public class LivroController {

    private final LivroService livroService;

    // POST /api/livros
    @PostMapping
    public ResponseEntity<LivroResponseDTO> cadastrar(@Valid @RequestBody LivroRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(livroService.cadastrar(dto));
    }

    // GET /api/livros?autorId=1 (filtro opcional)
    @GetMapping
    public ResponseEntity<List<LivroResponseDTO>> listarTodos(
            @RequestParam(required = false) Long autorId) {
        return ResponseEntity.ok(livroService.listarTodos(autorId));
    }

    // GET /api/livros/{id}
    @GetMapping("/{id}")
    public ResponseEntity<LivroResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(livroService.buscarPorId(id));
    }

    // PUT /api/livros/{id}
    @PutMapping("/{id}")
    public ResponseEntity<LivroResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody LivroRequestDTO dto) {
        return ResponseEntity.ok(livroService.atualizar(id, dto));
    }

    // DELETE /api/livros/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        livroService.deletar(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}