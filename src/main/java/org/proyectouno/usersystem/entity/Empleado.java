package org.proyectouno.usersystem.entity;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "empleado")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Empleado extends Usuario {

	@Column(unique = true, nullable = false, length = 9)
	private String dni;

	@Column(nullable = false)
	private String nombre;

	@Column(nullable = false)
	private String apellidos;

	@Column(unique = true, length = 15)
	private String telefono;

	@Column(nullable = false)
	private Double salario = 0.0;

	// Relación con Departamento ()
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumns({ @JoinColumn(name = "departamento_id", referencedColumnName = "id"),
			@JoinColumn(name = "compania_id", referencedColumnName = "compania_id") })
	private Departamento departamento;

	@Column(name = "fecha_alta")
	private LocalDate fechaAlta;

	@Column(name = "fecha_baja")
	private LocalDate fechaBaja;

}
