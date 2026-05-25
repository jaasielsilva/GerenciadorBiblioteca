package com.exemplo.biblioteca.model.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmprestimoResponseDTO {

    private Long id;
    private LivroResumoDTO livro;
    private String nomeCliente;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private Boolean devolvido;

    // Campo status REMOVIDO - agora é método calculado apenas
    // NÃO precisa de @Setter para status, pois é calculado automaticamente

    public String getStatus() {
        if (Boolean.TRUE.equals(devolvido)) {
            return "DEVOLVIDO";
        }
        if (dataPrevistaDevolucao != null && dataPrevistaDevolucao.isBefore(LocalDate.now())) {
            return "ATRASADO";
        }
        return "EMPRESTADO";
    }
}