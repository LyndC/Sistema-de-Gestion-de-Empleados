package org.proyectouno.usersystem.enums;

public enum EstadoNomina implements EstadoBase {
	PENDIENTE, DISPONIBLE, NO_DISPONIBLE;

	@Override
	public String nombre() {
		return this.name();
	}

}
