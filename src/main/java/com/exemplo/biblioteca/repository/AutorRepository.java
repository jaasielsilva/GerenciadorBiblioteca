package com.exemplo.biblioteca.repository;

import com.exemplo.biblioteca.model.entity.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AutorRepository extends JpaRepository<Autor, Long> {
    
    boolean existsByNome(String nome);
}