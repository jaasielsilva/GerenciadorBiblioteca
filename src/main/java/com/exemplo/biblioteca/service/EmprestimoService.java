package com.exemplo.biblioteca.service;

import com.exemplo.biblioteca.exception.BusinessException;
import com.exemplo.biblioteca.exception.ResourceNotFoundException;
import com.exemplo.biblioteca.model.dto.EmprestimoRequestDTO;
import com.exemplo.biblioteca.model.dto.EmprestimoResponseDTO;
import com.exemplo.biblioteca.model.dto.LivroResumoDTO;
import com.exemplo.biblioteca.model.entity.Emprestimo;
import com.exemplo.biblioteca.model.entity.Livro;
import com.exemplo.biblioteca.repository.EmprestimoRepository;
import com.exemplo.biblioteca.repository.LivroRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;

    // ========== REALIZAR EMPRÉSTIMO ==========
    @Transactional
    public EmprestimoResponseDTO realizarEmprestimo(EmprestimoRequestDTO dto) {
        // 1. Buscar Livro por ID
        Livro livro = livroRepository.findById(dto.getLivroId())
                .orElseThrow(() -> new ResourceNotFoundException("Livro", dto.getLivroId()));

        // 2. Verificar se livro está disponível (RN1)
        if (!Boolean.TRUE.equals(livro.getDisponivel())) {
            throw new BusinessException("Livro não está disponível para empréstimo");
        }

        // 3. Criar Emprestimo
        Emprestimo emprestimo = Emprestimo.builder()
                .livro(livro)
                .nomeCliente(dto.getNomeCliente())
                .dataPrevistaDevolucao(LocalDate.now().plusDays(14)) // Padrão 14 dias
                .devolvido(false)
                .build();

        // 4. Marcar livro como INDISPONÍVEL
        livro.setDisponivel(false);

        // 5. Salvar empréstimo (cascade salva livro automaticamente, ou salvar
        // separado)
        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);
        livroRepository.save(livro); // Garantir que livro atualiza

        // 6. Converter e retornar
        return toResponseDTO(emprestimoSalvo);
    }

    // ========== REGISTRAR DEVOLUÇÃO ==========
    @Transactional
    public EmprestimoResponseDTO registrarDevolucao(Long id) {
        // 1. Buscar Emprestimo por ID
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emprestimo", id));

        // 2. Verificar se já foi devolvido (RN5)
        if (Boolean.TRUE.equals(emprestimo.getDevolvido())) {
            throw new BusinessException("Empréstimo já foi devolvido");
        }

        // 3. Marcar como devolvido
        emprestimo.setDevolvido(true);
        emprestimo.setDataDevolucao(LocalDate.now());

        // 4. Marcar livro como DISPONÍVEL novamente
        emprestimo.getLivro().setDisponivel(true);

        // 5. Salvar
        Emprestimo emprestimoAtualizado = emprestimoRepository.save(emprestimo);

        // 6. Converter e retornar
        return toResponseDTO(emprestimoAtualizado);
    }

    // ========== LISTAR TODOS ==========
    @Transactional(readOnly = true)
    public List<EmprestimoResponseDTO> listarTodos(Boolean devolvido) {
        List<Emprestimo> emprestimos;

        if (devolvido != null) {
            emprestimos = emprestimoRepository.findByDevolvido(devolvido);
        } else {
            emprestimos = emprestimoRepository.findAll();
        }

        return emprestimos.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ========== CONVERSÃO PRIVADA ==========
    private EmprestimoResponseDTO toResponseDTO(Emprestimo emprestimo) {
        return EmprestimoResponseDTO.builder()
                .id(emprestimo.getId())
                .livro(LivroResumoDTO.builder()
                        .id(emprestimo.getLivro().getId())
                        .titulo(emprestimo.getLivro().getTitulo())
                        .isbn(emprestimo.getLivro().getIsbn())
                        .build())
                .nomeCliente(emprestimo.getNomeCliente())
                .dataEmprestimo(emprestimo.getDataEmprestimo())
                .dataPrevistaDevolucao(emprestimo.getDataPrevistaDevolucao())
                .dataDevolucao(emprestimo.getDataDevolucao())
                .devolvido(emprestimo.getDevolvido())
                .build();
    }
}