package org.proyectouno.usersystem.controller;

import java.io.Serializable;
import java.util.List;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import org.proyectouno.usersystem.entity.Usuarios;
import org.proyectouno.usersystem.service.UsuariosService;
import org.springframework.beans.factory.annotation.Autowired;
import lombok.Getter;
import lombok.Setter;

@Named
@ViewScoped
public class UsuariosBean implements Serializable {

	@Autowired
	private UsuariosService usuariosService;

	@Getter
	@Setter
	private List<Usuarios> listaUsuarios;

	@Getter
	@Setter
	private Usuarios nuevoUsuario;

	@PostConstruct
	public void init() {
		nuevoUsuario = new Usuarios();
		listaUsuarios = usuariosService.listarTodos();
	}

	public void registrar() {
		usuariosService.guardar(nuevoUsuario);
		listaUsuarios = usuariosService.listarTodos(); // Refrescar tabla
		nuevoUsuario = new Usuarios(); // Limpiar formulario
	}
}
