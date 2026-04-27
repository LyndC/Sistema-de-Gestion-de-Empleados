package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.service.UsuarioService;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import lombok.RequiredArgsConstructor;

@Named
@ViewScoped
@RequiredArgsConstructor
public class IndexBean implements Serializable {

	
	private final UsuarioService usuarioService;
	
	
	private List<Usuario> listaUsuarios;
	private Usuario usuarioLogin;
	
	
	
	
	
	

}
