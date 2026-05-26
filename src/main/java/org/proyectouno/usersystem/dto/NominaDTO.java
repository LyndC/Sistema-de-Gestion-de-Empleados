package org.proyectouno.usersystem.dto;

import java.time.LocalDateTime;

import org.proyectouno.usersystem.enums.EstadoNomina;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NominaDTO extends BaseDTO {

	private static final long serialVersionUID = 1L;

	// atributos nomina
	@NotNull(message = "El mes es obligatorio")
	@Min(value = 1, message = "El mes debe ser entre 1 y 12")
	@Max(value = 12, message = "El mes debe ser entre 1 y 12")
	private Integer mes;
	@NotNull(message = "El año es obligatorio.")
	@Min(value = 2000, message = "Año no válido.")
	private Integer anio;

	private LocalDateTime fechaSubida = LocalDateTime.now();
	private String nombreArchivo; // nombre de archivo en minio
	private EmpleadoDTO empleado;
	private EstadoNomina estado = EstadoNomina.PENDIENTE;

	// calculo para la vista del admin
	public String getPeriodo() {
		if (mes == null || mes < 1 || mes > 12 || anio == null) {
			return "";
		}
		String[] meses = { "", "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio", "Julio", "Agosto", "Septiembre",
				"Octubre", "Noviembre", "Diciembre" };
		return meses[this.mes] + " " + this.anio;
	}
}
