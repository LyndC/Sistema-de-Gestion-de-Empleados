package org.proyectouno.usersystem.mapper;

import org.mapstruct.Mapper;
import org.proyectouno.usersystem.dto.UsuarioDTO;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.enums.Rol;
import org.springframework.stereotype.Component;

@Mapper(componentModel = "spring")
public interface UsuarioMapper extends BaseMapper<Usuario, UsuarioDTO> {

	
}