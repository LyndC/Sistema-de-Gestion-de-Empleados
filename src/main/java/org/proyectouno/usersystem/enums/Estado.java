package org.proyectouno.usersystem.enums;

import lombok.*;

public enum Estado {

	ACTIVO("activo"),
	INACTIVO("inactivo"),
	BAJA_TEMPORAL("Baja temporal"),
	BAJA_DEFINITIVA("Baja definitiva"),
	BLOQUEADO("Bloqueado");
	
	private final String nombre;
	Estado(String nombre){
		this.nombre= nombre;
	}
	
	
}
