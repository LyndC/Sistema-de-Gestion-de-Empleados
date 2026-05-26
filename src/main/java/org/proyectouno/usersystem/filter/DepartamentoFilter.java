package org.proyectouno.usersystem.filter;

import org.proyectouno.usersystem.enums.EstadoDepartamento;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DepartamentoFilter {
	
	private String nombre;
	private EstadoDepartamento estado;
	private String nombreEmpleado;
	 private Long companiaId;

}
