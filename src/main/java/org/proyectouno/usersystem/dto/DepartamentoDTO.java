package org.proyectouno.usersystem.dto;

import org.proyectouno.usersystem.enums.Estado;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepartamentoDTO {
	//atributos Depto
	private Long id;
	@NotBlank(message = "Nombre obligatorio")
	private String nombre;
	private Estado estado;
	
	
	//relaciones con compania
	private Long companiaId;
	private String companiaNombre;
	
	
	//para conteo de empleados y mostrar en la vista
	private int totalEmpleados;
	
}
