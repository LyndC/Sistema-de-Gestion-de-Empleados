package org.proyectouno.usersystem.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "imputacion")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Imputacion extends BaseEntity {

	@ManyToOne
	@JoinColumn(name = "empleado_id")
	private Empleado empleado;

	@Column(nullable = false)
	private LocalDateTime fechaImputacion = LocalDateTime.now();

	@Column(nullable = false)
	private Double horas;

	@Column(length = 255)
	private String descripcion;

}
