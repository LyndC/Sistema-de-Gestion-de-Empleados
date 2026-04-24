package org.proyectouno.usersystem.repository;

import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository  extends JpaRepository<Empleado, Long>{
	
	Optional<Empleado> findByUsuarioNombre(String nombre);
	Optional<Empleado> findByUsuarioDni(String dni);
	
}
