package org.proyectouno.usersystem.entity;

import java.time.LocalDateTime;

import org.proyectouno.usersystem.enums.EstadoNomina;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name ="nomina")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Nomina extends BaseEntity {
		
	@Column(nullable = false)
	private Integer mes;
	
	@Column(nullable = false)
	private Integer anio;
	
	@Column(name = "fecha_subida", nullable = false)
	private LocalDateTime fechaSubida = LocalDateTime.now();
	
	@Column(name ="nombre_archivo", nullable = false)
	private String nombreArchivo;
	
	@ManyToOne
	@JoinColumn(name = "empleado_id", nullable = false)
	private Empleado empleado;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EstadoNomina estado = EstadoNomina.PENDIENTE; 
	
	

}
