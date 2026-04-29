package org.proyectouno.usersystem.controller;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.service.UsuarioService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioRestController {

	private final UsuarioService usuarioService;

	@GetMapping
	public List<Usuario> getListaUsuarios() {
		System.out.println("Lista de Usuarios");
		return usuarioService.listarTodos();
	}

	@GetMapping("/username/{username}")
	public Optional<Usuario> getPorUsername(@PathVariable String username) {
		return usuarioService.findByUsername(username);
	}

	@PostMapping
	public Empleado crear(@RequestBody Empleado empleado ) {
		return usuarioService.registrarNuevoEmpleado(empleado);
	}
	
	
	@PutMapping("/{id}")
	public void actualizar(@PathVariable Long id, @RequestBody Empleado empleado) {
		 usuarioService.actualizarDatos(id, empleado.getPassword());
	}
	
	@DeleteMapping("/{id}")
	public void eliminar(@PathVariable Long id) {
		usuarioService.eliminar(id);
	}
	
}
