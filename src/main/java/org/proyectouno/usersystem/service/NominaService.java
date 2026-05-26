package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.dto.NominaDTO;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Nomina;
import org.proyectouno.usersystem.enums.EstadoNomina;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.BaseMapper;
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
	protected BaseMapper<Nomina, NominaDTO> getMapper() {
		return this.nominaMapper;
	}

	@Override
	protected String getNombreEntidad() {
		return "Nómina";
	}

	@Override
	protected void antesDeGuardar(Nomina entidad, NominaDTO dto) {

		Empleado empleado = empleadoRepository.findById(dto.getEmpleado().getId())
				.orElseThrow(() -> new BusinessException("El empleado no existe."));
		entidad.setEmpleado(empleado);

	}

	@Override
	public void datosActualizados(Nomina entidad, NominaDTO dto) {

		entidad.setMes(dto.getMes());
		entidad.setAnio(dto.getAnio());
	}

	@Override
	public void bajaLogica(Nomina nomina) {
		nomina.setEstado(EstadoNomina.NO_DISPONIBLE);
		nominaRepository.save(nomina);

	}
	
	@Override
	public boolean esInactiva(Nomina entidad) {
		return entidad.getEstado()== EstadoNomina.NO_DISPONIBLE;
	}

	public List<NominaDTO> listasNominasByEmpleado(Long empleadoId) {
		empleadoRepository.findById(empleadoId).orElseThrow(() -> new BusinessException("Empleado no encontrado."));

		return nominaRepository.findByEmpleadoIdOrderByFechaSubidaDesc(empleadoId).stream().map(nominaMapper::toDTO)
				.toList();
	}

	public List<NominaDTO> buscarConFiltros(Long idEmpleado, Integer mes, Integer anio) {
		return nominaRepository.findByEmpleadoIdAndMesAndAnio(idEmpleado, mes, anio).stream().map(nominaMapper::toDTO)
				.toList();
	}
}