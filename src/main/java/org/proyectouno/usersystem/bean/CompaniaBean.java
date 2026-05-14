package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.service.CompaniaService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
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
public class CompaniaBean implements Serializable {

	private final CompaniaService companiaService;

	private List<CompaniaDTO> listaCompanias;

	// filtros
	private String filtroNombre;
	private String filtroCif;
	private Estado filtroEstado;

	private CompaniaDTO companiaSeleccionada;
	
	private boolean editarC;

	@PostConstruct
	public void init() {
		cargarDatos();
		companiaSeleccionada = new CompaniaDTO();
	}

	public void cargarDatos() {
		this.listaCompanias = companiaService.listarTodos();
	}

	public void registrarNuevaCompania() {
		try {
			boolean editando = companiaSeleccionada.getId() != null;

			if (editando) {
				companiaService.actualizar(companiaSeleccionada.getId(), companiaSeleccionada);
			} else {
				companiaService.guardarDTO(companiaSeleccionada);
			}

			cargarDatos();
			companiaSeleccionada = new CompaniaDTO();

			addMensaje(FacesMessage.SEVERITY_INFO, "Éxito",
					editando ? "Compañía actualizada correctamente" : "Compañía registrada correctamente");

		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_WARN, "Error de validación", e.getMessage());
		} catch (Exception e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo completar la operación");
		}
	}

	public void cambiarEstadoCompania(CompaniaDTO dto) {
		try {
			companiaService.actualizar(dto.getId(), dto);
			cargarDatos();
		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
		}
	}
	
	public Estado[] getEstados() {
	    return Estado.values();
	}

	public void prepararNuevaCompania() {
		this.companiaSeleccionada = new CompaniaDTO();
		this.companiaSeleccionada.setEstado(Estado.ACTIVO);
		this.editarC = false;
	}

	public void prepararEditarCompania(CompaniaDTO dto) {
		this.companiaSeleccionada = new CompaniaDTO();
		this.companiaSeleccionada.setId(dto.getId());
		this.companiaSeleccionada.setNombre(dto.getNombre());
		this.companiaSeleccionada.setCif(dto.getCif());
		this.companiaSeleccionada.setEstado(dto.getEstado());
		this.editarC = true;
	}

	public void buscar() {
		this.listaCompanias = companiaService.buscar(filtroNombre, filtroCif, filtroEstado);
	}

	public void limpiarFiltros() {
		this.filtroNombre = null;
		this.filtroCif = null;
		this.filtroEstado = null;
		cargarDatos();
	}

	public void eliminarCompania(CompaniaDTO dto) {
		try {
			companiaService.eliminar(dto.getId());
			cargarDatos();
		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
		}
	}

	// método para evitar escribir tanto FacesContext
	private void addMensaje(FacesMessage.Severity severity, String resumen, String detalle) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, resumen, detalle));
	}
}