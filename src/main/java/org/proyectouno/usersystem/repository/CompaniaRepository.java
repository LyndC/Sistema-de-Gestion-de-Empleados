package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;
import org.proyectouno.usersystem.entity.Compania;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompaniaRepository extends JpaRepository<Compania, Long> {
	Optional<Compania> findById(Long id);
	Optional<Compania> findByNombre(String nombre);
	Optional<Compania> findByCif(String cif);
	
	List<Compania> findByActivoTrue();
	
	

}

