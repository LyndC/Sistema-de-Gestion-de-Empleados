package org.proyectouno.usersystem.util;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.repository.DepartamentoRepository;

public class ValidationExcelUtil {

	// método genérico para validacion de importación masiva
	public static List<String> validarEmpleado(EmpleadoDTO dto) {
		List<String> errores = new ArrayList<>();
		if (StringUtils.isBlank(dto.getUsername())) {
			errores.add("El Username es obligatorio");
		}
		if (StringUtils.isBlank(dto.getPassword())) {
			errores.add("La contraseña es obligatoria");
		}
		if (StringUtils.isBlank(dto.getNombre())) {
			errores.add("El nombre es obligatorio");
		}
		if (StringUtils.isBlank(dto.getApellidos())) {
			errores.add("Los Apellidos son obligatorios");
		}
		if (StringUtils.isBlank(dto.getDni())) {
			errores.add("El DNI es obligatorio");
		} else if (!dto.getDni().matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
			errores.add("El DNI tiene un formato incorrecto (ej: 12345678A)");
		}
		if (StringUtils.isBlank(dto.getEmail())) {
			errores.add("El email es obligatorio");
		} else if (!dto.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
			errores.add("El email tiene un formato incorrecto");
		}
		if (StringUtils.isBlank(dto.getTelefono())) {
			errores.add("El teléfono es obligatorio ");
		} else if (!dto.getTelefono().matches("^[0-9]{9,15}$")) {
			errores.add("El teléfono tiene un formato incorrecto");
		}
		if (dto.getDepartamento() == null || StringUtils.isBlank(dto.getDepartamento().getNombre())) {
			errores.add("El departamento es obligatorio");
		}

		if (dto.getCompania() == null || StringUtils.isBlank(dto.getCompania().getNombre())) {
			errores.add("La compañía es obligatoria");
		}

		return errores;
	}

}
