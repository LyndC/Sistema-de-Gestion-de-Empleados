package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Estado;
import org.proyectouno.usersystem.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;


@Repository
public interface EmpleadoRepository  extends JpaRepository<Empleado, Long>{
	

	@Query("SELECT e FROM Empleado e WHERE e.dni = :dni")
	Optional<Empleado> findByDni(String dni);
	
	@Query("SELECT e FROM Empleado e WHERE e.nombre = :nombre")
	Optional<Empleado> findByNombre(String nombre);


	@Query("SELECT e FROM Empleado e WHERE e.apellidos = :apellidos")
	Optional<Empleado> findByApellidos(String apellidos);
	
	Optional<Empleado> findByEmail(String email);
	
	Optional<Empleado> findByTelefono(String telefono);
	

	List<Empleado> findByEstado(Estado estado);

	@Query("SELECT e FROM Empleado e WHERE e.salario = :salario")
	List<Empleado> findBySalario(Double salario);

	@Query("SELECT e FROM Empleado e WHERE e.departamento = :departamento")
	List<Empleado> findByDepartamento(Departamento departamento);

	@Query("SELECT e FROM Empleado e WHERE e.rol = :rol")
	List<Empleado> findByRol(Rol rol);
	
	@Query("SELECT e FROM Empleado e WHERE " +
		       "(:nombre IS NULL OR LOWER(e.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND " +
		       "(:apellidos IS NULL OR LOWER(e.apellidos) LIKE LOWER(CONCAT('%', :apellidos, '%'))) AND " +
		       "(:dni IS NULL OR e.dni LIKE CONCAT('%', :dni, '%')) AND " +
		       "(:estado IS NULL OR e.estado = :estado) AND " +
        "(:departamento IS NULL OR e.departamento = :departamento)")
	List<Empleado> buscarConFiltros(
		    @Param("nombre") String nombre, 
		    @Param("apellidos") String apellidos, 
		    @Param("dni") String dni, 
		    @Param("estado") Estado estado,
		    @Param("departamento") Departamento departamento
		);
	
	
	
}
