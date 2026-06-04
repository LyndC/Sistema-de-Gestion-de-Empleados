package org.proyectouno.usersystem.dto;

import java.time.LocalDateTime;
import java.util.List;

import org.proyectouno.usersystem.enums.EstadoCompania;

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
public class CompaniaDTO extends BaseDTO {
	
	private static final long serialVersionUID = 1L;
	
	//atributos compania
	@NotBlank(message = "Nombre obligatorio.")
	private String nombre;
	@NotBlank(message="CIF obligatorio.")
	@Pattern(regexp = "^[ABCDEFGHJNPQRSUVW]\\d{7}[0-9A-J]$", message = "Formato incorrecto.")
	private String cif;
	private EstadoCompania estado = EstadoCompania.ACTIVA;
	private LocalDateTime fechaRegistro = LocalDateTime.now();
	
	//atributos para relaciones y mostrar en la vista y evitar valores nulos
	private Integer totalDeptos;
	private List<DepartamentoDTO> departamentos = new java.util.ArrayList<>();
	
	
}
