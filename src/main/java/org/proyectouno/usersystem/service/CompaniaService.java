package org.proyectouno.usersystem.service;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompaniaService {

	private final CompaniaRepository companiaRepository;

	@Transactional // crear empresa
	public void registrarNuevaCompania(String nombre, String cif) {
		Compania compania = new Compania();
		compania.setNombre(nombre);
		compania.setCif(cif);

		companiaRepository.save(compania);
	}

	// metodos para el read
	public List<Compania> listarTodas() {
		return companiaRepository.findAll();
	}

	public Optional<Compania> buscarPorNombre(String nombre) {
		return companiaRepository.findByNombre(nombre);
	}

	public Optional<Compania> buscarPorCif(String cif) {
		return companiaRepository.findByCif(cif);
	}

	@Transactional // update
	public void actualizarCompania(Long id, String nuevoNombre, String nuevoCif) {
		Compania compania = companiaRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Compania no encontrada"));
		compania.setNombre(nuevoNombre);
		compania.setCif(nuevoCif);

		companiaRepository.save(compania);
	}

	@Transactional // delete
	public void bajaCompania(Long id) {
		Compania compania = companiaRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Compañia no encontrada"));
		
		compania.setActivo(false);
		companiaRepository.save(compania);
	}
	
	@Transactional
	public void guardar(Compania companiaSeleccionada) {
		companiaRepository.save(companiaSeleccionada);
		
	}

}
