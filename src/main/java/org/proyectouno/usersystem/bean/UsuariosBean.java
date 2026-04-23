package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuarios;
import org.proyectouno.usersystem.service.UsuariosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

@Named
@ViewScoped
public class UsuariosBean implements Serializable {

	@Autowired
	private UsuariosService usuariosService;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Getter
	@Setter
	private List<Usuarios> listaUsuarios;

	@Getter
	@Setter
	private Usuarios nuevoUsuario;
	private Empleado nuevoEmpleado;

	@PostConstruct
	public void init() {
		nuevoUsuario = new Usuarios();
		nuevoEmpleado = new Empleado();
		listaUsuarios = usuariosService.listarTodos();
	}

	public String registrar() {
		usuariosService.registrarNuevoEmpleado(nuevoUsuario, nuevoEmpleado);
		listaUsuarios = usuariosService.listarTodos(); //refresca tabla
		nuevoUsuario = new Usuarios(); //limpia formulario
		return "login?faces-redirect=true";
	}
	
	public String login() {
		java.util.Optional<Usuarios> usuarioEncontrado= usuariosService.buscarPorDni(nuevoUsuario.getDni());
		if(usuarioEncontrado.isPresent()) {
			Usuarios u= usuarioEncontrado.get();
			if(passwordEncoder.matches(nuevoUsuario.getPassword(), u.getPassword())) {
				return "index?faces-redirect=true";
				
			}
			
		}
		return null;
	}
}
