package org.proyectouno.usersystem.service;

import java.util.Collections;

import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UsuarioRepository usuarioRepository;
	

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("No existe usuario con Username: " + username));

		return new User(usuario.getUsername(), usuario.getPassword(),
				Collections.singletonList(new SimpleGrantedAuthority("ROL_" + usuario.getRol().name())));
	}
}