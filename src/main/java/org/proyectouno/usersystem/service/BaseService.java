package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.exception.BusinessException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public abstract class BaseService<T, DTO, ID> {
	protected abstract JpaRepository<T, ID> getRepository();

	protected abstract DTO toDTO(T entity);

	protected abstract T toEntity(DTO dto);

	protected abstract String getNombreEntidad();

	protected abstract void datosActualizados(T entidadExistente, DTO dto);

	protected abstract void bajaLogica(T entidad);

	protected void antesDeGuardar(T entity, DTO dto) {

	}

	public DTO buscarPorId(ID id) {
		return getRepository().findById(id).map(this::toDTO)
				.orElseThrow(() -> new BusinessException(getNombreEntidad() + " no encontrado."));
	}

	public List<DTO> listarTodos() {
		return getRepository().findAll().stream().map(this::toDTO).toList();
	}

	@Transactional
	public void guardarDTO(DTO dto) {
		guardar(toEntity(dto));
	}

	@Transactional
	public void guardar(T entity) {
		getRepository().save(entity);
	}

	@Transactional
	public void actualizar(ID id, DTO dto) {
		T existente = getRepository().findById(id)
				.orElseThrow(() -> new BusinessException(getNombreEntidad() + " no encontrado."));
		datosActualizados(existente, dto);
		getRepository().save(existente);
	}

	@Transactional
	public void eliminar(ID id) {
		T entidad = getRepository().findById(id)
				.orElseThrow(() -> new BusinessException(getNombreEntidad() + "No existe."));
		bajaLogica(entidad);

		getRepository().save(entidad);

	}

}
