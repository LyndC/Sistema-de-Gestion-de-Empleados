package org.proyectouno.usersystem.service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Nomina;
import org.proyectouno.usersystem.enums.EstadoCompania;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.enums.EstadoNomina;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.BaseMapper;
import org.proyectouno.usersystem.mapper.EmpleadoMapper;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.NominaRepository;
import org.proyectouno.usersystem.specification.ConditionFilter;
import org.proyectouno.usersystem.specification.GenericSpecification;
import org.proyectouno.usersystem.util.UtilImportExcel;
import org.proyectouno.usersystem.util.ValidationExcelUtil;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService extends BaseService<Empleado, EmpleadoDTO, Long> {

	private final EmpleadoRepository empleadoRepository;
	private final DepartamentoRepository departamentoRepository;
	private final CompaniaRepository companiaRepository;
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
		System.out.println("DTO ID: " + dto.getId());
		if (dto.getDepartamento() == null || dto.getDepartamento().getId() == null) {
			throw new BusinessException("El ID del departamento es obligatorio");
		}

		empleadoRepository.findByDni(dto.getDni()).ifPresent(e -> {
			if (dto.getId() == null || !e.getId().equals(dto.getId())) {
				System.out.println(">>> EMPLEADO ENCONTRADO ID: " + e.getId() + " DTO ID: " + dto.getId());
				throw new BusinessException("DNI ya registrado");
			}
		});

		empleadoRepository.findByEmail(dto.getEmail()).ifPresent(u -> {
			if (dto.getId() == null || !u.getId().equals(dto.getId())) {
				throw new BusinessException("Email ya registrado");
			}
		});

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

	public List<EmpleadoDTO> buscarConFiltros(List<ConditionFilter> filtros) {
		Specification<Empleado> spec = GenericSpecification.conFiltros(filtros);
		List<Empleado> resultado = empleadoRepository.findAll(spec);
		return resultado.stream().sorted(Comparator.comparing(
                (Empleado e) -> e.getEstado() != EstadoUsuario.ACTIVO
            )).map(empleadoMapper::toDTO).toList();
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

	@Transactional
	public List<String> procesarImportacionMasiva(InputStream inputStream) throws IOException {
		List<String> errores = new ArrayList<>();
		List<EmpleadoDTO> lista = UtilImportExcel.leerExcel(inputStream);

		for (int i = 0; i < lista.size(); i++) {
			EmpleadoDTO dto = lista.get(i);
			System.out.println("Fila " + (i + 1) + ": " + dto);
			List<String> validaciones = ValidationExcelUtil.validarEmpleado(dto);

			if (!validaciones.isEmpty()) {
				errores.add("Fila " + (i + 1) + ": " + validaciones);
				continue;
			}
			if (dto.getCompania() == null || dto.getDepartamento() == null) {
				errores.add("Fila " + (i + 1) + ": Compañía o departamento vacíos");
				continue;
			}
			
			String compName = dto.getCompania().getNombre().trim();
			String deptName = dto.getDepartamento().getNombre().trim();
			String email = dto.getEmail().trim().toLowerCase();

			if (empleadoRepository.findByEmail(email).isPresent()) {
				errores.add("Fila " + (i + 1) + ": Email ya existe: " + email);
				continue;
			}

			Compania comp = companiaRepository.findByNombre(compName).orElse(null);

			if (comp == null) {
				errores.add("Fila " + (i + 1) + ": La compañía '" + compName + "' no existe");
				continue;
			}

			Optional<Departamento> departamento = departamentoRepository.findByNombreAndCompaniaId(deptName,
					comp.getId());

			if (departamento.isEmpty()) {
				errores.add("Fila " + (i + 1) + ": El departamento '" + deptName + "' no existe en la compañía '"
						+ compName + "'");
				continue;
			}

			Empleado emp = empleadoMapper.toEntity(dto);
			emp.setDepartamento(departamento.get());

			empleadoRepository.save(emp);
		}

		return errores;
	}

}
