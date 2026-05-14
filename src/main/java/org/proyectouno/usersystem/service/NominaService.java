package org.proyectouno.usersystem.service;

import java.time.LocalDate;
import java.util.List;

import org.proyectouno.usersystem.dto.NominaDTO;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Nomina;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.NominaMapper;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.NominaRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NominaService extends BaseService<Nomina, NominaDTO, Long> {

	private final NominaRepository nominaRepository;
	private final EmpleadoRepository empleadoRepository;
	private final NominaMapper nominaMapper;

	@Override
	protected JpaRepository<Nomina, Long> getRepository() {
		return nominaRepository;
	}

	@Override
	protected NominaDTO toDTO(Nomina entity) {
		return nominaMapper.toDTO(entity);
	}

	@Override
	protected Nomina toEntity(NominaDTO dto) {
		return nominaMapper.toEntity(dto);
	}

	@Override
	protected String getNombreEntidad() {
		return "Nómina";
	}

	
	@Override
	protected void antesDeGuardar(Nomina entidad, NominaDTO dto) {
		
		Empleado empleado = empleadoRepository.findById(dto.getIdEmpleado())
				.orElseThrow(() -> new BusinessException("El empleado no existe."));
		entidad.setEmpleado(empleado);

		
		if (entidad.getFechaSubida() == null) {
			entidad.setFechaSubida(LocalDate.now());
		}
	}

	@Override
	public void datosActualizados(Nomina entidad, NominaDTO dto) {
		
		entidad.setMes(dto.getMes());
		entidad.setAnio(dto.getAnio());
	}

	@Override
	public void bajaLogica(Nomina nomina) {
	
	}

	public List<NominaDTO> listasNominasByEmpleado(Long idEmpleado) {
		Empleado empleado = empleadoRepository.findById(idEmpleado)
				.orElseThrow(() -> new BusinessException("Empleado no encontrado."));

		return nominaRepository.findByEmpleadoOrderByFechaSubidaDesc(empleado).stream().map(nominaMapper::toDTO)
				.toList();
	}

	public List<NominaDTO> buscarConFiltros(Long idEmpleado, Integer mes, Integer anio) {
		return nominaRepository.findByEmpleadoIdAndMesAndAnio(idEmpleado, mes, anio).stream().map(nominaMapper::toDTO)
				.toList();
	}
}