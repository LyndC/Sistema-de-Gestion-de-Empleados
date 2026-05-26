package org.proyectouno.usersystem.enums;

public enum EstadoDepartamento implements EstadoBase {
	ACTIVO, INACTIVO;

	@Override
	public String nombre() {
		return this.name();

	}
}
