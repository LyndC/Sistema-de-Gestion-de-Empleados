package org.proyectouno.usersystem.specification;

import java.io.Serializable;

import org.proyectouno.usersystem.enums.OperadorRelacional;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ConditionFilter implements Serializable {
	private String field;
	private Object valor;
	private OperadorRelacional operador;
	
	
	
	public ConditionFilter(String field, Object valor, OperadorRelacional operador) {
		this.field = field;
		this.valor = valor;
		this.operador = operador;
	}

}
