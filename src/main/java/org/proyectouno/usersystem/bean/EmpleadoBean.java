package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.enums.Rol;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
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
	private final AdminBean adminBean;
	private final EmpleadoRepository empleadoRepository;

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
		nuevoEmpleado.setEstado(Estado.ACTIVO);
		 this.listaEmpleados = empleadoService.listarTodos();
		//cargarDatos();
	}

	public void cargarDatos() {
		this.listaEmpleados = empleadoService.buscarConFiltros(filtroNombre, filtroApellidos, filtroDni, filtroEstado, companiaIdFormulario, companiaIdFormulario);
		this.listaCompanias = companiaService.listarTodos(); 
		
	}

	// método para crear nuevo empleado o editar empleado
	public void guardarEmpleado() {
		try { 
			if(this.editarEmpleado) {
				nuevoEmpleado.setIdCompania(companiaIdFormulario);
			}
			
			if (nuevoEmpleado.getId() == null) {
				nuevoEmpleado.setRol(Rol.USER);
				empleadoService.guardarDTO(nuevoEmpleado);
			} 
			else {
				empleadoService.actualizar(nuevoEmpleado.getId(), nuevoEmpleado);
			}
			this.empleadoRepository.flush();
			
			//cargarDatos();
			this.limpiarFormulario();
			
			addMensaje(FacesMessage.SEVERITY_INFO, "Éxito", "Empleado guardado correctamente.");
			this.adminBean.cambiarVista("LISTADO");

		} catch (BusinessException e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error",
					"No se pudo guardar el empleado: " + e.getLocalizedMessage());
		} catch(Exception e) {
			addMensaje(FacesMessage.SEVERITY_ERROR, "Error de Base de Datos",
	                "El teléfono o usuario ya se encuentra registrado en el sistema.");
		}
		System.out.println("ENTRA EN GUARDAR EMPLEADO");
		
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
		this.nuevoEmpleado.setFechaAlta(LocalDate.now());
		this.nuevoEmpleado.setEstado(Estado.ACTIVO);
		this.companiaIdFormulario = null;// estado inicial para poder seleccionar compania
		this.listaDepartamentosFormulario = new ArrayList<>();
		this.editarEmpleado = false;
		this.listaCompanias = companiaService.listarTodos();
		this.adminBean.cambiarVista("FORM_EMPLEADO"); 
	}

	public void prepararEditarEmpleado(EmpleadoDTO empleado) {
		this.nuevoEmpleado = empleado;
		this.editarEmpleado = true;
		this.listaCompanias = companiaService.listarTodos();
		this.companiaIdFormulario = empleado.getIdCompania();
		actualizarDepartamentosFormulario();
		this.adminBean.cambiarVista("FORM_EMPLEADO");
		System.out.println("editando empleado");
		
	}

	public void prepararVisualizarEmpleado(EmpleadoDTO empleado) {
		this.empleadoSeleccionado = empleado;
		this.adminBean.cambiarVista("VER_EMPLEADO");
		System.out.println("Visualizando empleado");
		
	}

	public void aplicarFiltros() {
		this.listaEmpleados = empleadoService.buscarConFiltros(filtroNombre, filtroApellidos, filtroDni, filtroEstado,
				filtroCompaniaId, filtroDeptoId);
	}
	//para filtrar
	public void actualizarDepartamentosFiltro() {
		this.filtroDeptoId = null;
		if (filtroCompaniaId != null) {
			this.listaDepartamentosFiltro = departamentoService.buscarPorCompaniaId(this.companiaIdFormulario);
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
	//metodo para crear o editar empleado
	public void actualizarDepartamentosFormulario() {
		if(!this.editarEmpleado) {
		nuevoEmpleado.setIdDepartamento(null);
		}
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