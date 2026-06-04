package org.proyectouno.usersystem.bean;

import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Empleado_;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.enums.OperadorRelacional;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.EmpleadoFilter;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;
import org.proyectouno.usersystem.service.EmpleadoService;
import org.proyectouno.usersystem.specification.ConditionFilter;
import org.proyectouno.usersystem.util.UtilBean;
import org.proyectouno.usersystem.util.UtilDescarga;
import org.proyectouno.usersystem.util.UtilExcel;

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
public class EmpleadoBean implements Serializable {

	private static final long serialVersionUID = 1L;
	private final EmpleadoService empleadoService;
	private final CompaniaService companiaService;
	private final DepartamentoService departamentoService;
	private final AdminBean adminBean;
	private final EmpleadoRepository empleadoRepository;
	private final UtilBean utilBean;
	private EmpleadoFilter filtro = new EmpleadoFilter();
	private List<ConditionFilter> filtros = new ArrayList<>();
	private List<EmpleadoDTO> listaEmpleados;
	private List<CompaniaDTO> listaCompanias;
	private List<DepartamentoDTO> listaDepartamentosFormulario;
	private List<DepartamentoDTO> listaDepartamentosFiltro;
	private List<EmpleadoDTO> listaEmpleadosPorDepto;

	// atributos formulario
	private EmpleadoDTO nuevoEmpleado;
	private EmpleadoDTO empleadoSeleccionado; // sólo para leer datos
	private boolean editarEmpleado;

	private Long companiaIdFormulario;
	private DepartamentoDTO departamentoSeleccionado;

	private String vistaActual = "LISTADO";

	@PostConstruct
	public void init() {
		this.cargarDatos();
	}

	public void cargarDatos() {
		this.listaEmpleados = empleadoService.buscarConFiltros(filtros);
		this.listaCompanias = companiaService.listarActivas();

	}

	// método para crear nuevo empleado o editar empleado
	public void guardarEmpleado() {
		try {
			if (companiaIdFormulario != null) {
				CompaniaDTO companiaSeleccionada = companiaService.buscarPorId(companiaIdFormulario);
				nuevoEmpleado.setCompania(companiaSeleccionada);
			}
			if (nuevoEmpleado.getId() == null) {
				empleadoService.guardarDTO(nuevoEmpleado);
			}

			else {
				empleadoService.actualizar(nuevoEmpleado.getId(), nuevoEmpleado);
			}
			this.empleadoRepository.flush();// forzamos a guardar los cambios en la BD inmediat.

			this.cargarDatos();
			this.limpiarFormulario();

			utilBean.addInfo("Éxito", "Empleado guardado correctamente.");
			this.adminBean.cambiarVista("LISTADO");

		} catch (BusinessException e) {
			utilBean.addError("Error", "No se pudo guardar el empleado: " + e.getLocalizedMessage());
		} catch (Exception e) {
			utilBean.addError("Error de Base de Datos",
					"El teléfono o usuario ya se encuentra registrado en el sistema.");
		}
		System.out.println("ENTRA EN GUARDAR EMPLEADO");

	}

	public void cambiarEstado(EmpleadoDTO empleado, EstadoUsuario nuevoEstado) {
		if ("Admin".equalsIgnoreCase(empleado.getUsername())) {
			empleado.setEstado(EstadoUsuario.ACTIVO);
			utilBean.addError("Acción denegada", "El administrador no puede ser desactivado.");
			return;
		}
		empleado.setEstado(nuevoEstado);
		try {
			empleadoService.actualizar(empleado.getId(), empleado);
			utilBean.addInfo("Éxito", "El empleado ahora está: " + nuevoEstado.name());
			this.cargarDatos();
		} catch (BusinessException e) {
			utilBean.addError("Error", "No se pudo cambiar el estado.");
		}
	}

	// baja lógica
	public void darDeBaja(EmpleadoDTO empleado) {
		if ("Admin".equalsIgnoreCase(empleado.getUsername())) {
			utilBean.addError("Acción Denegada", "El Administrador no puede darse de baja");
			return;
		}
		try {
			empleado.setFechaBaja(LocalDateTime.now());
			empleado.setEstado(EstadoUsuario.INACTIVO);
			empleadoService.actualizar(empleado.getId(), empleado);
			this.cargarDatos();
			utilBean.addInfo("Éxito", "Empleado dado de baja.");
		} catch (BusinessException e) {
			utilBean.addError("Error", "No se pudo dar de baja al empleado: " + e.getLocalizedMessage());
		}
	}

	public void prepararNuevoEmpleado() {
		this.nuevoEmpleado = new EmpleadoDTO();
		this.companiaIdFormulario = null;// estado inicial para poder seleccionar compania
		this.listaDepartamentosFormulario = new ArrayList<>();
		this.editarEmpleado = false;
		this.listaCompanias = companiaService.listarActivas();
		this.adminBean.cambiarVista("FORM_EMPLEADO");
	}

	public void prepararEditarEmpleado(EmpleadoDTO empleado) {
		this.nuevoEmpleado = empleado;
		this.editarEmpleado = true;
		this.listaCompanias = companiaService.listarActivas();
		this.companiaIdFormulario = empleado.getCompania().getId();
		actualizarDepartamentosFormulario();
		this.adminBean.cambiarVista("FORM_EMPLEADO");
		System.out.println("editando empleado");

	}

	public void prepararVisualizarEmpleado(EmpleadoDTO empleado) {
		this.empleadoSeleccionado = empleado;
		this.adminBean.cambiarVista("VER_EMPLEADO");
		System.out.println("Visualizando empleado");

	}

	public void agregarFiltro() {
		this.filtros = new ArrayList<>();
		if (filtro.getNombre() != null && !filtro.getNombre().isBlank()) {
			filtros.add(new ConditionFilter(Empleado_.NOMBRE, this.filtro.getNombre(), OperadorRelacional.CONTIENE));
		}
		if (filtro.getApellidos() != null && !filtro.getApellidos().isBlank()) {
			filtros.add(
					new ConditionFilter(Empleado_.APELLIDOS, this.filtro.getApellidos(), OperadorRelacional.CONTIENE));
		}
		if (filtro.getDni() != null && !filtro.getDni().isBlank()) {
			filtros.add(new ConditionFilter(Empleado_.DNI, this.filtro.getDni(), OperadorRelacional.CONTIENE));
		}
		if (filtro.getEstado() != null) {
			filtros.add(new ConditionFilter(Empleado_.ESTADO, this.filtro.getEstado(), OperadorRelacional.IGUAL));
		}
		if (filtro.getCompaniaId() != null) {
			filtros.add(new ConditionFilter("departamento.compania.id", this.filtro.getCompaniaId(),
					OperadorRelacional.IGUAL));
		}
		if (filtro.getDeptoId() != null) {
			filtros.add(new ConditionFilter("departamento.id", this.filtro.getDeptoId(),
					OperadorRelacional.MAYOR_IGUAL_QUE));
		}
		if (filtro.getFechaDesde() != null) {
			filtros.add(new ConditionFilter(Empleado_.FECHA_ALTA, this.filtro.getFechaDesde(),
					OperadorRelacional.MAYOR_IGUAL_QUE));
		}
		if (filtro.getFechaHasta() != null) {
			filtros.add(new ConditionFilter(Empleado_.FECHA_BAJA, this.filtro.getFechaHasta(),
					OperadorRelacional.MENOR_IGUAL_QUE));
		}

		this.buscar();
	}

	public void buscar() {
		this.listaEmpleados = empleadoService.buscarConFiltros(this.filtros);
	}

	// para filtrar
	public void actualizarDepartamentosFiltro() {
		this.filtro.setDeptoId(null);
		if (filtro.getCompaniaId() != null) {
			this.listaDepartamentosFiltro = departamentoService.listarPorCompania(this.filtro.getCompaniaId());
		} else {
			this.listaDepartamentosFiltro = new ArrayList<>();
		}
	}

	public void eliminarFiltro(ConditionFilter filtro) {
		filtros.remove(filtro);
		buscar();
	}

	public void limpiarFiltros() {
		filtros.clear();
		this.filtro = new EmpleadoFilter();
		listaDepartamentosFiltro = new ArrayList<>();
		buscar();
	}

	// metodo actualizar deptos, al seleccionar compañia
	public void actualizarDepartamentosFormulario() {
		if (!this.editarEmpleado) {
			this.nuevoEmpleado.setDepartamento(new DepartamentoDTO());
		}
		if (companiaIdFormulario != null) {
			this.listaDepartamentosFormulario = departamentoService.listarPorCompania(companiaIdFormulario);
		} else {
			this.listaDepartamentosFormulario = new ArrayList<>();
		}
	}

	public void verEmpleadosDeDepto(DepartamentoDTO depto) {
		this.departamentoSeleccionado = depto;
		this.listaEmpleadosPorDepto = empleadoService.listarPorDepartamento(depto.getId());
		System.out.println(" dEPTO iD" + depto.getId());
		System.out.println("Depto Nombre: " + depto.getNombre());
		System.out.println("Empleados por Depto: " + listaEmpleadosPorDepto.size());
		listaEmpleadosPorDepto.forEach(e -> System.out.println("  -> " + e.getNombre()));
		adminBean.cambiarVista("LISTA_EMPLEADOS_DEPTO");
	}

	public EstadoUsuario[] getEstados() {
		return EstadoUsuario.values();
	}

	private void limpiarFormulario() {
		this.nuevoEmpleado = new EmpleadoDTO();
		this.companiaIdFormulario = null;
		this.listaDepartamentosFormulario = new ArrayList<>();
	}

	public void ejecutarBajaManual() {
		try {
			int total = empleadoService.darBajaEmpleadosActivos();
			utilBean.addInfo("Éxito", "Se dieron de baja: " + total + " empleados.");
			this.cargarDatos();
		} catch (BusinessException e) {
			utilBean.addError("Error", "No se pudo procesar la baja.");
		}
	}

	public void exportarExcel() {
		try {
			byte[] bytes = UtilExcel.generarInformeEmpleados(this.listaEmpleados);
			UtilDescarga.descargarExcel(bytes, "informe_empleados.xlsx");
		} catch (BusinessException e) {
			utilBean.addError("Error al exportar el Excel", e.getMessage());
		} catch (IOException e) {
			utilBean.addError("Error", "Error al escribir el archivo");
		}
	}
	//método para recibir el excel
	public void importarExcelMasivo(FileUploadEvent archivoImportado) {
		try {
			UploadedFile file = archivoImportado.getFile();

			List<String> errores = empleadoService.procesarImportacionMasiva(file.getInputStream());
			
			this.cargarDatos();

			if (errores.isEmpty()) {
				utilBean.addInfo("Éxito", "Todos los empleados fueron importados correctactamente.");
			} else {
				 utilBean.addWarn("Importación parcial", "Algunos empleados no se importaron: " + String.join(" | ", errores));
			}
		} catch (IOException e) {
			utilBean.addError("Error", "No se pudo leer el archivo cargado.");
		} catch (Exception e) {
			utilBean.addError("Error fatal", e.getMessage());
		}
	}

}