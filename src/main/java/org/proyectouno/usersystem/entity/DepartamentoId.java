package org.proyectouno.usersystem.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode

//para crear la clave primaria compuesta de departamento

public class DepartamentoId implements Serializable {
	private Long id;
	
	@Column(name = "compania_id")
	private Long compania;

}
