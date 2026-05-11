package org.proyectouno.usersystem.service;

import lombok.RequiredArgsConstructor;

import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Estado;
import org.proyectouno.usersystem.entity.Rol;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.exception.BusinessException;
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
	private final PasswordEncoder passwordEncoder;
	
	
	//read
	List<Usuario> listarTodos(){
		return usuarioRepository.findAll();
	}
	
	public java.util.Optional<Usuario> findByUsername(String username){
		return usuarioRepository.findByUsername(username);
	}
	
	
	@Transactional
	public void fallosLogin(String username) {
		usuarioRepository.findByUsername(username).ifPresent(u->{
			int intentos = u.getIntentosLogin() +1;
			u.setIntentosLogin(intentos);
		
		if(intentos >= 3) {
			u.setEstado(Estado.BLOQUEADO);
			u.setIntentosLogin(3);		
		usuarioRepository.save(u);
		
		throw new BusinessException("Número de intentos superados. Contacte con el Administrador para desbloquear su cuenta.");
		
		}
		usuarioRepository.save(u);
		});
	}
	
	  @Transactional
	    public void resetearIntentos(Long id) {
	        Usuario u = usuarioRepository.findById(id)
	            .orElseThrow(() -> new BusinessException("Usuario no encontrado"));
	        u.setIntentosLogin(0);
	        u.setEstado(Estado.ACTIVO);
	        usuarioRepository.save(u);
	    }
	  
	  //update
	  @Transactional
	  public void cambiarEstado(Long id, Estado nuevoEstado) {
		  Usuario u = usuarioRepository.findById(id)
		            .orElseThrow(() -> new BusinessException("Usuario no encontrado"));
		  u.setEstado(nuevoEstado);
		  usuarioRepository.save(u);
	  }

}