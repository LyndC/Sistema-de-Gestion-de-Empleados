package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Rol;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;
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

	private final UsuarioService usuarioService;
	private final DepartamentoService departamentoService;
	private final CompaniaService companiaService;

	private List<Usuario> listaUsuarios;
	private List<Departamento> listaDepartamentos;
	private List<Compania> listaCompanias;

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
	}

	public void cargarDatos() {
		this.listaUsuarios = usuarioService.listarTodos();
		this.listaDepartamentos = departamentoService.listarTodos();
		this.listaCompanias = companiaService.listarTodas();
	}

	public void registrarNuevoEmpleado() { // para registrar usaremos empleado(rellenará todos los datos)
		try {
			if (nuevoEmpleado.getId() == null) {
			if ("Admin".equalsIgnoreCase(nuevoEmpleado.getUsername())) {
				nuevoEmpleado.setRol(Rol.ADMIN);
			} else {
				nuevoEmpleado.setRol(Rol.USER);
			}
			}
			usuarioService.registrarNuevoEmpleado(nuevoEmpleado);
			cargarDatos();
			nuevoEmpleado = new Empleado(); // limpia formulario para el siguiente registro

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Usuario registrado correctamente"));

		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
					"No se pudo guardar el usuario: " + e.getLocalizedMessage()));

		}
	}

	public void registrarNuevaCompania() {
		try {
			companiaService.guardar(companiaSeleccionada);
			companiaSeleccionada = new Compania();
			cargarDatos();

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Compania registrada correctamente"));

		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error",
					"No se pudo registrar la Compañia: " + e.getLocalizedMessage()));
		}
	}

	public void registrarNuevoDepartamento() {
		try {
			departamentoService.guardar(deptoSeleccionado);
			deptoSeleccionado = new Departamento();
			cargarDatos();

			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Departamento creado correctamente"));
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error", "No se pudo crear el Departamento"));
		}
	}

	public void cambiarEstado(Usuario usuario) {
		if ("Admin".equalsIgnoreCase(usuario.getUsername())) {
			usuario.setActivo(true); 
	        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN, "Acción denegada", "El administrador no puede ser desactivado."));
	        return;
		}
		try {
			usuarioService.registrarNuevoEmpleado((Empleado) usuario);

			String mensaje = usuario.isActivo() ? "Usuario Activado" : "Usuario Desactivado";
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", mensaje));
			cargarDatos();
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cambiar el estado"));
		}
	}
	

	public void cambiarEstadoCompania(Compania compania) {
		companiaService.guardar(compania);
		cargarDatos();
	}

	public void cambiarEstadoDepartamento(Departamento departamento) {
		departamentoService.guardar(departamento);
		cargarDatos();
	}
}
