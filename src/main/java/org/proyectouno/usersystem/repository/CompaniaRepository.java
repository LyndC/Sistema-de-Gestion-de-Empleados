package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.enums.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CompaniaRepository extends JpaRepository<Compania, Long> {

	@Query("SELECT c FROM Compania c WHERE c.nombre = :nombre")
	Optional<Compania> findByNombre(String nombre);

	@Query("SELECT c FROM Compania c WHERE c.cif = :cif")
	Optional<Compania> findByCif(String cif);
	
	
	@Query("SELECT c FROM Compania c WHERE c.estado = :estado")
	List<Compania> findByEstado(Estado estado);

	@Query("SELECT c From Compania c WHERE c.nombre= :nombre AND c.cif = :cif AND c.estado = :estado")
	List<Compania> findByNombreCifAndEstado(String nombre, String cif, Estado estado);

	@Query("SELECT c FROM Compania c LEFT JOIN FETCH c.departamentos")
	List<Compania> findAllWithDepartamentos();

	@Query("""
			SELECT c FROM Compania c
			WHERE (:nombre IS NULL OR LOWER(c.nombre) LIKE CONCAT('%', LOWER(:nombre), '%'))
			AND (:cif IS NULL OR LOWER(c.cif) LIKE CONCAT('%', LOWER(:cif), '%'))
			AND (:estado IS NULL OR c.estado LIKE CONCAT('%', :estado, '%'))
			AND (:estado IS NULL OR c.estado = :estado)
			""")
	List<Compania> buscar(String nombre, String cif, Estado estado);
	
	@Query("SELECT c FROM Compania c LEFT JOIN FETCH c.departamentos d LEFT JOIN FETCH d.empleados WHERE c.id = :id")
	Optional<Compania> findByIdWithDepartamentosAndEmpleados(Long id);

}
