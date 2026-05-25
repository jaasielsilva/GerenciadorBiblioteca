package com.exemplo.biblioteca.model.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutorResponseDTO {
    
    private Long id;
    private String nome;
    private String nacionalidade;
    private LocalDate dataNascimento;
}