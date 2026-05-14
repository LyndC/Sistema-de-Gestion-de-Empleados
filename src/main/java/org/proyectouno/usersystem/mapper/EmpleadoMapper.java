package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Empleado;

@Mapper(componentModel = "spring")
public interface EmpleadoMapper extends BaseMapper<Empleado, EmpleadoDTO> {

	
}
