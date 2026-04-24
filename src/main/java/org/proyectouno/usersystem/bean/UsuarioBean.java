package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.Setter;

@Named
@ViewScoped
public class UsuarioBean implements Serializable {

	@Autowired
	private UsuarioService usuariosService;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Getter
	@Setter
	private List<Usuario> listaUsuarios;

	@Getter
	@Setter
	private Usuario nuevoUsuario;
	private Empleado nuevoEmpleado;

	@PostConstruct
	public void init() {
		nuevoUsuario = new Usuario();
		nuevoEmpleado = new Empleado();
		listaUsuarios = usuariosService.listarTodos();
	}

	public String registrar() {
		usuariosService.registrarNuevoEmpleado(nuevoUsuario, nuevoEmpleado);
		listaUsuarios = usuariosService.listarTodos(); //refresca tabla
		nuevoUsuario = new Usuario(); //limpia formulario
		return "login?faces-redirect=true";
	}
	
	public String login() {
		java.util.Optional<Usuario> usuarioEncontrado= usuariosService.buscarPorDni(nuevoUsuario.getDni());
		if(usuarioEncontrado.isPresent()) {
			Usuario u= usuarioEncontrado.get();
			if(passwordEncoder.matches(nuevoUsuario.getPassword(), u.getPassword())) {
				return "index?faces-redirect=true";
				
			}
			
		}
		return null;
	}
}
