package com.exemplo.biblioteca.mapper;

import com.exemplo.biblioteca.model.dto.AutorRequestDTO;
import com.exemplo.biblioteca.model.dto.AutorResponseDTO;
import com.exemplo.biblioteca.model.entity.Autor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AutorMapper {

    AutorResponseDTO toResponseDTO(Autor autor);

    @Mapping(target = "id", ignore = true)
    Autor toEntity(AutorRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDTO(AutorRequestDTO dto, @MappingTarget Autor autor);
}
