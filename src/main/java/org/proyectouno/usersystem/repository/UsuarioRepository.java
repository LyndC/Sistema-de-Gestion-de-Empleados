package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>, JpaSpecificationExecutor<Empleado> {
	// usamos optional para que sea 1 usuario o al ser 0 detenga el programa
	@Query("SELECT u FROM Usuario u WHERE u.username = :username")
	Optional<Usuario> findByUsername(String username);

	@Query("SELECT u FROM Usuario u WHERE u.email = :email")
	Optional<Usuario> findByEmail(String email);

	@Query("SELECT u FROM Usuario u WHERE u.estado = :estado")
	List<Usuario> findByEstado(EstadoUsuario estado);

	@Query("SELECT u FROM Usuario u WHERE u.username = :username AND u.estado = :estado")
	List<Usuario> findByUsernameAndEstado(String username, EstadoUsuario estado);

	@Query("SELECT COUNT(u) FROM Usuario u WHERE u.estado = :estado")
	long countByEstado(EstadoUsuario estado);

}
