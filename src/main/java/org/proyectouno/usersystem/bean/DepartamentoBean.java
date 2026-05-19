package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;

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
public class DepartamentoBean implements Serializable {

	private final DepartamentoService departamentoService;
	private final CompaniaService companiaService;
	private final AdminBean adminBean;
	
	private List<DepartamentoDTO> listaDepartamentos;
	private List<CompaniaDTO> listaCompanias;


	private DepartamentoDTO departamentoSeleccionado;
	private CompaniaDTO companiaSeleccionada;

	private String filtroNombre;
	private Estado filtroEstado;

	private Long idCompaniaActual;
	private boolean editarDepartamento;

	@PostConstruct
	public void init() {
		cargarDatos();
		departamentoSeleccionado = new DepartamentoDTO();
	}

	public void cargarDatos() {
		this.listaDepartamentos = departamentoService.listarTodos();
		this.listaCompanias = companiaService.listarTodos();
	}

	public void guardarDepartamento() {

		try {

			if (departamentoSeleccionado.getId() == null) {
				departamentoService.guardarDTO(departamentoSeleccionado);
			} else {
				departamentoService.actualizar(departamentoSeleccionado.getId(), departamentoSeleccionado);
			}

			cargarDatos();

			departamentoSeleccionado = new DepartamentoDTO();
			addMensaje(FacesMessage.SEVERITY_INFO, "Éxito", "Departamento guardado correctamente");
			this.adminBean.cambiarVista("LISTA_COMPANIAS");
		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
		}
	}

	public void prepararNuevoDepartamento(Long companiaId) {
		this.departamentoSeleccionado = new DepartamentoDTO();
		this.departamentoSeleccionado.setCompaniaId(companiaId);
		this.departamentoSeleccionado.setEstado(Estado.ACTIVO);
		this.editarDepartamento = false;
		
		if(companiaId != null) {
			this.companiaSeleccionada = companiaService.buscarPorId(companiaId);
		}
	}

	public void prepararEditarDepartamento(DepartamentoDTO dto) {
		this.departamentoSeleccionado = dto;
		this.editarDepartamento = true;
	}

	public void buscar() {

		this.listaDepartamentos = departamentoService.buscar(filtroNombre, filtroEstado);
	}
	
	private List<DepartamentoDTO> departamentosFiltrados;

	public void listarPorCompania(CompaniaDTO comp) {
	 
	    this.departamentosFiltrados = departamentoService.listarPorCompania(comp.getId());
	    this.companiaSeleccionada = comp; 
	}

	public void limpiarFiltros() {

		filtroNombre = null;
		filtroEstado = null;

		cargarDatos();
	}

	public Estado[] getEstados() {
		return Estado.values();
	}

	// método para evitar escribir tanto FacesContext
	private void addMensaje(FacesMessage.Severity severity, String resumen, String detalle) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, resumen, detalle));
	}
}
