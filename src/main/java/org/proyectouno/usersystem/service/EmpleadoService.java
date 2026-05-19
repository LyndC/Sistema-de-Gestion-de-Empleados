package org.proyectouno.usersystem.service;

import java.time.LocalDate;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.EmpleadoMapper;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.UsuarioRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService extends BaseService<Empleado, EmpleadoDTO, Long> {

	private final EmpleadoRepository empleadoRepository;
	private final UsuarioRepository usuarioRepository;
	private final DepartamentoRepository departamentoRepository;
	private final PasswordEncoder passwordEncoder;
	private final EmpleadoMapper empleadoMapper;

	@Override
	protected JpaRepository<Empleado, Long> getRepository() {
		return empleadoRepository;
	}

	@Override
	protected EmpleadoDTO toDTO(Empleado entity) {
		return empleadoMapper.toDTO(entity);
	}

	@Override
	protected Empleado toEntity(EmpleadoDTO dto) {
		return empleadoMapper.toEntity(dto);
	}

	@Override
	protected String getNombreEntidad() {
		return "Empleado";
	}

	
	@Override
	@Transactional
	protected void antesDeGuardar(Empleado entidad, EmpleadoDTO dto) {
		empleadoRepository.findByDni(dto.getDni())
		.ifPresent(e->{ if(dto.getId() == null || !e.getId().equals(dto.getId())) 
			throw new BusinessException("DNI ya registrado");});
		
		usuarioRepository.findByEmail(dto.getEmail())
		.ifPresent(u->{if(dto.getId() == null || !u.getId().equals(dto.getId()))
			throw new BusinessException("Email ya registrado");});
		
		Departamento dep = departamentoRepository.findById(dto.getIdDepartamento())
				.orElseThrow(() -> new BusinessException("Departamento no encontrado"));
				
		if (!dep.getCompania().getId().equals(dto.getIdCompania())) {
	        throw new BusinessException("El departamento no pertenece a la compañía.");
	    }
		entidad.setDepartamento(dep);
		
		if (entidad.getId() == null) {
			entidad.setEstado(Estado.ACTIVO);
			entidad.setFechaAlta(LocalDate.now());
		}
		if (dto.getPassword() != null) {
			entidad.setPassword(passwordEncoder.encode(dto.getPassword()));
		}

	}

	
	@Override
	@Transactional
	public void datosActualizados(Empleado entidad, EmpleadoDTO dto) {
		empleadoRepository.findByDni(dto.getDni()).ifPresent(e -> {
			if (!e.getId().equals(dto.getId())) {
				throw new BusinessException("El DNI ya pertenece a otro empleado.");
			}
		});

		usuarioRepository.findByEmail(dto.getEmail()).ifPresent(u -> {
			if (!u.getId().equals(dto.getId())) {
				throw new BusinessException("El email ya pertenece a otro empleado.");
			}
		});

		if (dto.getIdDepartamento() != null) {
			Departamento departamento = departamentoRepository.findById(dto.getIdDepartamento())
					.orElseThrow(() -> new BusinessException("Departamento no encontrado."));
			entidad.setDepartamento(departamento);
		}

		entidad.setNombre(dto.getNombre());
		entidad.setApellidos(dto.getApellidos());
		entidad.setEmail(dto.getEmail());
		entidad.setDni(dto.getDni());
		entidad.setTelefono(dto.getTelefono());
		entidad.setSalario(dto.getSalario());
		entidad.setEstado(dto.getEstado());

	}
	
	@Override
	@Transactional
	public void bajaLogica(Empleado empleado) {

		empleado.setEstado(Estado.BAJA_DEFINITIVA);
		empleado.setFechaBaja(LocalDate.now());

	}

	public List<EmpleadoDTO> buscarConFiltros(String nombre, String apellidos, String dni, Estado estado,
			Long idCompania, Long idDepartamento) {
		if (idDepartamento != null && idCompania != null) {
			Departamento d = departamentoRepository.findById(idDepartamento)
					.orElseThrow(() -> new BusinessException("Departamento no encontrado."));
			if (!d.getCompania().getId().equals(idCompania)) {
				throw new BusinessException("El departamento no pertenece a la compañía seleccionada.");
			}
		}

		String n = (nombre == null || nombre.isBlank())
		        ? null
		        : "%" + nombre.trim() + "%";

		String a = (apellidos == null || apellidos.isBlank())
		        ? null
		        : "%" + apellidos.trim() + "%";
		String d = (dni == null || dni.isBlank())
				? null
						: "%" + dni.trim() + "%";

		return empleadoRepository.buscarConFiltros(n, a, d, estado, idCompania, idDepartamento).stream()
				.map(empleadoMapper::toDTO).toList();
	}

	// validaciones
	/*private void validarFormatos(EmpleadoDTO dto) {
		if (!dto.getDni().matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
			throw new BusinessException("Formato de DNI inválido.");
		}
		if (!dto.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
			throw new BusinessException("Formato de email inválido.");
		}
		if (!validarLetraDNI(dto.getDni())) {
			throw new BusinessException("La letra no coincide con el DNI.");
		}
	}
//Módulo 23
	private boolean validarLetraDNI(String dni) {
		if (dni == null || dni.length() != 9)
			return false;
		String letrasValidas = "TRWAGMYFPDXBNJZSQVHLCKE";
		int numero = Integer.parseInt(dni.substring(0, 8));
		char letraCorrecta = letrasValidas.charAt(numero % 23);
		return Character.toUpperCase(dni.charAt(8)) == letraCorrecta;
	}*/
}