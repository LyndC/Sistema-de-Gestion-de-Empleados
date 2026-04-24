package org.proyectouno.usersystem.service;

import lombok.RequiredArgsConstructor;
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

	private final UsuarioRepository usuariosRepository;
	private final EmpleadoRepository empleadoRepository;
	private final PasswordEncoder passwordEncoder;

	/*
	 * como se hará un formulario para que el empleado se registre, este se guardará
	 * en usuarios, ya que estan conectados
	 */

	@Transactional // create
	public Usuario registrarNuevoEmpleado(Usuario usuario, Empleado empleado) {
		// Ciframos la contraseña solo si es nueva o cambió
		usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

		if (usuario.getRol() == null) {
			usuario.setRol(Rol.USER);
		}

		empleado.setUsuario(usuario);
		empleadoRepository.save(empleado);
		
		return usuario;
	}

	// read
	public List<Usuario> listarTodos() {
		return usuariosRepository.findAll();
	}

	// read
	public Optional<Usuario> buscarPorDni(String dni) {
		return usuariosRepository.findByDni(dni);
	}

	@Transactional // delete(aquí se haría una baja lógica para evitar errores en la DB)
	public void desactivarUsuario(Long id) {
		Usuario usuario = usuariosRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
		usuario.setActivo(false);
		usuariosRepository.save(usuario);

	}

	@Transactional // actualizar datos
	public void actualizarDatos(Long id, String newPassword, String nuevoEmail, String nuevoTelefono) {
		Usuario usuario = usuariosRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
		usuario.setEmail(nuevoEmail);
		usuario.setTelefono(nuevoTelefono);
		if (newPassword != null && !newPassword.isEmpty()) {

			usuario.setPassword(passwordEncoder.encode(newPassword));
		}
		usuariosRepository.save(usuario);

	}

	// metodo para un guardado rápido
	public Usuario guardar(Usuario usuario) {
		return usuariosRepository.save(usuario);

	}

}
