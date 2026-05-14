package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.entity.Compania;

@Mapper(componentModel = "spring")
public interface CompaniaMapper extends BaseMapper<Compania, CompaniaDTO> {
	
	
}