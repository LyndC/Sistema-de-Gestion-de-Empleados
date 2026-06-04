package org.proyectouno.usersystem.dto;

import org.proyectouno.usersystem.enums.EstadoDepartamento;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepartamentoDTO extends BaseDTO {

	private static final long serialVersionUID = 1L;
	// atributos Depto
	@NotBlank(message = "Nombre obligatorio")
	private String nombre;
	private EstadoDepartamento estado = EstadoDepartamento.ACTIVO;

	private CompaniaDTO compania;

	// conteo de empleados y mostrar en la vista
	private Integer totalEmpleados;
	

}
