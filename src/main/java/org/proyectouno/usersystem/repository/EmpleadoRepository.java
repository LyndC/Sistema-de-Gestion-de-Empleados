package org.proyectouno.usersystem.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.enums.Rol;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository extends BaseRepository<Empleado, Long>, JpaSpecificationExecutor<Empleado> {

	@Query("SELECT e FROM Empleado e WHERE e.dni = :dni")
	Optional<Empleado> findByDni(@Param("dni") String dni);

	@Query("SELECT e FROM Empleado e WHERE e.apellidos = :apellidos")
	Optional<Empleado> findByApellidos(@Param("apellidos") String apellidos);

	Optional<Empleado> findByEmail(String email);

	Optional<Empleado> findByTelefono(String telefono);

	@Query("SELECT e FROM Empleado e WHERE e.salario = :salario")
	List<Empleado> findBySalario(@Param("salario") Double salario);

	@Query("SELECT e FROM Empleado e WHERE e.departamento = :departamento")
	List<Empleado> findByDepartamento(@Param("departamento") Departamento departamento);

	@Query("SELECT e FROM Empleado e WHERE e.rol = :rol")
	List<Empleado> findByRol(@Param("rol") Rol rol);

	@Query("""
			SELECT e FROM Empleado e
			WHERE (:nombre IS NULL OR e.nombre ILIKE :nombre)
			  AND (:apellidos IS NULL OR e.apellidos ILIKE :apellidos)
			  AND (:dni IS NULL OR e.dni ILIKE :dni)
			  AND (:estado IS NULL OR e.estado = :estado)
			  AND (CAST(:fechaDesde AS date) IS NULL OR e.fechaAlta >= :fechaDesde)
			  AND (CAST(:fechaHasta AS date) IS NULL OR e.fechaAlta <= :fechaHasta)
			""")
	List<Empleado> buscarConFiltros(@Param("nombre") String nombre, @Param("apellidos") String apellidos,
			@Param("dni") String dni, @Param("estado") EstadoUsuario estado,
			@Param("fechaDesde") LocalDateTime fechaDesde, @Param("fechaHasta") LocalDateTime fechaHasta);

	@Query("SELECT e FROM Empleado e JOIN FETCH e.departamento d JOIN FETCH d.compania c")
	List<Empleado> findAllFull();
	
	@Query("SELECT e FROM Empleado e WHERE e.estado = 'ACTIVO'")
	List<Empleado> findActivos();
}
