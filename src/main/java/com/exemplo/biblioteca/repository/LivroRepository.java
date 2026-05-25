package com.exemplo.biblioteca.repository;

import com.exemplo.biblioteca.model.entity.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {

    Optional<Livro> findByIsbn(String isbn);
    
    boolean existsByIsbn(String isbn);
    
    boolean existsByAutorId(Long autorId);
    
    List<Livro> findByAutorId(Long autorId);
    
    List<Livro> findByDisponivelTrue();
    
}