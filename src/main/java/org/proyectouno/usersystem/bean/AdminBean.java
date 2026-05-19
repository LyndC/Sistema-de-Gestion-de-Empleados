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
import org.proyectouno.usersystem.enums.Estado;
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

    //usamos todos los services
    private final UsuarioService usuarioService;
    private final DepartamentoService departamentoService;
    private final CompaniaService companiaService;
    private final EmpleadoService empleadoService;
    private final NominaService nominaService;

    //listas para la vista
    private List<EmpleadoDTO> listaEmpleados;
    private List<DepartamentoDTO> listaDepartamentos;
    private List<CompaniaDTO> listaCompanias;

    // formularios
    private Empleado nuevoEmpleado;
    private Departamento deptoSeleccionado;
    private Compania companiaSeleccionada;

    //estadísticas
    private long totalDepartamentos;
    private long totalEmpleados;
    private long totalCompanias;

    private String vistaActual = "INICIO";

    @PostConstruct
    public void init() {
        try {
            cargarDatos();

            
            nuevoEmpleado = new Empleado();
            deptoSeleccionado = new Departamento();
            companiaSeleccionada = new Compania();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cargarDatos() {
        this.listaEmpleados = empleadoService.listarTodos();
        this.listaDepartamentos = departamentoService.listarTodos();
        this.listaCompanias = companiaService.listarTodos();

        this.totalEmpleados = listaEmpleados != null ? listaEmpleados.size() : 0;
        this.totalDepartamentos = listaDepartamentos != null ? listaDepartamentos.size() : 0;
        this.totalCompanias = listaCompanias != null ? listaCompanias.size() : 0;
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
            default:
                return "includes/inicio.xhtml";
        }
    }

    public void cambiarVista(String vista) {
        this.vistaActual = vista;
        this.cargarDatos();
    }

    public Estado[] getEstados() {
        return Estado.values();
    }
}