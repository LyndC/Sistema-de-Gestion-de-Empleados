package org.proyectouno.usersystem.filter;

import org.proyectouno.usersystem.enums.EstadoCompania;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CompaniaFilter {

	private String nombre;
	private String cif;
	private EstadoCompania estado;
}
