package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.enums.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

	@Query("SELECT e FROM Empleado e WHERE e.dni = :dni")
	Optional<Empleado> findByDni(@Param("dni") String dni);

	@Query("SELECT e FROM Empleado e WHERE e.nombre = :nombre")
	Optional<Empleado> findByNombre(@Param("nombre") String nombre);

	@Query("SELECT e FROM Empleado e WHERE e.apellidos = :apellidos")
	Optional<Empleado> findByApellidos(@Param("apellidos") String apellidos);

	Optional<Empleado> findByEmail(String email);

	Optional<Empleado> findByTelefono(String telefono);

	List<Empleado> findByEstado(Estado estado);

	@Query("SELECT e FROM Empleado e WHERE e.salario = :salario")
	List<Empleado> findBySalario(@Param("salario") Double salario);

	@Query("SELECT e FROM Empleado e WHERE e.departamento = :departamento")
	List<Empleado> findByDepartamento(@Param("departamento") Departamento departamento);

	@Query("SELECT e FROM Empleado e WHERE e.rol = :rol")
	List<Empleado> findByRol(@Param("rol") Rol rol);

	@Query("SELECT e FROM Empleado e WHERE "
	        + "(:nombre IS NULL OR LOWER(e.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND "
	        + "(:apellidos IS NULL OR LOWER(e.apellidos) LIKE LOWER(CONCAT('%', :apellidos, '%'))) AND "
	        + "(:dni IS NULL OR e.dni LIKE CONCAT('%', :dni, '%')) AND "
	        + "(:estado IS NULL OR e.estado = :estado) AND "
	        + "(:idDepartamento IS NULL OR e.departamento.id = :idDepartamento) AND " 
	        + "(:idCompania IS NULL OR e.departamento.compania.id = :idCompania)")    
	List<Empleado> buscarConFiltros(
	        @Param("nombre") String nombre, 
	        @Param("apellidos") String apellidos,
	        @Param("dni") String dni, 
	        @Param("estado") Estado estado, 
	        @Param("idCompania") Long idCompania,   
	        @Param("idDepartamento") Long idDepartamento); 

	@Query("SELECT e FROM Empleado e JOIN FETCH e.departamento d JOIN FETCH d.compania c")
	List<Empleado> findAllFull();
}
