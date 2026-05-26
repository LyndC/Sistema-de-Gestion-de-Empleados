package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.proyectouno.usersystem.dto.UsuarioDTO;
import org.proyectouno.usersystem.entity.Usuario;

@Mapper(config = CentralMapperConfig.class)
public interface UsuarioMapper extends BaseMapper<Usuario, UsuarioDTO> {

	
}