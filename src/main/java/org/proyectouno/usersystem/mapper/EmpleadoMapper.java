package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Empleado;

@Mapper(config = CentralMapperConfig.class, uses = { CompaniaMapper.class, DepartamentoMapper.class })
public interface EmpleadoMapper extends BaseMapper<Empleado, EmpleadoDTO> {
	@Override
	@Mapping(source = "departamento.compania", target = "compania")
	EmpleadoDTO toDTO(Empleado entity);
	
	@Override
	@Mapping(target = "departamento.compania", ignore = true)
    Empleado toEntity(EmpleadoDTO dto);

}
