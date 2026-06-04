package org.proyectouno.usersystem.dto;

import java.time.LocalDateTime;

import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.enums.Rol;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO extends BaseDTO {
	
		
	private static final long serialVersionUID = 1L;
	
		@NotBlank(message = "Introduzca su Username.")
		private String username;
		@NotBlank(message = "Email obligatorio.")
		@Email(message="Formato incorrecto.")
		private String email;
		private Rol rol = Rol.USER;
		private EstadoUsuario estado = EstadoUsuario.ACTIVO;
		private Integer intentosLogin = 0;
		private LocalDateTime fechaUltimoAcceso;
		private LocalDateTime fechaAlta = LocalDateTime.now();
		private LocalDateTime fechaBaja;
		
		//anotacion para aceptar dato de entrada(solo escritura), no de salida
		@NotBlank(message = "La contraseña es obligatoria.")
		@JsonProperty(access = Access.WRITE_ONLY) 
	    private String password;

}
