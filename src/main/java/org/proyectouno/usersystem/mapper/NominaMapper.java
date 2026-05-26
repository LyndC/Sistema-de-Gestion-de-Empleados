package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.proyectouno.usersystem.dto.NominaDTO;
import org.proyectouno.usersystem.entity.Nomina;

@Mapper(config = CentralMapperConfig.class, uses = { EmpleadoMapper.class })

public interface NominaMapper extends BaseMapper<Nomina, NominaDTO> {

	@Override
	@Mapping(target = "empleado", ignore = true) // protegemos la ent. empleado de modificaciones por accidente
	Nomina toEntity(NominaDTO dto);

}