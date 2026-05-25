package com.exemplo.biblioteca.model.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LivroRequestDTO {

    @NotBlank(message = "Título é obrigatório")
    @Size(max = 200, message = "Título deve ter no máximo 200 caracteres")
    private String titulo;

    @NotBlank(message = "ISBN é obrigatório")
    @Pattern(
        regexp = "^978-[0-9\\-]+$",
        message = "ISBN deve estar no formato 978-..."
    )
    private String isbn;

    @NotNull(message = "Ano de publicação é obrigatório")
    @Min(value = 1000, message = "Ano de publicação inválido")
    @Max(value = 9999, message = "Ano de publicação inválido")
    private Integer anoPublicacao;

    @NotNull(message = "Autor é obrigatório")
    private Long autorId;
}