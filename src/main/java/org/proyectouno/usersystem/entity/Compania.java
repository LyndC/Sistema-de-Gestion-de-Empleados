package org.proyectouno.usersystem.entity;

import java.time.LocalDateTime;
import java.util.List;

import org.proyectouno.usersystem.enums.EstadoCompania;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "compania")
@Getter
@Setter
//@AllArgsConstructor
//@NoArgsConstructor
public class Compania {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String nombre;

	@Column(nullable = false, unique = true)
	private String cif;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EstadoCompania estado = EstadoCompania.ACTIVA;

	@OneToMany(mappedBy = "compania", cascade = CascadeType.ALL)
	private List<Departamento> departamentos;
	
	@Column(name = "fecha_registro")
	private LocalDateTime fechaRegistro = LocalDateTime.now();
	
	
	public Compania() {
	}
	
	
	public Compania(Long id, String nombre, String cif) {
		this.id = id;
		this.nombre = nombre;
		this.cif = cif;
			
		
	}
	
}
