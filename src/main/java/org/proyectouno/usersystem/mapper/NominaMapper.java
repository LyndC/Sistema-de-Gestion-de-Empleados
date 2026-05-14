package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.proyectouno.usersystem.dto.NominaDTO;
import org.proyectouno.usersystem.entity.Nomina;


@Mapper(componentModel = "spring")
public interface NominaMapper extends BaseMapper<Nomina, NominaDTO> {


}