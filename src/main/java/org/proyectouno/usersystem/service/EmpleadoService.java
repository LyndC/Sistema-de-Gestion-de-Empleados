package org.proyectouno.usersystem.service;

import java.util.List;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService {
	private final EmpleadoRepository empleadoRepository;
	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional // crear nuevo empleado
	public void registrarNuevoEmpleado(Empleado nuevoEmpleado) {
		if (empleadoRepository.findByDni(nuevoEmpleado.getDni()).isPresent()) {
			throw new BusinessException("El DNI: " + nuevoEmpleado.getDni() + " ya esta registrado.");
		}
		if (empleadoRepository.findByEmail(nuevoEmpleado.getEmail()).isPresent()) {
			throw new BusinessException("El email:" + nuevoEmpleado.getEmail() + "ya esta registrado.");
		}
		if (!nuevoEmpleado.getDni().matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
			throw new BusinessException("Formato de DNI Inválido.");
		}
		if (!nuevoEmpleado.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
			throw new BusinessException("Formato de email inválido");
		}
		if(!validarLetraDNI(nuevoEmpleado.getDni())) {
			throw new BusinessException("La letra no coincide con el DNI");
		}

		String passwordCifrada = passwordEncoder.encode(nuevoEmpleado.getPassword());
		nuevoEmpleado.setPassword(passwordCifrada);
		nuevoEmpleado.setEstado(Estado.ACTIVO);
		empleadoRepository.save(nuevoEmpleado);
	}

	@Transactional // actualizar empleado existente
	public void actualizarEmpleado(Empleado empleado) {

		Empleado existente = empleadoRepository.findById(empleado.getId())
				.orElseThrow(() -> new BusinessException("Empleado no encontrado."));

		if (!empleado.getDni().matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
			throw new BusinessException("Formato de DNI Inválido.");
		}
		if (!empleado.getEmail().matches("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$")) {
			throw new BusinessException("Formato de email inválido");
		}
		
		if(!validarLetraDNI(empleado.getDni())) {
			throw new BusinessException("La letra no coincide con el DNI");
		}

		empleadoRepository.findByDni(empleado.getDni()).ifPresent(e -> {
			if (!e.getId().equals(empleado.getId())) {
				throw new BusinessException("El DNI ya pertenece a otro empleado.");
			}
		});

		usuarioRepository.findByEmail(empleado.getEmail()).ifPresent(u -> {
			if (!u.getId().equals(empleado.getId())) {
				throw new BusinessException("El email ya pertenece a otro empleado.");
			}
		});

		empleadoRepository.save(empleado);
	}

	@Transactional //baja lógica
	public void darDeBaja(Long id) {
		Empleado e = empleadoRepository.findById(id)
				.orElseThrow(() -> new BusinessException("Empleado no encontrado."));

		e.setEstado(Estado.INACTIVO);
		empleadoRepository.save(e);
	}

	// Read

	public List<Empleado> listarTodos() {
		return empleadoRepository.findAll();
	}

	public List<Empleado> buscarPorEstado(Estado estado) {
		return empleadoRepository.findByEstado(estado);
	}

	public List<Empleado> buscarConFiltros(String nombre, String apellidos, String dni, Estado estado, Compania compania, Departamento departamento) {
		if (departamento != null && compania != null) {
	        if (!departamento.getId().getCompania().equals(compania.getId())) {
	            throw new BusinessException("El departamento seleccionado no pertenece a la compañía elegida.");
	        }
	    }
		String n = (nombre == null || nombre.isBlank()) ? null : nombre;
	    String a = (apellidos == null || apellidos.isBlank()) ? null : apellidos;
	    String d = (dni == null || dni.isBlank()) ? null : dni;

	    return empleadoRepository.buscarConFiltros(n, a, d, estado, departamento);
	}
	

	public List<Empleado> buscarPorDepartamento(Departamento depto) {
		return empleadoRepository.findByDepartamento(depto);
	}
	
	//MODULO 23
	private boolean validarLetraDNI(String dni) {
		if(dni == null || dni.length()!=9) 
			return false;
		String numeroStr = dni.substring(0, 8);
		char letraDni = Character.toUpperCase(dni.charAt(8));
		
		String letrasValidas ="TRWAGMYFPDXBNJZSQVHLCKE";
		int numero = Integer.parseInt(numeroStr);
		int indice =  numero % 23;
		char letraCorrecta= letrasValidas.charAt(indice);
		
		return letraDni == letraCorrecta;
				
	}

}
