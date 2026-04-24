package org.proyectouno.usersystem.repository;

import java.util.Optional;

import org.proyectouno.usersystem.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>  {
	// usamos optional para que sea 1 usuario o al ser 0 detenga el programa
	Optional<Usuario> findByDni(String dni); 
	Optional<Usuario> findByNombre(String nombre);


}
