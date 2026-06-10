package org.proyectouno.usersystem.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImputacionDTO extends BaseDTO {
	
	private Long empleadoId;
	@NotNull
	private LocalDateTime fechaImputacion = LocalDateTime.now();
	@NotNull
	private Double horas = 0.0;
	@NotBlank
	private String descripcion;
}	
