package org.proyectouno.usersystem.entity;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "empleados")
@Data
public class Empleado {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Double salario;

	@OneToOne(cascade = CascadeType.ALL)
	@JoinColumn(name = "usuario_id")
	private Usuarios usuario;

	@ManyToOne
	@JoinColumn(name = "departamento_id")
	private Departamento departamento;
	
	@Column(name="fecha_alta")
	private LocalDate fechaAlta;
}
