package com.exemplo.biblioteca.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.exemplo.biblioteca.exception.BusinessException;
import com.exemplo.biblioteca.exception.ResourceNotFoundException;
import com.exemplo.biblioteca.mapper.AutorMapper;
import com.exemplo.biblioteca.model.dto.AutorRequestDTO;
import com.exemplo.biblioteca.model.dto.AutorResponseDTO;
import com.exemplo.biblioteca.model.entity.Autor;
import com.exemplo.biblioteca.repository.AutorRepository;
import com.exemplo.biblioteca.repository.LivroRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@Service
public class AutorService {

    private final AutorRepository autorRepository;
    private final LivroRepository livroRepository;
    private final AutorMapper autorMapper;

    @Transactional
    public AutorResponseDTO cadastrar(AutorRequestDTO dto) {
        Autor autor = autorMapper.toEntity(dto);
        Autor autorSalvo = autorRepository.save(autor);
        return autorMapper.toResponseDTO(autorSalvo);
    }

    public List<AutorResponseDTO> listarTodos() {
        return autorRepository.findAll()
                .stream()
                .map(autorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public AutorResponseDTO buscarPorId(Long id) {
        return autorRepository.findById(id)
                .map(autorMapper::toResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Autor", id));
    }

    @Transactional
    public AutorResponseDTO atualizar(Long id, AutorRequestDTO dto) {
        Autor autor = autorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Autor", id));

        autorMapper.updateEntityFromDTO(dto, autor);

        return autorMapper.toResponseDTO(autorRepository.save(autor));
    }

    @Transactional
    public void deletar(Long id) {
        if (!autorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Autor", id);
        }

        if (livroRepository.existsByAutorId(id)) {
            throw new BusinessException("Não é possível excluir um autor que possui livros cadastrados.");
        }

        autorRepository.deleteById(id);
    }
}
