package org.proyectouno.usersystem.service;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.DepartamentoId;
import org.proyectouno.usersystem.entity.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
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
	public void registrarNuevoDepartamento(String nombre, Long idCompania) {
		Compania compania = companiaRepository.findById(idCompania)
				.orElseThrow(() -> new BusinessException("Compania no encontrada"));
		
		Long ultimoId= departamentoRepository.findByIdCompania(idCompania)
				.stream()
				.mapToLong(d -> d.getId().getId())
				.max()
				.orElse(0L);
		
		DepartamentoId nuevaPk = new DepartamentoId(ultimoId + 1, idCompania);
		Departamento departamento = new Departamento();
		
						
		departamento.setId(nuevaPk);
		departamento.setNombre(nombre);
		departamento.setCompania(compania);
		departamento.setEstado(Estado.ACTIVO);
		departamentoRepository.save(departamento);
	}

	// métodos read
	public List<Departamento> listarTodos() {
		return departamentoRepository.findAll();
	}

	public Optional<Departamento> findById(Long idDepto, Long idCompania) {
		DepartamentoId pk = new DepartamentoId(idDepto, idCompania);
		return departamentoRepository.findById(pk);
	}

	public List<Departamento> findByNombre(String nombre) {
		return departamentoRepository.findByNombre(nombre);
	}

	public List<Departamento> buscarPorCompania(Compania cia) {
		if(cia == null || cia.getId() == null) {
			return List.of();
		}
		return departamentoRepository.findByIdCompania(cia.getId());
	}

	public List<Departamento> buscarD(String nombre, Estado estado) {
		if (nombre != null && !nombre.isEmpty()) {
			return departamentoRepository.findByNombre(nombre);
		}
		 if (estado != null) {
		        return departamentoRepository.findByEstado(estado);
		    }

		return departamentoRepository.findAll();
	}

	@Transactional // update
	public void actualizarDepartamento(Long idDepto, Long idCompania, String nuevoNombre) {
		DepartamentoId pk = new DepartamentoId(idDepto, idCompania);
		Departamento departamento = departamentoRepository.findById(pk)
				.orElseThrow(() -> new BusinessException("Departamento no encontrado"));
		departamento.setNombre(nuevoNombre);
		
		departamentoRepository.save(departamento);
	}

	@Transactional
	public void guardar(Departamento departamento) {
		// TODO Auto-generated method stub
		if (departamento == null) {
			throw new BusinessException("Este campo no puede estar vacío");
		}
		departamentoRepository.save(departamento);

	}

	@Transactional // baja lógica
	public void eliminarDepartamento(Long idDepto, Long idCompania) {
		DepartamentoId pk = new DepartamentoId(idDepto, idCompania);
		Departamento departamento = departamentoRepository.findById(pk)
				.orElseThrow(() -> new BusinessException("Departamento no encontrado"));

		departamento.setEstado(Estado.INACTIVO);
		departamentoRepository.save(departamento);

	}

	

}
