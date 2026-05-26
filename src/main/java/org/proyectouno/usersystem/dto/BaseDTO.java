package org.proyectouno.usersystem.dto;

import java.io.Serializable;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode( onlyExplicitlyIncluded = true )
public abstract class BaseDTO implements Serializable{
	
	private static final long serialVersionUID = 1L;
	@EqualsAndHashCode.Include
	protected Long id;
 
	public boolean hasId ( )
	{
		return this.id != null;
	}
 
	public void resetId ( )
	{
		this.id = null;
	}
}
