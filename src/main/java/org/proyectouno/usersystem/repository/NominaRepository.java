package org.proyectouno.usersystem.repository;

import java.util.List;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Nomina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NominaRepository extends JpaRepository<Nomina, Long> {

	List<Nomina> findByMes(String mes);

	List<Nomina> findByEmpleadoId(Long empleadoId);

	List<Nomina> findByEmpleadoOrderByFechaSubidaDesc(Empleado empleado);

	List<Nomina> findByEmpleadoIdAndMesAndAnio(Long idEmpleado, Integer mes, Integer anio);

}
