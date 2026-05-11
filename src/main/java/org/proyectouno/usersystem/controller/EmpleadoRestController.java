package org.proyectouno.usersystem.controller;

import java.util.List;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.service.EmpleadoService;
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
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
public class EmpleadoRestController {

	private final UsuarioService usuarioService;
	private final EmpleadoService empleadoService;

	@GetMapping //obtener
	public List<Empleado> getListaEmpleados() {
		System.out.println("Lista de Empleados");
		return empleadoService.listarTodos();
	}

	
	@PostMapping //crear
	public void  crearEmpleado(@RequestBody Empleado nuevoEmpleado ) {
		empleadoService.registrarNuevoEmpleado(nuevoEmpleado);
	}
	
	
	@PutMapping("/{id}") //actualizar
	public void actualizar(@PathVariable Long id, @RequestBody Empleado empleado) {
		empleado.setId(id);
		 empleadoService.actualizarEmpleado(empleado);
	}
	
	@DeleteMapping("/{id}") //eliminar
	public void eliminar(@PathVariable Long id) {
		empleadoService.darDeBaja(id);
	}
	
}
