package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.proyectouno.usersystem.dto.ImputacionDTO;
import org.proyectouno.usersystem.entity.Imputacion;

@Mapper(config = CentralMapperConfig.class)
public interface ImputacionMapper extends BaseMapper<Imputacion, ImputacionDTO> {
	@Override
	@Mapping(target = "empleadoId", source = "empleado.id")
	ImputacionDTO toDTO(Imputacion entity);

	@Override
	@Mapping(target = "empleado", ignore = true)
	Imputacion toEntity(ImputacionDTO dto);

}
