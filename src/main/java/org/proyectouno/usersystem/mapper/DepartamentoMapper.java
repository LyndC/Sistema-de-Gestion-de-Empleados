package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.entity.Departamento;

@Mapper(config = CentralMapperConfig.class)
public interface DepartamentoMapper extends BaseMapper<Departamento, DepartamentoDTO> {

	@Override
	@Mapping(target = "totalEmpleados", expression = "java(entity.getEmpleados()!= null ? entity.getEmpleados().size() : 0)")
	@Mapping(target = "compania.departamentos", ignore = true) 
	DepartamentoDTO toDTO(Departamento entity);

	@Override
	@Mapping(target = "empleados", ignore = true) // evitamos que se remapee la lista
	Departamento toEntity(DepartamentoDTO dto);

}