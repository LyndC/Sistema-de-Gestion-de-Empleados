package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.enums.Rol;
import org.proyectouno.usersystem.exception.BusinessException;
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

   	private static final long serialVersionUID = 1L;
	//usamos todos los services
    private final UsuarioService usuarioService;
    private final DepartamentoService departamentoService;
    private final CompaniaService companiaService;
    private final EmpleadoService empleadoService;
    private final NominaService nominaService;

   //estadísticas
    private long totalDepartamentos;
    private long totalEmpleados;
    private long totalCompanias;

    private String vistaActual = "INICIO";

    @PostConstruct
    public void init() {
        try {
           this.cargarDatos();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cargarDatos() {
        this.totalEmpleados = empleadoService.listarTodos().size();
        this.totalDepartamentos = departamentoService.listarTodos().size();
        this.totalCompanias = companiaService.listarActivas().size() ;
    }

    public String getRutaCompleta() {
        if (vistaActual == null) {
            return "includes/inicio.xhtml";
        }

        switch (vistaActual) {
            case "FORM_COMPANIA":
                return "includes/formCompania.xhtml";
            case "FORM_DEPTO":
                return "includes/formDepto.xhtml";
            case "FORM_EMPLEADO":
                return "includes/formEmp.xhtml";
            case "LISTADO":
                return "includes/listado.xhtml";
            case "LISTA_COMPANIAS":
                return "includes/listadoCompanias.xhtml";
            case "VER_EMPLEADO":
                return "includes/verUsuario.xhtml";
            case "LISTA_DEPTOS":
                return "includes/listaDepartamentos.xhtml";
            case "LISTA_EMPLEADOS_DEPTO":
            	return "includes/listaEmpleadosPorDepto.xhtml";
            case "RECUPERAR_CLAVE":
                return "includes/recuperarContrasenia.xhtml";
            default:
                return "includes/inicio.xhtml";
        }
    }

    public void cambiarVista(String vista) {
        this.vistaActual = vista;
        this.cargarDatos();
    }

    public EstadoUsuario[] getEstados() {
        return EstadoUsuario.values();
    }
}