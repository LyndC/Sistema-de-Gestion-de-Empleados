package org.proyectouno.usersystem.service;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompaniaService {

	private final CompaniaRepository companiaRepository;
	private final DepartamentoRepository departamentoRepository;

	@Transactional // crear empresa
	public void registrarNuevaCompania(String nombre, String cif, Estado estado) {
		if (companiaRepository.findByCif(cif).isPresent()) {
			throw new BusinessException("el CIF: " + cif + "ya existe.");
		}
		if (!nombre.matches("^[a-zA-Z0-9À-ÿ\\u00f1\\u00d1]+[a-zA-Z0-9À-ÿ\\u00f1\\u00d1\\s\\.,&'-]*$")) {
			throw new BusinessException("Formato de nombre inválido, debe empezar por letra o número");
		}
		if (!cif.matches("^[ABCDEFGHJNPQRSUVW][0-9]{8}$")) {
			throw new BusinessException("El formato del CIF no es correcto.");
		}
		Compania compania = new Compania();
		compania.setNombre(nombre);
		compania.setCif(cif);
		compania.setEstado(estado != null ? estado : Estado.ACTIVO);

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

	public List<Compania> buscar(String nombre, String cif, Estado estado) {
		return companiaRepository.buscar(nombre, cif, estado);
	}

	public List<Compania> listarTodoConDeptos() {
		return companiaRepository.findAllWithDepartamentos();
	}

	@Transactional // update
	public void actualizarCompania(Compania c) {
		Compania entidad = companiaRepository.findById(c.getId())
				.orElseThrow(() -> new BusinessException("No encontrada"));

		entidad.setNombre(c.getNombre());
		entidad.setCif(c.getCif());
		entidad.setEstado(c.getEstado());

		companiaRepository.save(entidad);
	}

	@Transactional
	public void bajaCompania(Long id) {
	    Compania compania = companiaRepository.findById(id)
	        .orElseThrow(() -> new BusinessException("Compañía no encontrada"));

	    compania.setEstado(Estado.BAJA_DEFINITIVA);

	    // bajar departamentos
	    for (Departamento d : compania.getDepartamentos()) {
	        d.setEstado(Estado.BAJA_DEFINITIVA);

	        // bajar empleados
	        for (Empleado e : d.getEmpleados()) {
	            e.setEstado(Estado.BAJA_DEFINITIVA);
	        }
	    }

	    companiaRepository.save(compania);
	}

	@Transactional
	public void guardar(Compania companiaSeleccionada) {
		companiaRepository.save(companiaSeleccionada);

	}

}
