package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {
	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	// read
	List<Usuario> listarTodos() {
		return usuarioRepository.findAll();
	}

	public java.util.Optional<Usuario> findByUsername(String username) {
		return usuarioRepository.findByUsername(username);
	}

	@Transactional
	public void fallosLogin(String username) {
		usuarioRepository.findByUsername(username).ifPresent(u -> {
			int intentos = u.getIntentosLogin() + 1;
			u.setIntentosLogin(intentos);

			if (intentos >= 3) {
				u.setEstado(EstadoUsuario.BLOQUEADO);
				u.setIntentosLogin(3);
				usuarioRepository.save(u);

				throw new BusinessException(
						"Número de intentos superados. Contacte con el Administrador para desbloquear su cuenta.");

			}
			usuarioRepository.saveAndFlush(u);
		});
	}

	@Transactional
	public void resetearIntentos(Long id) {
		Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new BusinessException("Usuario no encontrado"));
		u.setIntentosLogin(0);
		u.setEstado(EstadoUsuario.ACTIVO);
		usuarioRepository.save(u);
	}

	// update
	@Transactional
	public void cambiarEstado(Long id, EstadoUsuario nuevoEstado) {
		Usuario u = usuarioRepository.findById(id).orElseThrow(() -> new BusinessException("Usuario no encontrado"));
		u.setEstado(nuevoEstado);
		usuarioRepository.save(u);
	}
	
	@Transactional
	public void registrarAcceso(Long id) {
		Usuario u = usuarioRepository.findById(id)
				.orElseThrow(()-> new BusinessException("Usuario no encontrado."));
		
		u.setFechaUltimoAcceso(java.time.LocalDateTime.now());
		usuarioRepository.save(u);
		
	}
	
	@Transactional
	public void actualizarClave(Usuario usuario, String claveActual, String nuevaClave) {
	    if (!passwordEncoder.matches(claveActual, usuario.getPassword())) {
	        throw new BusinessException("La contraseña actual es incorrecta.");
	    }
	    usuario.setPassword(passwordEncoder.encode(nuevaClave));
	    usuarioRepository.save(usuario);
	}

}