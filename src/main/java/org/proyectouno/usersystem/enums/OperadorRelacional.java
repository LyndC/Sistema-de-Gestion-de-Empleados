package org.proyectouno.usersystem.enums;

public enum OperadorRelacional {
	IGUAL("="),
	DIFERENTE("<>"),
	MAYOR_QUE(">"),
	MENOR_QUE("<"),
	MAYOR_IGUAL_QUE(">="),
	MENOR_IGUAL_QUE("<="),
	CONTIENE("LIKE");
	
	
	private final String simbolo;
	
	OperadorRelacional(String simbolo){
		this.simbolo= simbolo;
	}
	
	public String getSimbolo() {
		return simbolo;
	}

}
