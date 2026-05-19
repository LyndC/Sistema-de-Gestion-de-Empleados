package org.proyectouno.usersystem.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.enums.Rol;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NegativeOrZero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO implements Serializable {
	
		private Long id;
		@NotBlank(message = "Introduzca su Username.")
		private String username;
		@NotBlank(message = "Email obligatorio.")
		//@Email(message="Formato incorrecto.")
		private String email;
		private Rol rol;
		private Estado estado;
		private int intentosLogin;
		private LocalDateTime fechaUltimoAcceso;
		private LocalDateTime fechaRegistro;
		
		//anotacion para aceptar dato de entrada(solo escritura), no de salida
		@NotBlank(message = "La contraseña es obligatoria.")
		@JsonProperty(access = Access.WRITE_ONLY) 
	    private String password;

}
