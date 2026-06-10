package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.dto.ImputacionDTO;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Imputacion;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.BaseMapper;
import org.proyectouno.usersystem.mapper.ImputacionMapper;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.ImputacionRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ImputacionService extends BaseService<Imputacion, ImputacionDTO, Long> {

	private final EmpleadoRepository empleadoRepository;
	private final ImputacionRepository imputacionRepository;
	private final ImputacionMapper imputacionMapper;

	@Override
	protected JpaRepository<Imputacion, Long> getRepository() {
		return imputacionRepository;
	}

	@Override
	protected BaseMapper<Imputacion, ImputacionDTO> getMapper() {
		return imputacionMapper;
	}

	@Override
	protected String getNombreEntidad() {
		return "Imputacion";
	}

	@Override
	protected void antesDeGuardar(Imputacion entidad, ImputacionDTO dto) {
		Empleado empleado = empleadoRepository.findById(dto.getEmpleadoId())
				.orElseThrow(() -> new BusinessException("Empleado no encontrado."));

		if (empleado.getEstado() == EstadoUsuario.INACTIVO) {
			throw new BusinessException("El empleado esta inactivo.");
		}
		entidad.setEmpleado(empleado);
	}

	@Override
	protected void datosActualizados(Imputacion entidad, ImputacionDTO dto) {
		antesDeGuardar(entidad, dto);
		entidad.setFechaImputacion(dto.getFechaImputacion());
		entidad.setHoras(dto.getHoras());
		entidad.setDescripcion(dto.getDescripcion());
	}

	@Override
	protected void bajaLogica(Imputacion entidad) {
		imputacionRepository.deleteById(entidad.getId());
	}

	@Override
	protected boolean esInactiva(Imputacion entidad) {
		return false;
	}

	public List<ImputacionDTO> listarPorEmpleado(Long empleadoId) {
	    return imputacionRepository.findByEmpleadoId(empleadoId)
	            .stream().map(imputacionMapper::toDTO).toList();
	}

}
