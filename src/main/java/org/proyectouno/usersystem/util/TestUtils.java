package org.proyectouno.usersystem.util;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;

public class TestUtils {

	public static Compania getCompania() {
		Compania compania = new Compania();
		compania.setId(1L);
		compania.setNombre("JUPITER SL");
		compania.setCif("B12345678");
		
		return compania;
	}
	
	public static Departamento getDepartamento() {
		Departamento departamento = new Departamento();
		departamento.setId(1L);
		departamento.setNombre("Recursos Humanos");
		departamento.setCompania(getCompania());
			
		return departamento;
	}
	
	public static Empleado getEmpleado() {
		Empleado empleado = new Empleado();
		empleado.setId(1L);
		empleado.setUsername("Pepe.fuentes");
		empleado.setNombre("Pepito");
		empleado.setApellidos("Fuentes");
		empleado.setDni("12345678A");
		empleado.setEmail("pepitof@email.com");
		empleado.setTelefono("999999999");
		empleado.setDepartamento(getDepartamento());
		empleado.setSalario(1400.0);
	
		return empleado;
		
		
	}
	
	public static CompaniaDTO getCompaniaDTO() {
	    CompaniaDTO companiaDTO = new CompaniaDTO();
	    companiaDTO.setId(1L);
	    companiaDTO.setNombre("JUPITER SL");
	    companiaDTO.setCif("B12345678");
	    return companiaDTO;
	}
	
	public static DepartamentoDTO getDepartamentoDTO() {
	    DepartamentoDTO departamentoDTO = new DepartamentoDTO();
	    departamentoDTO.setId(1L);
	    departamentoDTO.setNombre("Recursos Humanos");
	    departamentoDTO.setCompania(getCompaniaDTO());
	    return departamentoDTO;
	}
	
	public static EmpleadoDTO getEmpleadoDTO() {
	    EmpleadoDTO empleadoDTO = new EmpleadoDTO();

	    empleadoDTO.setId(1L);
	    empleadoDTO.setUsername("pepe.fuentes");
	    empleadoDTO.setEmail("pepe@email.com");
	    empleadoDTO.setPassword("123456");
	    empleadoDTO.setDni("12345678A");
	    empleadoDTO.setNombre("Pepe");
	    empleadoDTO.setApellidos("Fuentes");
	    empleadoDTO.setTelefono("999999999");
	    empleadoDTO.setSalario(1400.0);

	    empleadoDTO.setCompania(getCompaniaDTO());
	    empleadoDTO.setDepartamento(getDepartamentoDTO());

	    return empleadoDTO;
	}

}
