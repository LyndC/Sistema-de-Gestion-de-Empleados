package org.proyectouno.usersystem.service;

import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UsuarioRepository usuariosRepository;

	@Override
	public UserDetails loadUserByUsername(String dni) throws UsernameNotFoundException {

		Usuario usuario = usuariosRepository.findByDni(dni)
				.orElseThrow(() -> new UsernameNotFoundException("No existe usuario con DNI: " + dni));

		return new User(usuario.getDni(), usuario.getPassword(),
				Collections.singletonList(new SimpleGrantedAuthority("ROL_" + usuario.getRol().name())));
	}
}