package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepartamentoRepository extends BaseRepository<Departamento, Long> {

	@Query("SELECT d FROM Departamento d WHERE d.compania.id = :companiaId")
	List<Departamento> findByIdCompania(Long companiaId);

	@Query("SELECT d FROM Departamento d LEFT JOIN d.compania c WHERE c.nombre = :companiaNombre")
	List<Departamento> findByCompaniaNombre(String companiaNombre);

	@Query("SELECT COUNT(d) FROM Departamento d WHERE d.compania.id = :id")
	long countByIdCompania(Long id);

	@Query("SELECT d FROM Departamento d LEFT JOIN FETCH d.empleados WHERE d.id = :id")
	Optional<Departamento> findByIdWithEmpleados(Long id);

	@Query("""
				SELECT d FROM Departamento d
				WHERE (:nombre IS NULL
				OR LOWER(d.nombre) LIKE CONCAT('%', :nombre, '%'))
				AND (:estado IS NULL
				OR d.estado = :estado) AND d.compania.id = :idCompania
			""")
	List<Departamento> buscar(@Param("nombre") String nombre, @Param("estado") EstadoDepartamento estado,
			@Param("idCompania") Long idCompania);

	@Query("SELECT DISTINCT d FROM Departamento d LEFT JOIN FETCH d.compania LEFT JOIN FETCH d.empleados")
	List<Departamento> listaParaExcel();

	Optional<Departamento> findByNombreAndId(String nombre, Long id);

	Optional<Departamento> findByNombreAndCompaniaId(String nombre, Long id);
	
	Optional<Departamento> findByNombreAndCompaniaNombre(String nombre, String companiaNombre);
	
	boolean existsByNombreAndCompaniaNombre(String nombre, String companiaNombre);

}
