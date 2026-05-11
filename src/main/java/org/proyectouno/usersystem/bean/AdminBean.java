package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.DepartamentoId;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Estado;
import org.proyectouno.usersystem.entity.Rol;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;
import org.proyectouno.usersystem.service.EmpleadoService;
import org.proyectouno.usersystem.service.NominaService;
import org.proyectouno.usersystem.service.UsuarioService;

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
public class AdminBean implements Serializable {

	// llamamos a todos loa service
	private final UsuarioService usuarioService;
	private final DepartamentoService departamentoService;
	private final CompaniaService companiaService;
	private final EmpleadoService empleadoService;
	private final NominaService nominaService;

	private List<Empleado> listaEmpleados;
	private List<Departamento> listaDepartamentos;
	private List<Compania> listaCompanias;
	private List<Usuario> listaUsuariosFiltrados;
	private List<Departamento> listaDepartamentosFiltrados;

	private Empleado empleadoSeleccionado;// objeto empleado
	private String filtroNombre;// compania
	private String filtroCif;// compania
	private Estado filtroEstado;// compania
	private String filtNombre; // departamento
	private Estado filtEstado; // departamento
	private boolean editarDepartamento; // departamento
	private String vistaActual = "INICIO";
	private String rutaCompleta = "includes/inicio.xhtml";

	private long totalCompanias;
	private long totalDepartamentos;
	private long totalEmpleados;

	// objetos que el admin puede crear
	private Departamento deptoSeleccionado = new Departamento();
	private Compania companiaSeleccionada = new Compania();
	private Usuario usuarioAEditar;
	private Empleado nuevoEmpleado;

	@PostConstruct
	public void init() {
		cargarDatos();

		nuevoEmpleado = new Empleado();
		deptoSeleccionado = new Departamento();
		companiaSeleccionada = new Compania();
		listaDepartamentos = departamentoService.listarTodos();
		this.listaCompanias = companiaService.listarTodoConDeptos();
	}

	public void cargarDatos() {
		this.listaEmpleados = empleadoService.listarTodos();
		this.listaDepartamentos = departamentoService.listarTodos();
		this.listaCompanias = companiaService.listarTodas();

		this.totalCompanias = listaCompanias.size();
		this.totalDepartamentos = listaDepartamentos.size();
		this.totalEmpleados = listaEmpleados.size();
	}

	public void registrarNuevoEmpleado() { // para registrar usaremos empleado(rellenará todos los datos)
		try {
			if (nuevoEmpleado.getId() == null) {
				if ("Admin".equalsIgnoreCase(nuevoEmpleado.getUsername())) {
					nuevoEmpleado.setRol(Rol.ADMIN);
				} else {
					nuevoEmpleado.setRol(Rol.USER);
				}

				empleadoService.registrarNuevoEmpleado(nuevoEmpleado);
			} else {
				empleadoService.actualizarEmpleado(nuevoEmpleado);
			}
			cargarDatos();
			nuevoEmpleado = new Empleado(); // limpia formulario para el siguiente registro
			this.companiaSeleccionada = null;
			this.listaDepartamentosFiltrados = null;
			this.companiaSeleccionada = new Compania();

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Usuario registrado correctamente"));
			this.vistaActual = "LISTADO";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
					"No se pudo guardar el usuario: " + e.getLocalizedMessage()));
		}
	}

	public void registrarNuevaCompania() {
		try {

			boolean editando = companiaSeleccionada.getId() != null;

			companiaService.guardar(companiaSeleccionada);

			cargarDatos();

			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito",
					editando ? "Compañía actualizada correctamente" : "Compañía registrada correctamente"));

			companiaSeleccionada = new Compania();

			this.vistaActual = "LISTA_COMPANIAS";

		} catch (Exception e) {

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo guardar la compañía"));
		}
	}

	public void registrarNuevoDepartamento() {
		try {
			if (deptoSeleccionado.getId() == null || deptoSeleccionado.getId().getId() == null) {
				departamentoService.registrarNuevoDepartamento(deptoSeleccionado.getNombre(),
						deptoSeleccionado.getCompania().getId());
			} else {
				departamentoService.guardar(deptoSeleccionado);
			}
			cargarDatos();

			deptoSeleccionado = new Departamento();
			deptoSeleccionado.setId(new DepartamentoId());

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Departamento creado correctamente"));
			this.vistaActual = "LISTA_COMPANIAS";
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error", "No se pudo crear el Departamento"));
		}
	}

	public void cambiarEstado(Usuario usuario, Estado nuevoEstado) {
		if ("Admin".equalsIgnoreCase(usuario.getUsername())) {
			usuario.setEstado(Estado.ACTIVO);
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
					"Acción denegada", "El administrador no puede ser desactivado."));
			return;
		}
		usuario.setEstado(nuevoEstado);

		try {
			empleadoService.actualizarEmpleado((Empleado) usuario);

			String mensaje = "Este usuario ahora esta: " + nuevoEstado.name() + " .";
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
			cargarDatos();
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cambiar el estado"));
		}
	}

	public void cambiarEstadoCompania(Compania compania) {
		try {
			companiaService.actualizarCompania(compania);
			cargarDatos();

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Estado actualizado correctamente"));

		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
		}
	}

	public void cambiarEstadoDepartamento(Departamento departamento) {
		departamentoService.guardar(departamento);
		cargarDatos();
	}

	public void filtrarDeptosPorCompania() {

		if (this.companiaSeleccionada != null && this.companiaSeleccionada.getId() != null) {
			this.listaDepartamentos = departamentoService.buscarPorCompania(this.companiaSeleccionada);
		} else {
			this.listaDepartamentos = departamentoService.listarTodos();
		}
	}

	public void cambiarVista(String vista) {
		this.vistaActual = vista;
		if ("LISTA_COMPANIAS".equals(vista)) {
			this.listaCompanias = companiaService.listarTodoConDeptos();
		}
	}

	public String getRutaCompleta() {
		if (this.vistaActual == null) {
			return "includes/inicio.xhtml";
		}
		if (this.vistaActual.equals("FORM_COMPANIA"))
			return "includes/formCompania.xhtml";
		if (this.vistaActual.equals("FORM_DEPTO"))
			return "includes/formDepto.xhtml";
		if (this.vistaActual.equals("FORM_USUARIO"))
			return "includes/formEmp.xhtml";
		if (this.vistaActual.equals("LISTADO"))
			return "includes/listado.xhtml";
		if (this.vistaActual.equals("LISTA_COMPANIAS"))
			return "includes/listadoCompanias.xhtml";
		if (this.vistaActual.equals("VER_USUARIO"))
			return "includes/verUsuario.xhtml";

		return "includes/inicio.xhtml"; // por defecto
	}

	public String getVistaActual() {
		return vistaActual;
	}

	public void prepararNuevoUsuario() {
		this.nuevoEmpleado = new Empleado();
		this.listaCompanias = companiaService.listarTodas();
		this.listaDepartamentosFiltrados = null;
		this.vistaActual = "FORM_USUARIO";
	}

	public void prepararEditarUsuario(Usuario u) {
		this.nuevoEmpleado = (Empleado) u;
		this.vistaActual = "FORM_USUARIO";
		this.listaCompanias = companiaService.listarTodas();
		actualizarDepartamentosFormulario(); // Para que el combo de depto no salga vacío al editar

		this.vistaActual = "FORM_USUARIO";
	}

	public void prepararNuevaCompania() {
		this.companiaSeleccionada = new Compania();
		this.vistaActual = "FORM_COMPANIA";
	}

	public void prepararEditarCompania(Compania c) {

		this.companiaSeleccionada = new Compania();

		this.companiaSeleccionada.setId(c.getId());
		this.companiaSeleccionada.setNombre(c.getNombre());
		this.companiaSeleccionada.setCif(c.getCif());
		this.companiaSeleccionada.setEstado(c.getEstado());

		this.vistaActual = "FORM_COMPANIA";
	}

	public void prepararNuevoDepartamento(Compania comp) {
		this.deptoSeleccionado = new Departamento();
		this.deptoSeleccionado.setId(new DepartamentoId());
		if (comp != null) {
			this.deptoSeleccionado.setCompania(comp);
			this.deptoSeleccionado.getId().setCompania(comp.getId());
		}
		this.editarDepartamento = false;
		this.vistaActual = "FORM_DEPTO";
	}

	public void prepararEditarDepto(Departamento d) {
		this.deptoSeleccionado = d;
		this.editarDepartamento = true;
		this.vistaActual = "FORM_DEPTO";
	}

	public void eliminarCompania(Compania compania) {
		try {
			companiaService.bajaCompania(compania.getId());
			cargarDatos();

			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Éxito", "Compañía dada de baja"));

		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage("Error", e.getMessage()));
		}
	}

	public void limpiarFiltros() {
		this.listaUsuariosFiltrados = null;
		filtroNombre = null;
		filtroCif = null;
		filtroEstado = null;

		listaCompanias = companiaService.listarTodoConDeptos();
	}

	public void prepararVisualizarUsuario(Usuario u) {
		if (u instanceof Empleado) {
			Empleado empleadoActual = (Empleado) u;
			this.empleadoSeleccionado = empleadoActual;
			System.out.println("Nombre: " + empleadoActual.getNombre());
		} else {
			this.empleadoSeleccionado = new Empleado();

		}

		this.vistaActual = "VER_USUARIO";

	}

//método de filtrado para empleado
	@SuppressWarnings("unchecked")
	public void buscarConFiltros(String nombre, String apellidos, String dni, Estado estado, Compania compania,
			Departamento departamento) {
		this.listaEmpleados = (List<Empleado>) (List<?>) empleadoService.buscarConFiltros(nombre, apellidos, dni,
				estado, compania, departamento);
		this.listaUsuariosFiltrados = null;
	}

//método de filtrado para compania
	public void buscar(String nombre, String Cif, Estado estado) {
		this.listaCompanias = companiaService.buscar(nombre, Cif, estado);
	}

//método de filtrado para departamento
	public void buscarD(String nombre, Estado estado) {
		this.listaDepartamentos = departamentoService.buscarD(nombre, estado);
	}

// método para actualizar los departamentos cuando se selecciona la compañia
	public void actualizarDepartamentosFormulario() {
		if (this.companiaSeleccionada != null && this.companiaSeleccionada.getId() != null) {
			this.listaDepartamentosFiltrados = departamentoService.buscarPorCompania(this.companiaSeleccionada);
		} else {
			this.listaDepartamentosFiltrados = new java.util.ArrayList<>();
		}
	}

//obtenemos la lista de estados para el desplegable de la vista
	public Estado[] getEstados() {
		return Estado.values();
	}

}
