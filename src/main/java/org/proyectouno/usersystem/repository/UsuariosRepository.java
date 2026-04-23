package org.proyectouno.usersystem.repository;

import java.util.Optional;

import org.proyectouno.usersystem.entity.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuariosRepository extends JpaRepository<Usuarios, Long>  {
	// usamos optional para que sea 1 usuario o al ser 0 detenga el programa
	Optional<Usuarios> findByDni(String dni); 
	Optional<Usuarios> findByNombre(String nombre);


}
