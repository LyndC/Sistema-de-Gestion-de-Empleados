package org.proyectouno.usersystem.service;

import java.time.LocalDateTime;
import java.util.List;

import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Nomina;
import org.proyectouno.usersystem.enums.EstadoCompania;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.enums.EstadoNomina;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.EmpleadoFilter;
import org.proyectouno.usersystem.mapper.BaseMapper;
import org.proyectouno.usersystem.mapper.EmpleadoMapper;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.NominaRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService extends BaseService<Empleado, EmpleadoDTO, Long> {

	private final EmpleadoRepository empleadoRepository;
	private final DepartamentoRepository departamentoRepository;
	private final NominaRepository nominaRepository;
	private final PasswordEncoder passwordEncoder;
	private final EmpleadoMapper empleadoMapper;
	

	@Override
	protected JpaRepository<Empleado, Long> getRepository() {
		return empleadoRepository;
	}

	@Override
	protected BaseMapper<Empleado, EmpleadoDTO> getMapper() {
		return empleadoMapper;
	}

	@Override
	protected String getNombreEntidad() {
		return "Empleado";
	}

	@Override
	protected void antesDeGuardar(Empleado entidad, EmpleadoDTO dto) {
		this.comprobaciones(dto);

		Departamento dep = departamentoRepository.findById(dto.getDepartamento().getId())
				.orElseThrow(() -> new BusinessException("Departamento no encontrado"));

		if (dep.getCompania().getEstado() == EstadoCompania.BAJA) {
			throw new BusinessException("No se puede modificar un empleado cuya compañía está dada de baja.");
		}

		if (dep.getEstado() == EstadoDepartamento.INACTIVO) {
			throw new BusinessException("No se puede modificar un empleado cuyo departamento está inactivo.");
		}

		if (dto.getCompania() == null || !dep.getCompania().getId().equals(dto.getCompania().getId())) {
			throw new BusinessException("El departamento no pertenece a la compañía.");
		}

		entidad.setDepartamento(dep);

		if (dto.getPassword() != null) {
			entidad.setPassword(passwordEncoder.encode(dto.getPassword()));
		}
	}

	private void comprobaciones(EmpleadoDTO dto) {
		empleadoRepository.findByDni(dto.getDni()).ifPresent(e -> {
			if (dto.getId() == null || !e.getId().equals(dto.getId())) {
				throw new BusinessException("DNI ya registrado");
			}
		});

		empleadoRepository.findByEmail(dto.getEmail()).ifPresent(u -> {
			if (dto.getId() == null || !u.getId().equals(dto.getId())) {
				throw new BusinessException("Email ya registrado");
			}
		});

		if (dto.getDepartamento() == null || dto.getDepartamento().getId() == null) {
			throw new BusinessException("El ID del departamento es obligatorio");
		}
	}

	@Override
	public void datosActualizados(Empleado entidad, EmpleadoDTO dto) {
		antesDeGuardar(entidad, dto);

		entidad.setNombre(dto.getNombre());
		entidad.setApellidos(dto.getApellidos());
		entidad.setEmail(dto.getEmail());
		entidad.setDni(dto.getDni());
		entidad.setTelefono(dto.getTelefono());
		entidad.setSalario(dto.getSalario());
		entidad.setEstado(dto.getEstado());

	}

	@Override
	public void bajaLogica(Empleado empleado) {
		empleado.setEstado(EstadoUsuario.INACTIVO);
		empleado.setFechaBaja(LocalDateTime.now());
		List<Nomina> nominasActivas = nominaRepository.findByEmpleadoIdAndEstado(empleado.getId(),
				EstadoNomina.DISPONIBLE);
		for (Nomina nomina : nominasActivas) {
			nomina.setEstado(EstadoNomina.NO_DISPONIBLE);
		}
		nominaRepository.saveAll(nominasActivas);
		getRepository().save(empleado);
	}

	public boolean esInactiva(Empleado entidad) {
		return entidad.getEstado() == EstadoUsuario.INACTIVO;
	}

	public List<EmpleadoDTO> buscarConFiltros(EmpleadoFilter filtro) {
		if (filtro.getDeptoId() != null && filtro.getCompaniaId() != null) {
			Departamento d = departamentoRepository.findById(filtro.getDeptoId())
					.orElseThrow(() -> new BusinessException("Departamento no encontrado."));
			if (!d.getCompania().getId().equals(filtro.getCompaniaId())) {
				throw new BusinessException("El departamento no pertenece a la compañía seleccionada.");
			}
		}

		String n = (filtro.getNombre() == null || filtro.getNombre().isBlank()) ? null
				: "%" + filtro.getNombre().trim() + "%";

		String a = (filtro.getApellidos() == null || filtro.getApellidos().isBlank()) ? null
				: "%" + filtro.getApellidos().trim() + "%";
		String d = (filtro.getDni() == null || filtro.getDni().isBlank()) ? null
				: "%" + filtro.getDni().trim() + "%";

		List<Empleado> resultado = empleadoRepository.buscarConFiltros(n, a, d, filtro.getEstado(),
				filtro.getFechaDesde(), filtro.getFechaHasta());

		if (filtro.getDeptoId() != null) {
			resultado = resultado.stream().filter(
					e -> e.getDepartamento() != null && e.getDepartamento().getId().equals(filtro.getDeptoId()))
					.toList();
		} else if (filtro.getCompaniaId() != null) {
			resultado = resultado.stream()
					.filter(e -> e.getDepartamento() != null && e.getDepartamento().getCompania() != null
							&& e.getDepartamento().getCompania().getId().equals(filtro.getCompaniaId()))
					.toList();
		}
		return resultado.stream().map(empleadoMapper::toDTO).toList();
	}

	public List<EmpleadoDTO> listarPorDepartamento(Long departamentoId) {
		Departamento depto = departamentoRepository.findById(departamentoId)
				.orElseThrow(() -> new BusinessException("Departamento no encontrado"));
		return empleadoRepository.findByDepartamento(depto).stream().map(empleadoMapper::toDTO).toList();
	}

	public int darBajaEmpleadosActivos() {
		List<Empleado> activos = empleadoRepository.findActivos();
		activos.forEach(e -> {
			e.setEstado(EstadoUsuario.INACTIVO);
			e.setFechaBaja(LocalDateTime.now());
		});
		empleadoRepository.saveAll(activos);
		return activos.size();
	}

}