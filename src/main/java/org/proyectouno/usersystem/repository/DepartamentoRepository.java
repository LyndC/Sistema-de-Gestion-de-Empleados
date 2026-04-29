package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;
import org.proyectouno.usersystem.entity.Departamento;
import org.springframework.data.jpa.repository.JpaRepository;



public interface DepartamentoRepository extends JpaRepository<Departamento, Long> {
	Optional<Departamento> findById(Long id);
	Optional<Departamento> findByNombre(String nombre);
	List<Departamento> findByCompaniaId(Long companiaId);
	List<Departamento> findByCompaniaNombre(String companiaNombre);
	
	List<Departamento> findByActivoTrue();
	
	
	
	

}

