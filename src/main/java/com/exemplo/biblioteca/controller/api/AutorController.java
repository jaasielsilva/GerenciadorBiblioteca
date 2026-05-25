package com.exemplo.biblioteca.controller.api;

import com.exemplo.biblioteca.model.dto.AutorRequestDTO;
import com.exemplo.biblioteca.model.dto.AutorResponseDTO;
import com.exemplo.biblioteca.service.AutorService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService autorService;

    // POST /api/autores — Cadastrar autor
    @PostMapping
    public ResponseEntity<AutorResponseDTO> cadastrar(@Valid @RequestBody AutorRequestDTO dto) {
        AutorResponseDTO response = autorService.cadastrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/autores — Listar todos
    @GetMapping
    public ResponseEntity<List<AutorResponseDTO>> listarTodos() {
        List<AutorResponseDTO> autores = autorService.listarTodos();
        return ResponseEntity.ok(autores);
    }

    // GET /api/autores/{id} — Buscar por ID
    @GetMapping("/{id}")
    public ResponseEntity<AutorResponseDTO> buscarPorId(@PathVariable Long id) {
        AutorResponseDTO autor = autorService.buscarPorId(id);
        return ResponseEntity.ok(autor);
    }

    // PUT /api/autores/{id} — Atualizar autor
    @PutMapping("/{id}")
    public ResponseEntity<AutorResponseDTO> atualizar(@PathVariable Long id, @Valid @RequestBody AutorRequestDTO dto) {
        AutorResponseDTO response = autorService.atualizar(id, dto);
        return ResponseEntity.ok(response);
    }

    // DELETE /api/autores/{id} — Deletar autor
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        autorService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}