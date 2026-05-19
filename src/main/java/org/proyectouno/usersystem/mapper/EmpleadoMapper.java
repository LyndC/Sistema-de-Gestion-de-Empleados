package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Empleado;

@Mapper(componentModel = "spring")
public interface EmpleadoMapper extends BaseMapper<Empleado, EmpleadoDTO> {


	    @Mapping(source = "departamento.id", target = "idDepartamento")
	    @Mapping(source = "departamento.nombre", target = "nombreDepartamento")
	    @Mapping(source = "departamento.compania.id", target = "idCompania")
	    @Mapping(source = "departamento.compania.nombre", target = "nombreCompania")
	    EmpleadoDTO toDTO(Empleado entity);

	    @Mapping(source = "idDepartamento", target = "departamento.id")
	    // MapStruct creará el objeto Departamento y le pondrá el ID automáticamente
	    Empleado toEntity(EmpleadoDTO dto);
	}

	
