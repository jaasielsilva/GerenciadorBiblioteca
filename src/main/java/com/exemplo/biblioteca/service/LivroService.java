package com.exemplo.biblioteca.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exemplo.biblioteca.exception.BusinessException;
import com.exemplo.biblioteca.exception.ResourceNotFoundException;
import com.exemplo.biblioteca.model.dto.AutorResumoDTO;
import com.exemplo.biblioteca.model.dto.LivroRequestDTO;
import com.exemplo.biblioteca.model.dto.LivroResponseDTO;
import com.exemplo.biblioteca.model.entity.Autor;
import com.exemplo.biblioteca.model.entity.Livro;
import com.exemplo.biblioteca.repository.AutorRepository;
import com.exemplo.biblioteca.repository.EmprestimoRepository;
import com.exemplo.biblioteca.repository.LivroRepository;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final AutorRepository autorRepository;
    private final EmprestimoRepository emprestimoRepository;

    // ========== CADASTRAR ==========
    @Transactional
    public LivroResponseDTO cadastrar(LivroRequestDTO dto) {
        // 1. Verificar ISBN único
        if (livroRepository.existsByIsbn(dto.getIsbn())) {
            throw new BusinessException("ISBN já cadastrado: " + dto.getIsbn());
        }

        // 2. Buscar Autor
        Autor autor = autorRepository.findById(dto.getAutorId())
                .orElseThrow(() -> new ResourceNotFoundException("Autor", dto.getAutorId()));

        // 3. Criar Livro
        Livro livro = Livro.builder()
                .titulo(dto.getTitulo())
                .isbn(dto.getIsbn())
                .anoPublicacao(dto.getAnoPublicacao())
                .autor(autor)
                .build();

        // 4. SALVAR no banco! ← FALTAVA ISSO
        Livro livroSalvo = livroRepository.save(livro);

        // 5. Converter e retornar DTO ← FALTAVA ISSO
        return toResponseDTO(livroSalvo);
    }

    // ========== LISTAR TODOS ==========
    @Transactional(readOnly = true) // ← Só leitura, melhor performance
    public List<LivroResponseDTO> listarTodos(Long autorId) {
        List<Livro> livros;

        if (autorId != null) {
            livros = livroRepository.findByAutorId(autorId);
        } else {
            livros = livroRepository.findAll();
        }

        return livros.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ========== BUSCAR POR ID ==========
    @Transactional(readOnly = true)
    public LivroResponseDTO buscarPorId(Long id) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", id));

        return toResponseDTO(livro);
    }

    // ========== ATUALIZAR ==========
    @Transactional
    public LivroResponseDTO atualizar(Long id, LivroRequestDTO dto) {
        // 1. Buscar livro existente
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", id));

        // 2. Se ISBN mudou, verificar se novo já existe
        if (!livro.getIsbn().equals(dto.getIsbn()) && livroRepository.existsByIsbn(dto.getIsbn())) {
            throw new BusinessException("ISBN já cadastrado: " + dto.getIsbn());
        }

        // 3. Se autorId mudou, buscar novo autor
        if (!livro.getAutor().getId().equals(dto.getAutorId())) {
            Autor novoAutor = autorRepository.findById(dto.getAutorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Autor", dto.getAutorId()));
            livro.setAutor(novoAutor);
        }

        // 4. Atualizar campos
        livro.setTitulo(dto.getTitulo());
        livro.setIsbn(dto.getIsbn());
        livro.setAnoPublicacao(dto.getAnoPublicacao());

        // 5. Salvar e retornar
        Livro livroAtualizado = livroRepository.save(livro);
        return toResponseDTO(livroAtualizado);
    }

    // ========== DELETAR ==========
    @Transactional
    public void deletar(Long id) {
        // 1. Buscar livro
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livro", id));

        // 2. Verificar se tem empréstimos (RN4)
        if (emprestimoRepository.existsByLivroId(id)) {
            throw new BusinessException("Livro possui empréstimos associados");
        }

        // 3. Deletar
        livroRepository.delete(livro);
    }

    // ========== CONVERSÃO PRIVADA ==========
    private LivroResponseDTO toResponseDTO(Livro livro) {
        return LivroResponseDTO.builder()
                .id(livro.getId())
                .titulo(livro.getTitulo())
                .isbn(livro.getIsbn())
                .anoPublicacao(livro.getAnoPublicacao())
                .disponivel(livro.getDisponivel())
                .autor(AutorResumoDTO.builder()
                        .id(livro.getAutor().getId())
                        .nome(livro.getAutor().getNome())
                        .build())
                .build();
    }
}