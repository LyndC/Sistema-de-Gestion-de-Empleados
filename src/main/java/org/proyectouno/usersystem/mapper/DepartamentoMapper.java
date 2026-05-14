package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.entity.Departamento;

@Mapper(componentModel = "spring")
public interface DepartamentoMapper extends BaseMapper<Departamento, DepartamentoDTO> {
    @Mapping(source = "compania.id", target = "companiaId")
    @Mapping(source = "compania.nombre", target = "companiaNombre")
    DepartamentoDTO toDTO(Departamento entity);

    @Mapping(source = "companiaId", target = "compania.id")
    Departamento toEntity(DepartamentoDTO dto);
}