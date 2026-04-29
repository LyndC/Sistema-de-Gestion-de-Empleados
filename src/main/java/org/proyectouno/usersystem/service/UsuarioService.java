package org.proyectouno.usersystem.service;

import lombok.RequiredArgsConstructor;

import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Rol;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {
	private final UsuarioRepository usuarioRepository;
	private final EmpleadoRepository empleadoRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional // create
	public Empleado registrarNuevoEmpleado(Empleado empleado) {

		// Ciframos la contraseña solo si es nueva o cambió
		empleado.setPassword(passwordEncoder.encode(empleado.getPassword()));

		return empleadoRepository.save(empleado);
	}

	// read
	public List<Usuario> listarTodos() {
		return usuarioRepository.findAll();
	}

	// read
	public Optional<Usuario> findByUsername(String username) {
		return usuarioRepository.findByUsername(username);
	}

	public Optional<Empleado> findByDni(String dni) {
		return empleadoRepository.findByDni(dni);
	}

	public Optional<Empleado> findByNombre(String nombre) {
		return empleadoRepository.findByNombre(nombre);
	}

	public Optional<Empleado> findByApellidos(String apellidos) {
		return empleadoRepository.findByApellidos(apellidos);
	}

	Optional<Empleado> findByEmail(String email) {
		return empleadoRepository.findByEmail(email);
	}

	Optional<Empleado> findByTelefono(String telefono) {
		return empleadoRepository.findByTelefono(telefono);
	}
	
	public List<Empleado> findByActivo(boolean activo){
		return empleadoRepository.findByActivo(activo);
	}

	
	public List<Empleado> findBySalario(Double salario){
		return empleadoRepository.findBySalario(salario);
	}

	
	public List<Empleado> findByDepartamento(Departamento departamento){
		return empleadoRepository.findByDepartamento(departamento);
	}

	
	public List<Empleado> findByRol(Rol rol){
		return empleadoRepository.findByRol(rol);
	}

	@Transactional // delete(aquí se haría una baja lógica para evitar errores en la DB)
	public void desactivarUsuario(Long id) {
		Empleado empleado = empleadoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
		empleado.setActivo(false);
		empleadoRepository.save(empleado);

	}

	@Transactional // actualizar datos
	public void actualizarDatos(Long id, String newPassword) {
		Empleado empleado = empleadoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

		if (newPassword != null && !newPassword.isEmpty()) {

			empleado.setPassword(passwordEncoder.encode(newPassword));
		}
		empleadoRepository.save(empleado);

	}

	// metodo para un guardado rápido
	public Empleado guardar(Empleado empleado) {
		return empleadoRepository.save(empleado);

	}

	public void eliminar(Long id) {
		// TODO Auto-generated method stub
		
		
	}

}
