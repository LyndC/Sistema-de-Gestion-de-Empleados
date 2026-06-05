package org.proyectouno.usersystem.util;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ValidationExcelUtil {
	private final EmpleadoRepository empleadoRepository;
	private final CompaniaRepository companiaRepository;
	private final DepartamentoRepository departamentoRepository;

	// método genérico para validacion de importación masiva
	public void validarEmpleado(EmpleadoDTO dto) throws Exception {
		List<String> errores = new ArrayList<>();

		validarDni(dto, errores);
		validarEmail(dto, errores);
		validarTelefono(dto, errores);
		validarDepartamento(dto, errores);
		validarCompania(dto, errores);

		if (StringUtils.isBlank(dto.getUsername()))
			errores.add("El Username es obligatorio");
		if (StringUtils.isBlank(dto.getPassword()))
			errores.add("La contraseña es obligatoria");
		if (StringUtils.isBlank(dto.getNombre()))
			errores.add("El nombre es obligatorio");
		if (StringUtils.isBlank(dto.getApellidos()))
			errores.add("Los Apellidos son obligatorios");

		if (!errores.isEmpty()) {
			throw new Exception("Lista de errores: " + errores);

		}
	}

	private void validarDni(EmpleadoDTO dto, List<String> errores) {
		if (StringUtils.isBlank(dto.getDni())) {
			errores.add("El DNI es obligatorio.");

		}
		if (!dto.getDni().matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
			errores.add("El DNI tiene un formato incorrecto (ej: 12345678A)");

		}
		if (empleadoRepository.existsByDni(dto.getDni().toUpperCase().trim())) {
			errores.add("El DNI ya esta registrado en nuestro sistema.");
		}
	}

	private void validarEmail(EmpleadoDTO dto, List<String> errores) {
		if (StringUtils.isBlank(dto.getEmail())) {
			errores.add("El email es obligatorio");

		}
		if (!dto.getEmail().trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
			errores.add("El email tiene un formato incorrecto");
		}

		if (empleadoRepository.existsByEmail(dto.getEmail().toUpperCase().trim())) {
			errores.add("El email ya esta registrado en nuestro sistema");
		}
	}

	private void validarTelefono(EmpleadoDTO dto, List<String> errores) {
		if (StringUtils.isBlank(dto.getTelefono())) {
			errores.add("El teléfono es obligatorio ");

		}
		if (!dto.getTelefono().matches("^[0-9]{9,15}$")) {
			errores.add("El teléfono tiene un formato incorrecto");

		}

		if (empleadoRepository.existsByTelefono(dto.getTelefono().toUpperCase().trim())) {
			errores.add("El teléfono ya esta registrado en nuestro sistema.");
		}
	}

	private void validarDepartamento(EmpleadoDTO dto, List<String> errores) {
		if (dto.getDepartamento() == null || StringUtils.isBlank(dto.getDepartamento().getNombre())) {
			errores.add("El departamento es obligatorio");
		} else if (!departamentoRepository.existsByNombreAndCompaniaNombre(dto.getDepartamento().getNombre(),
				dto.getCompania().getNombre())) {
			errores.add(
					"El departamento '" + dto.getDepartamento().getNombre() + "' no existe en la compañía indicada");
		}
	}

	private void validarCompania(EmpleadoDTO dto, List<String> errores) {
		if (dto.getCompania() == null || StringUtils.isBlank(dto.getCompania().getNombre())) {
			errores.add("La compañía es obligatoria");
		} else if (!companiaRepository.existsByNombre(dto.getCompania().getNombre())) {
			errores.add("La compañía '" + dto.getCompania().getNombre() + "' no existe en el sistema");
		}
	}

}
