package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Estado;
import org.proyectouno.usersystem.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>  {
	// usamos optional para que sea 1 usuario o al ser 0 detenga el programa
	@Query("SELECT u FROM Usuario u WHERE u.username = :username")
	Optional<Usuario> findByUsername(String username);
	
	
	Optional<Usuario> findByEmail(String email);
	

	List<Usuario> findByEstado(Estado estado);
	
	
	List<Usuario> findByUsernameAndEstado(String username, Estado estado);
	
	
	long countByEstado(Estado estado);

}
