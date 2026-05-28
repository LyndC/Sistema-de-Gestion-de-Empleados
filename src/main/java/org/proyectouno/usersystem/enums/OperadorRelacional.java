package org.proyectouno.usersystem.enums;

public enum OperadorRelacional {
	IGUAL("=", "Igual a"),
	DIFERENTE("<>", "Diferente que"),
	MAYOR_QUE(">", "Mayor que"),
	MENOR_QUE("<", "Menor que"),
	MAYOR_IGUAL_QUE(">=", "Mayor igual que"),
	MENOR_IGUAL_QUE("<=","Menor igual que"),
	CONTIENE("LIKE", "contiene");
	
	
	private final String simbolo;
	private final String label;
	
	OperadorRelacional(String simbolo, String label){
		this.simbolo= simbolo;
		this.label = label;
	}
	
	public String getSimbolo() {
		return simbolo;
	}
	
	public String label() {
		return label;
	}
	

}
