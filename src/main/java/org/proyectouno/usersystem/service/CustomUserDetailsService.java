package org.proyectouno.usersystem.service;

import org.proyectouno.usersystem.entity.Usuarios;
import org.proyectouno.usersystem.repository.UsuariosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuariosRepository usuariosRepository;

    /**
     * IMPORTANTE: Aunque el método se llame "loadUserByUsername",
     * nosotros le pasaremos el DNI.
     */
    @Override
    public UserDetails loadUserByUsername(String dni) throws UsernameNotFoundException {
        
        // Buscamos en la base de datos usando el campo 'dni' de tu entidad
        Usuarios usuario = usuariosRepository.findByDni(dni)
                .orElseThrow(() -> new UsernameNotFoundException("No existe usuario con DNI: " + dni));

        // Creamos el objeto User de Spring Security:
        // 1. Usamos usuario.getDni() como identificador principal.
        // 2. Usamos usuario.getPassword() para la contraseña cifrada.
        // 3. Mapeamos el rol (ej. "ADMIN") a una autoridad de Spring ("ROLE_ADMIN").
        return new User(
                usuario.getDni(), 
                usuario.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROL_" + usuario.getRol().name()))
        );
    }
}