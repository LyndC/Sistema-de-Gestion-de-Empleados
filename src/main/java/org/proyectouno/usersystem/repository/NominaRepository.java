package org.proyectouno.usersystem.repository;

import java.util.List;

import org.proyectouno.usersystem.entity.Nomina;
import org.proyectouno.usersystem.enums.EstadoNomina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NominaRepository extends JpaRepository<Nomina, Long>  {

	List<Nomina> findByMes(Integer mes);

	List<Nomina> findByEmpleadoId(Long empleadoId);
	
	List<Nomina> findByEstado(EstadoNomina estado);

	List<Nomina> findByEmpleadoIdOrderByFechaSubidaDesc(Long empleadoId);

	List<Nomina> findByEmpleadoIdAndMesAndAnio(Long idEmpleado, Integer mes, Integer anio);
	
	List<Nomina> findByEmpleadoIdAndEstado(Long EmpleadoId, EstadoNomina estado);

}
