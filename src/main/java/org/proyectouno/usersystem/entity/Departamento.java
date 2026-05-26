package org.proyectouno.usersystem.entity;

import java.util.List;

import org.proyectouno.usersystem.enums.EstadoDepartamento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "departamento")
@Getter
@Setter
//@NoArgsConstructor
//@AllArgsConstructor
public class Departamento {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "compania_id")
	private Compania compania;

	@Column(nullable = false)
	private String nombre;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EstadoDepartamento estado = EstadoDepartamento.ACTIVO;

	// un departamento tiene muchos empleados
	@OneToMany(mappedBy = "departamento")
	private List<Empleado> empleados;

	public Departamento() {
		
	}
	
	public Departamento(Long id, String nombre) {
		this.id = id;
		this.nombre = nombre;
	}

}
