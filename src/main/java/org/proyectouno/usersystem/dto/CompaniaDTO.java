package org.proyectouno.usersystem.dto;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import org.proyectouno.usersystem.enums.Estado;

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
public class CompaniaDTO implements Serializable {
	//atributos compania
	private Long id;
	@NotBlank(message = "Nombre obligatorio.")
	private String nombre;
	@NotBlank(message="CIF obligatorio.")
	@Pattern(regexp = "^[ABCDEFGHJNPQRSUVW][0-9]{7}[0-9A-J]$", message = "Formato incorrecto.")
	private String cif;
	private Estado estado;
	private LocalDate fechaRegistro;
	
	//atributos para relaciones y mostrar en la vista
	private int totalDeptos;
	private List<DepartamentoDTO> departamentos;
	private List<String> nombresDepartamentos;
	
}
