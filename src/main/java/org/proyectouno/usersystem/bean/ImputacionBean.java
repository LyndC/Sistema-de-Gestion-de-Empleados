package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.dto.ImputacionDTO;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.service.ImputacionService;
import org.proyectouno.usersystem.util.UtilBean;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Named
@ViewScoped
@Getter
@Setter
@RequiredArgsConstructor
public class ImputacionBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private final ImputacionService imputacionService;
	private final UsuarioBean usuarioBean;
	private final UtilBean utilBean;

	private List<ImputacionDTO> listaImputaciones;
	private ImputacionDTO nuevaImputacion = new ImputacionDTO();
	private boolean mostrarFormulario = false;
	private boolean editarImputacion;

	@PostConstruct
	public void init() {
		this.cargarDatos();
	}

	public void cargarDatos() {
		Empleado empleado = usuarioBean.getEmpleadoLogueado();
		if (empleado != null) {
			this.listaImputaciones = imputacionService.listarPorEmpleado(empleado.getId());
		}
	}

	public void prepararNuevaImputacion() {
		this.nuevaImputacion = new ImputacionDTO();
		this.mostrarFormulario = true;
		this.editarImputacion = false;
	}

	public void prepararEditarImputacion(ImputacionDTO imputacion) {
		this.nuevaImputacion = imputacion;
		this.editarImputacion = true;
		this.mostrarFormulario = true;
	}

	public void guardarImputacion() {
		try {
			Empleado empleado = usuarioBean.getEmpleadoLogueado();
			nuevaImputacion.setEmpleadoId(empleado.getId());

			if (nuevaImputacion.getId() == null) {
				imputacionService.guardarDTO(nuevaImputacion);
			} else {
				imputacionService.actualizar(nuevaImputacion.getId(), nuevaImputacion);
			}

			this.cargarDatos();
			this.nuevaImputacion = new ImputacionDTO();
			this.mostrarFormulario = false; 
			utilBean.addInfo("Éxito", "Imputación guardada correctamente.");
		} catch (BusinessException e) {
			utilBean.addError("Error", e.getLocalizedMessage());
		}
	}

	
	public boolean isMostrarFormulario() {
		return mostrarFormulario;
	}
}