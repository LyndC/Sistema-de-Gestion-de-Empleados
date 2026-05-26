package org.proyectouno.usersystem.enums;

public enum EstadoCompania implements EstadoBase {
	
	ACTIVA,
	BAJA;

	@Override
	public String nombre() {
		return this.name();
		
	}
}
