package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.dto.NominaDTO;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.service.EmpleadoService;
import org.proyectouno.usersystem.service.NominaService;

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
public class NominaBean implements Serializable {

	private final NominaService nominaService;
	private final EmpleadoService empleadoService;

	private List<NominaDTO> listaNominas;
	private List<EmpleadoDTO> listaEmpleados;

	private NominaDTO nominaSeleccionada;

	private Long filtroEmpleadoId;
	private Integer filtroMes;
	private Integer filtroAnio;

	@PostConstruct
	public void init() {

		nominaSeleccionada = new NominaDTO();
		cargarDatos();
	}

	public void cargarDatos() {

		this.listaNominas = (filtroEmpleadoId == null) ? 
				nominaService.listarTodos() : nominaService.listasNominasByEmpleado(filtroEmpleadoId);
		this.listaEmpleados = empleadoService.listarTodos();
	}

	public void guardarNomina() {
		try {

			nominaService.guardarDTO(nominaSeleccionada);
			cargarDatos();

			nominaSeleccionada = new NominaDTO();
			addMensaje(FacesMessage.SEVERITY_INFO, "Éxito", "Nómina guardada correctamente");
		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage());
		}
	}

	public void buscar() {
		this.listaNominas = nominaService.buscarConFiltros(filtroEmpleadoId, filtroMes, filtroAnio);
	}

	public void limpiarFiltros() {
		filtroEmpleadoId = null;
		filtroMes = null;
		filtroAnio = null;

		cargarDatos();
	}

	// método para evitar escribir tanto FacesContext
	private void addMensaje(FacesMessage.Severity severity, String resumen, String detalle) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, resumen, detalle));
	}
}