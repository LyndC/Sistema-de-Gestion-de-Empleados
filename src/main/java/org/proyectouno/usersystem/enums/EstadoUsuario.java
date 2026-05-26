package org.proyectouno.usersystem.enums;

public enum EstadoUsuario implements EstadoBase {

	ACTIVO, INACTIVO, BLOQUEADO;

	@Override
	public String nombre() {
		return this.name();
	}
	
	}
