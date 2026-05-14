package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.enums.Rol;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;
import org.proyectouno.usersystem.service.EmpleadoService;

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
public class EmpleadoBean implements Serializable {
	private final EmpleadoService empleadoService;
	private final CompaniaService companiaService;
	private final DepartamentoService departamentoService;

	private List<EmpleadoDTO> listaEmpleados;
	private List<CompaniaDTO> listaCompanias;
	private List<DepartamentoDTO> listaDepartamentosFormulario;
	private List<DepartamentoDTO> listaDepartamentosFiltro;

	// atributos formulario
	private EmpleadoDTO nuevoEmpleado;
	private EmpleadoDTO empleadoSeleccionado;
	private boolean editarEmpleado;

	private Long companiaIdFormulario;

	// filtros vista
	private String filtroNombre;
	private String filtroApellidos;
	private String filtroDni;
	private Estado filtroEstado;
	private Long filtroCompaniaId;
	private Long filtroDeptoId;

	private String vistaActual = "LISTADO";

	@PostConstruct
	public void init() {
		nuevoEmpleado = new EmpleadoDTO();
		cargarDatos();
	}

	public void cargarDatos() {
		this.listaEmpleados = empleadoService.listarTodos(); // List<EmpleadoDTO>
		this.listaCompanias = companiaService.listarTodos(); // List<CompaniaDTO>
	}

	// método para crear nuevo empleado o editar empleado
	public void guardarEmpleado() {
		try {
			nuevoEmpleado.setIdCompania(companiaIdFormulario);

			if (nuevoEmpleado.getId() == null) {
				nuevoEmpleado.setRol(Rol.USER);

				empleadoService.guardarDTO(nuevoEmpleado);
			} else {
				empleadoService.actualizar(nuevoEmpleado.getId(), nuevoEmpleado);
			}

			cargarDatos();
			limpiarFormulario();
			addMensaje(FacesMessage.SEVERITY_INFO, "Éxito", "Empleado guardado correctamente.");
			this.vistaActual = "LISTADO";

		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error",
					"No se pudo guardar el empleado: " + e.getLocalizedMessage());
		}
	}

	public void cambiarEstado(EmpleadoDTO empleado, Estado nuevoEstado) {
		if ("Admin".equalsIgnoreCase(empleado.getUsername())) {
			empleado.setEstado(Estado.ACTIVO);
			addMensaje(FacesMessage.SEVERITY_WARN, "Acción denegada", "El administrador no puede ser desactivado.");
			return;
		}
		empleado.setEstado(nuevoEstado);
		try {
			empleadoService.actualizar(empleado.getId(), empleado);
			addMensaje(FacesMessage.SEVERITY_INFO, "Éxito", "El empleado ahora está: " + nuevoEstado.name());
			cargarDatos();
		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cambiar el estado.");
		}
	}

	// baja lógica
	public void darDeBaja(EmpleadoDTO empleado) {
		if ("Admin".equalsIgnoreCase(empleado.getUsername())) {
			addMensaje(FacesMessage.SEVERITY_WARN, "Acción denegada", "El administrador no puede darse de baja.");
			return;
		}
		try {
			empleadoService.eliminar(empleado.getId());
			cargarDatos();
			addMensaje(FacesMessage.SEVERITY_INFO, "Éxito", "Empleado dado de baja.");
		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error",
					"No se pudo dar de baja al empleado: " + e.getLocalizedMessage());
		}
	}

	public void prepararNuevoEmpleado() {
		this.nuevoEmpleado = new EmpleadoDTO();
		this.companiaIdFormulario = null;// estado inicial para poder seleccionar compania
		this.listaDepartamentosFormulario = new ArrayList<>();
		this.editarEmpleado = false;
		this.listaCompanias = companiaService.listarTodos();
		this.vistaActual = "FORM_EMPLEADO";
	}

	public void prepararEditarEmpleado(EmpleadoDTO empleado) {
		this.nuevoEmpleado = empleado;
		this.editarEmpleado = true;
		this.listaCompanias = companiaService.listarTodos();
		this.companiaIdFormulario = empleado.getIdCompania();
		actualizarDepartamentosFormulario();
		this.vistaActual = "FORM_EMPLEADO";
	}

	public void prepararVisualizarEmpleado(EmpleadoDTO empleado) {
		this.empleadoSeleccionado = empleado;
		this.vistaActual = "VER_EMPLEADO";
	}

	public void aplicarFiltros() {
		this.listaEmpleados = empleadoService.buscarConFiltros(filtroNombre, filtroApellidos, filtroDni, filtroEstado,
				filtroCompaniaId, filtroDeptoId);
	}

	public void actualizarDepartamentosFiltro() {
		this.filtroDeptoId = null;
		if (filtroCompaniaId != null) {
			this.listaDepartamentosFiltro = departamentoService.buscarPorCompaniaId(filtroCompaniaId);
		} else {
			this.listaDepartamentosFiltro = new ArrayList<>();
		}
	}

	public void limpiarFiltros() {
		filtroNombre = null;
		filtroApellidos = null;
		filtroDni = null;
		filtroEstado = null;
		filtroCompaniaId = null;
		filtroDeptoId = null;
		listaDepartamentosFiltro = new ArrayList<>();
		cargarDatos();
	}

	public void actualizarDepartamentosFormulario() {
		nuevoEmpleado.setIdDepartamento(null);
		if (companiaIdFormulario != null) {
			this.listaDepartamentosFormulario = departamentoService.buscarPorCompaniaId(companiaIdFormulario);
		} else {
			this.listaDepartamentosFormulario = new ArrayList<>();
		}
	}

	public Estado[] getEstados() {
		return Estado.values();
	}

	private void limpiarFormulario() {
		this.nuevoEmpleado = new EmpleadoDTO();
		this.companiaIdFormulario = null;
		this.listaDepartamentosFormulario = new ArrayList<>();
	}

	// método para evitar escribir tanto FacesContext
	private void addMensaje(FacesMessage.Severity severity, String resumen, String detalle) {
		FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, resumen, detalle));
	}
}