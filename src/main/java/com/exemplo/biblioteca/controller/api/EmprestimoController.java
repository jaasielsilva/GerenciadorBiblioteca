package com.exemplo.biblioteca.controller.api;

import com.exemplo.biblioteca.model.dto.EmprestimoRequestDTO;
import com.exemplo.biblioteca.model.dto.EmprestimoResponseDTO;
import com.exemplo.biblioteca.service.EmprestimoService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@AllArgsConstructor
@RestController
@RequestMapping("/api/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    // POST /api/emprestimos — Realizar empréstimo
    @PostMapping
    public ResponseEntity<EmprestimoResponseDTO> realizarEmprestimo(
            @Valid @RequestBody EmprestimoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(emprestimoService.realizarEmprestimo(dto));
    }

    // PUT /api/emprestimos/{id}/devolucao — Registrar devolução
    @PutMapping("/{id}/devolucao")
    public ResponseEntity<EmprestimoResponseDTO> registrarDevolucao(@PathVariable Long id) {
        return ResponseEntity.ok(emprestimoService.registrarDevolucao(id));
    }

    // GET /api/emprestimos?devolvido=true/false — Listar com filtro
    @GetMapping
    public ResponseEntity<List<EmprestimoResponseDTO>> listarTodos(
            @RequestParam(required = false) Boolean devolvido) {
        return ResponseEntity.ok(emprestimoService.listarTodos(devolvido));
    }
}