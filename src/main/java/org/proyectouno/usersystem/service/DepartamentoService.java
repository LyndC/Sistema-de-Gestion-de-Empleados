package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.DepartamentoMapper;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DepartamentoService extends BaseService<Departamento, DepartamentoDTO, Long> {

	private final DepartamentoRepository departamentoRepository;
	private final CompaniaRepository companiaRepository;
	private final DepartamentoMapper departamentoMapper;

	@Override
	protected JpaRepository<Departamento, Long> getRepository() {
		return departamentoRepository;
	}

	@Override
	protected DepartamentoDTO toDTO(Departamento entity) {
		return departamentoMapper.toDTO(entity);
	}

	@Override
	protected Departamento toEntity(DepartamentoDTO dto) {
		return departamentoMapper.toEntity(dto);
	}

	@Override
	protected String getNombreEntidad() {
		return "Departamento";
	}

	@Override
	@Transactional
	protected void antesDeGuardar(Departamento entidad, DepartamentoDTO dto) {
		if (dto.getCompaniaId() != null) {
			Compania compania = companiaRepository.findById(dto.getCompaniaId())
					.orElseThrow(() -> new BusinessException("Compañía no encontrada."));
			entidad.setCompania(compania);
		}

		if (entidad.getEstado() == null) {
			entidad.setEstado(Estado.ACTIVO);
		}

	}

	@Override
	@Transactional
	public void datosActualizados(Departamento entidad, DepartamentoDTO dto) {

		entidad.setNombre(dto.getNombre());
		entidad.setEstado(dto.getEstado());

	}

	@Override
	@Transactional
	public void bajaLogica(Departamento departamento) {

		departamento.setEstado(Estado.BAJA_DEFINITIVA);
		departamento.getEmpleados().forEach(e -> e.setEstado(Estado.BAJA_DEFINITIVA));

	}

	public List<DepartamentoDTO> listarPorCompania(Long idCompania) {
		return departamentoRepository.findByIdCompania(idCompania).stream().map(departamentoMapper::toDTO).toList();
	}

	public List<DepartamentoDTO> buscar(String nombre, Estado estado) {
		return departamentoRepository.buscar(nombre, estado).stream().map(departamentoMapper::toDTO).toList();
	}

	public List<DepartamentoDTO> buscarPorCompaniaId(Long companiaId) {
		return departamentoRepository.findByIdCompania(companiaId).stream().map(departamentoMapper::toDTO).toList();
	}
}