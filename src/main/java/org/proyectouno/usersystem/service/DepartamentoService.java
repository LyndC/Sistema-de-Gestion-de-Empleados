package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.enums.EstadoCompania;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.DepartamentoFilter;
import org.proyectouno.usersystem.mapper.BaseMapper;
import org.proyectouno.usersystem.mapper.DepartamentoMapper;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.proyectouno.usersystem.specification.ConditionFilter;
import org.proyectouno.usersystem.specification.GenericSpecification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DepartamentoService extends BaseService<Departamento, DepartamentoDTO, Long> {

	private final DepartamentoRepository departamentoRepository;
	private final DepartamentoMapper departamentoMapper;
	private final CompaniaRepository companiaRepository;

	@Override
	protected JpaRepository<Departamento, Long> getRepository() {
		return departamentoRepository;
	}

	@Override
	protected BaseMapper<Departamento, DepartamentoDTO> getMapper() {
		return departamentoMapper;
	}

	@Override
	protected String getNombreEntidad() {
		return "Departamento";
	}

	@Override
	protected void antesDeGuardar(Departamento entidad, DepartamentoDTO dto) {
		if (dto.getCompania() != null && dto.getCompania().getId() != null) {
			Compania companiaExistente = companiaRepository.findById(dto.getCompania().getId())
					.orElseThrow(() -> new BusinessException("La compañía seleccionada no existe."));

			if (companiaExistente.getEstado() == EstadoCompania.BAJA) {
				throw new BusinessException("No se puede modificar un departamento cuya compañía está dada de baja.");
			}

			entidad.setCompania(companiaExistente);
		} else {
			throw new BusinessException("Es obligatorio asociar el departamento a una compañía.");
		}
	}

	@Override
	public void datosActualizados(Departamento entidad, DepartamentoDTO dto) {

		entidad.setNombre(dto.getNombre());
		entidad.setEstado(dto.getEstado());

	}

	@Override
	public void bajaLogica(Departamento departamento) {

		departamento.setEstado(EstadoDepartamento.INACTIVO);
		departamento.getEmpleados().forEach(e -> e.setEstado(EstadoUsuario.INACTIVO));

	}

	public List<DepartamentoDTO> listarPorCompania(Long idCompania) {
		return departamentoRepository.findByIdCompania(idCompania).stream().map(departamentoMapper::toDTO).toList();
	}

	public List<DepartamentoDTO> buscar(DepartamentoFilter filtro) {
		String nombre = (filtro.getNombre() == null || filtro.getNombre().isBlank()) ? null
				: filtro.getNombre().toLowerCase();

		return departamentoRepository.buscar(nombre, filtro.getEstado(), filtro.getCompaniaId()).stream()
				.map(departamentoMapper::toDTO).toList();
	}

	@Override
	public boolean esInactiva(Departamento entidad) {
		return entidad.getEstado() == EstadoDepartamento.INACTIVO;
	}

	public List<DepartamentoDTO> listaParaExcel() {
		return departamentoRepository.listaParaExcel().stream().map(departamentoMapper::toDTO).toList();
	}
	
	public List<DepartamentoDTO> buscarConFiltros(List<ConditionFilter> filtros) {
	    return departamentoRepository.findAll(GenericSpecification.conFiltros(filtros))
	            .stream()
	            .map(departamentoMapper::toDTO)
	            .toList();
	}
}
