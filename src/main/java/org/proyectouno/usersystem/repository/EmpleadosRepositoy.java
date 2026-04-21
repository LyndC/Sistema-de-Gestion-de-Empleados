package org.proyectouno.usersystem.repository;

import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpleadosRepositoy  extends JpaRepository<Empleado, Long>{
	Optional<Empleado> findById(Long id);
	
}
