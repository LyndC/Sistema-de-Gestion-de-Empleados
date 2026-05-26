package org.proyectouno.usersystem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "empleado")
@Getter
@Setter
@NoArgsConstructor
//@AllArgsConstructor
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

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "departamento_id", nullable = false)
	private Departamento departamento;

	
	
	
	public Empleado(String username,String password,String email, String dni, String nombre, String apellidos, String telefono, Double salario, Departamento departamento) {
		super(username, password, email);
		this.dni = dni;
		this.nombre = nombre;
		this.apellidos = apellidos;
		this.telefono =telefono;
		this.salario = salario;
		this.departamento = departamento;
	}
	
	

}
