package org.proyectouno.usersystem.entity;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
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
@NoArgsConstructor
@AllArgsConstructor
public class Departamento {
	
	@EmbeddedId
	private DepartamentoId id;
	
	@MapsId("compania")
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "compania_id")
	private Compania compania;

	@Column(nullable = false)
	private String nombre;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Estado estado = Estado.ACTIVO;

	// un departamento tiene muchos empleados
	@OneToMany(mappedBy = "departamento")
	private List<Empleado> empleados;

	

}
