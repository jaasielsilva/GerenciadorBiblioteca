package com.exemplo.biblioteca.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LivroResumoDTO {
    
    private Long id;
    private String titulo;
    private String isbn;
}