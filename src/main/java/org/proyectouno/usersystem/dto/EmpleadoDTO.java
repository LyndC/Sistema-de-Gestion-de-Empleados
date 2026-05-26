package org.proyectouno.usersystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true) // tambien compara los atrib. del padre
public class EmpleadoDTO extends UsuarioDTO {

	private static final long serialVersionUID = 1L;

	@NotBlank(message = "El DNI es obligatorio")
	@Pattern(regexp = "^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$", message = "Formato Incorrecto")
	private String dni;
	@NotBlank(message = "El nombre es obligatorio")
	private String nombre;
	@NotBlank(message = "Los Apellidos son Obligatorios")
	private String apellidos;
	@NotBlank
	private String telefono;

	private Double salario = 0.0;

	// relaciones con compañias y deptos
	private CompaniaDTO compania =  new CompaniaDTO();
	private DepartamentoDTO departamento = new DepartamentoDTO();

	// método para obtener el nombre completo
	public String getNombreCompleto() {
		return (this.nombre != null ? this.nombre : "") + " " + (this.apellidos != null ? this.apellidos : "");
	}
}
