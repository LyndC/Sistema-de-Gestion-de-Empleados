package org.proyectouno.usersystem.repository;

import java.util.List;

import org.proyectouno.usersystem.entity.Imputacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImputacionRepository extends JpaRepository<Imputacion, Long> {

	List<Imputacion> findByEmpleadoId(Long empleadoId);

}
