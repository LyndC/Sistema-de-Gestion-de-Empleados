package org.proyectouno.usersystem.dto;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.enums.Rol;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
@EqualsAndHashCode(callSuper = true) //tambien compara los atrib. del padre
public class EmpleadoDTO extends UsuarioDTO {
	
	@NotBlank(message = "El DNI es obligatorio")
	@Pattern(regexp = "^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$", message= "Formato Incorrecto")
	private String dni;
	@NotBlank(message = "El nombre es obligatorio")
	private String nombre;
	@NotBlank(message = "Los Apellidos son Obligatorios")
	private String apellidos;
	@NotNull
	private String telefono;
	
	private Double salario = 0.0;
	private LocalDate fechaAlta = LocalDate.now();
	private LocalDate fechaBaja;
	
	//datos de las relaciones con compañias y deptos
	private Long idCompania;
	private String nombreCompania;
	private Long idDepartamento;
	private String nombreDepartamento;
	
	//método para obtener el nombre completo
	public String getNombreCompleto() {
        return (this.nombre != null ? this.nombre : "") + " " + (this.apellidos != null ? this.apellidos : "");
    }
}
