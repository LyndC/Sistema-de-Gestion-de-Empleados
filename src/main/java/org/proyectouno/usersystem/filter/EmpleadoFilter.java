package org.proyectouno.usersystem.filter;

import java.time.LocalDateTime;

import org.proyectouno.usersystem.enums.EstadoUsuario;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EmpleadoFilter {

	private String nombre;
	private String apellidos;
	private String dni;
	private EstadoUsuario Estado;
	private Long companiaId;
	private Long deptoId;
	private LocalDateTime fechaDesde;
	private LocalDateTime fechaHasta;

}
