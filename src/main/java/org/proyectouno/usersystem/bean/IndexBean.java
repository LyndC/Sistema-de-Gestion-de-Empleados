package org.proyectouno.usersystem.bean;

import java.io.Serializable;

import org.proyectouno.usersystem.service.EmpleadoService;
import org.proyectouno.usersystem.service.UsuariosService;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

@Named
@ViewScoped
public class IndexBean implements Serializable {

	@Autowired
	private UsuariosService usuarioService;

	@Autowired
	private EmpleadoService empleadoService;

}
