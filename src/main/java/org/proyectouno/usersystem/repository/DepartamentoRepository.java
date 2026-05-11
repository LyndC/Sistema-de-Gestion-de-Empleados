package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.DepartamentoId;
import org.proyectouno.usersystem.entity.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface DepartamentoRepository extends JpaRepository<Departamento, DepartamentoId> {
	
	@Query("SELECT d FROM Departamento d WHERE d.nombre = :nombre")
	List<Departamento> findByNombre(String nombre);

	@Query("SELECT d FROM Departamento d WHERE d.id.compania = :companiaId")
	List<Departamento> findByIdCompania(Long companiaId);

	@Query("SELECT d FROM Departamento d LEFT JOIN d.compania c WHERE c.nombre = :companiaNombre")
	List<Departamento> findByCompaniaNombre(String companiaNombre);


	@Query("SELECT d FROM Departamento d WHERE d.estado = :estado")
	List<Departamento> findByEstado(Estado estado);


	@Query("SELECT COUNT(d) FROM Departamento d WHERE d.id.compania = :id")
	long countByIdCompania(Long companiaId);
	
}

