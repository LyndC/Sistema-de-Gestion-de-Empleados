package org.proyectouno.usersystem.service;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DepartamentoService {

	private final DepartamentoRepository departamentoRepository;
	private final CompaniaRepository companiaRepository;

	@Transactional // creamos departamento
	public void registrarNuevoDepartamento(String nombre, String descripcion, Long idCompania) {
		Compania compania = companiaRepository.findById(idCompania)
				.orElseThrow(() -> new RuntimeException("Compania no encontrada"));
		Departamento departamento = new Departamento();

		departamento.setNombre(nombre);
		departamento.setDescripcion(descripcion);

		departamento.setCompania(compania);

		departamentoRepository.save(departamento);
	}

	// métodos read
	public List<Departamento> listarTodos() {
		return departamentoRepository.findAll();
	}

	public Optional<Departamento> findById(Long id) {
		return departamentoRepository.findById(id);
	}

	public Optional<Departamento> findByNombre(String nombre) {
		return departamentoRepository.findByNombre(nombre);
	}

	@Transactional // update
	public void actualizarDepartamento(Long id, String nuevoNombre, String nuevaDescripcion) {
		Departamento departamento = departamentoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Departamento no encontrado"));
		departamento.setNombre(nuevoNombre);
		departamento.setDescripcion(nuevaDescripcion);

		departamentoRepository.save(departamento);
	}
	
	@Transactional
	public void guardar(Departamento departamento) {
		// TODO Auto-generated method stub
		if (departamento == null) {
            throw new IllegalArgumentException("El departamento no puede ser nulo");
        }
        departamentoRepository.save(departamento);
    
		
	}

	@Transactional
	public void eliminarDepartamento(Long id) { //baja lógica	
		Departamento departamento = departamentoRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Departamento no encontrado"));

		departamento.setActivo(false);
		departamentoRepository.save(departamento);

	}
	

}
