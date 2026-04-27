package org.proyectouno.usersystem.repository;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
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
	


	@Query("SELECT e FROM Empleado e WHERE e.activo = :activo")
	List<Empleado> findByActivo(boolean activo);

	@Query("SELECT e FROM Empleado e WHERE e.salario = :salario")
	List<Empleado> findBySalario(Double salario);

	@Query("SELECT e FROM Empleado e WHERE e.departamento = :departamento")
	List<Empleado> findByDepartamento(Departamento departamento);

	@Query("SELECT e FROM Empleado e WHERE e.rol = :rol")
	List<Empleado> findByRol(Rol rol);
	
	
	
	
}
