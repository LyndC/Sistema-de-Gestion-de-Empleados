package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.BaseMapper;
import org.proyectouno.usersystem.specification.ConditionFilter;
import org.proyectouno.usersystem.specification.GenericSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

public abstract class BaseService<T, D, ID> {

	protected abstract JpaRepository<T, ID> getRepository();

	protected abstract BaseMapper<T, D> getMapper();

	protected abstract String getNombreEntidad();

	protected abstract void datosActualizados(T entidadExistente, D dto);

	protected abstract void bajaLogica(T entidad);	
	
	protected abstract boolean esInactiva(T entidad);

	protected void antesDeGuardar(T entity, D dto) {

	}

	public D buscarPorId(ID id) {
		return getRepository().findById(id).map(getMapper()::toDTO)
				.orElseThrow(() -> new BusinessException(getNombreEntidad() + " no encontrado."));
	}

	public List<D> listarTodos() {
		return getRepository().findAll().stream().map(getMapper()::toDTO).toList();
	}

	@Transactional
	public D guardarDTO(D dto) {
		T entidad = getMapper().toEntity(dto);
		antesDeGuardar(entidad, dto);
		
		T entidadGuardada= getRepository().save(entidad);
		return getMapper().toDTO(entidadGuardada);
	}

	
	@Transactional
	public void actualizar(ID id, D dto) {
		T existente = getRepository().findById(id)
				.orElseThrow(() -> new BusinessException(getNombreEntidad() + " no encontrado."));
		datosActualizados(existente, dto);
		getRepository().save(existente);
	}

	@Transactional
	public void eliminar(ID id) {
		T entidad = getRepository().findById(id)
				.orElseThrow(() -> new BusinessException(getNombreEntidad() + "No existe."));
		if (esInactiva(entidad)) { 
	        throw new BusinessException(getNombreEntidad() + " ya está dado de baja.");
	    }
		bajaLogica(entidad);
		
		getRepository().save(entidad);

	}
	
	@SuppressWarnings("unchecked")
    public List<D> buscarConFiltrosGenericos(List<ConditionFilter> filtros) {
        JpaSpecificationExecutor<T> specRepo = (JpaSpecificationExecutor<T>) getRepository();
        Specification<T> spec = GenericSpecification.conFiltros(filtros);
        return specRepo.findAll(spec).stream().map(getMapper()::toDTO).toList();
    }
	
	

}
