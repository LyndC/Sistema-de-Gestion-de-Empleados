package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.enums.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface DepartamentoRepository extends JpaRepository<Departamento, Long > {
	
	@Query("SELECT d FROM Departamento d WHERE d.nombre = :nombre")
	List<Departamento> findByNombre(String nombre);

	@Query("SELECT d FROM Departamento d WHERE d.compania.id = :companiaId")
	List<Departamento> findByIdCompania(Long companiaId);

	@Query("SELECT d FROM Departamento d LEFT JOIN d.compania c WHERE c.nombre = :companiaNombre")
	List<Departamento> findByCompaniaNombre(String companiaNombre);


	@Query("SELECT d FROM Departamento d WHERE d.estado = :estado")
	List<Departamento> findByEstado(Estado estado);


	@Query("SELECT COUNT(d) FROM Departamento d WHERE d.compania.id = :id")
    long countByIdCompania(Long id);

   
    @Query("SELECT d FROM Departamento d LEFT JOIN FETCH d.empleados WHERE d.id = :id")
    Optional<Departamento> findByIdWithEmpleados(Long id);

    @Query("""
            SELECT d FROM Departamento d
            WHERE (:nombre IS NULL OR LOWER(d.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
            AND (:estado IS NULL OR d.estado = :estado)
            """)
    List<Departamento> buscar(String nombre, Estado estado);
	
	
}

