package org.proyectouno.usersystem.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.RuntimeEnvironment;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

	private final EmpleadoRepository empleadoRepository;
	private final UsuarioService usuariosService;
	private final PasswordEncoder passwordEncoder;

	@Transactional // create
	public void registrarNuevoEmpleado(Usuario usuario, Empleado empleado) {
		Usuario usuarioRegistrado = usuariosService.guardar(usuario);
		empleado.setUsuario(usuarioRegistrado);
		empleadoRepository.save(empleado);
	}

	// read
	public List<Empleado> listarTodos() {
		return empleadoRepository.findAll();
	}

	// read
	public Optional<Empleado> buscarPorDni(String dni) {
		return empleadoRepository.findByUsuarioDni(dni);
	}
	
	public Optional<Empleado> buscarPorNombre(String nombre) {
		return empleadoRepository.findByUsuarioNombre(nombre);
	}

	@Transactional // delete(baja lógica)
	public void bajaEmpleado(Long id) {
		Empleado empleado = empleadoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
		if (empleado.getUsuario() != null) {

			usuariosService.desactivarUsuario(empleado.getUsuario().getId());
		}
	}

	@Transactional // update
	public void actualizarSalario(Long id, Double nuevoSalario) {
		Empleado empleado = empleadoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

		empleado.setSalario(nuevoSalario);
		empleadoRepository.save(empleado);
	}

	@Transactional // create
	public void asignarDepartamento(Long id, Departamento departamento) {
		Empleado empleado = empleadoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Empleado no encontrado"));

		empleado.setDepartamento(departamento);
		empleadoRepository.save(empleado);
	}

	@Transactional // actualizamos fecha de alta
	public void actualizarFechaAlta(Long id, LocalDate nuevaFechaAlta) {
		Empleado empleado = empleadoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Empleado no encontrado"));
		empleado.setFechaAlta(nuevaFechaAlta);
		empleadoRepository.save(empleado);

	}

}
