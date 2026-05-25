package com.exemplo.biblioteca.repository;

import com.exemplo.biblioteca.model.entity.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    List<Emprestimo> findByNomeClienteContainingIgnoreCase(String nomeCliente);

    List<Emprestimo> findByDevolvido(boolean devolvido);

    List<Emprestimo> findByDevolvidoFalseAndDataPrevistaDevolucaoBefore(LocalDate data);

    List<Emprestimo> findByLivroIdAndDevolvidoFalse(Long livroId);

    boolean existsByLivroIdAndDevolvidoFalse(Long livroId);

    boolean existsByLivroId(Long livroId);
}