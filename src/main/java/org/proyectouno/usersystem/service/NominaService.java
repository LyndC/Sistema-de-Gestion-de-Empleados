package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Nomina;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.repository.NominaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NominaService {
	private final NominaRepository nominaRepository;
	
	@Transactional
	
public void guardarNomina(Nomina nomina) {
		if(nomina.getEmpleado()== null) {
			throw new BusinessException("No se puede guardar una nómina sin un empleado asociado");
		}
		nominaRepository.save(nomina);
	}
	


public List<Nomina> listasNominasByEmpleados(Empleado empleado){
	return nominaRepository.findByEmpleadoOrderByFechaSubidaDesc(empleado);
	}

@Transactional
public void eliminarNomina(Long id) {
    Nomina n = nominaRepository.findById(id)
            .orElseThrow(() -> new BusinessException("La nómina no existe."));
    
    
    nominaRepository.delete(n);
}

}
