package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.util.List;

import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.dto.NominaDTO;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.service.EmpleadoService;
import org.proyectouno.usersystem.service.NominaService;
import org.proyectouno.usersystem.util.UtilBean;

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
public class NominaBean implements Serializable {

	private static final long serialVersionUID = 1L;
	private final NominaService nominaService;
	private final EmpleadoService empleadoService;
	private final UtilBean utilBean;

	private List<NominaDTO> listaNominas;
	private List<EmpleadoDTO> listaEmpleados;

	private NominaDTO nominaSeleccionada;

	private Long filtroEmpleadoId;
	private Integer filtroMes;
	private Integer filtroAnio;

	@PostConstruct
	public void init() {
		this.cargarDatos();
	}

	public void cargarDatos() {

		this.listaNominas = (filtroEmpleadoId == null) ? nominaService.listarTodos()
				: nominaService.listasNominasByEmpleado(filtroEmpleadoId);
		this.listaEmpleados = empleadoService.listarTodos();
	}

	public void guardarNomina() {
		try {

			nominaService.guardarDTO(nominaSeleccionada);
			this.cargarDatos();

			nominaSeleccionada = new NominaDTO();
			utilBean.addInfo("Éxito", "Nómina guardada correctamente");
		} catch (BusinessException e) {
			utilBean.addError("Error", e.getMessage());
		}
	}

	public void buscar() {
		this.listaNominas = nominaService.buscarConFiltros(filtroEmpleadoId, filtroMes, filtroAnio);
	}

	public void limpiarFiltros() {
		filtroEmpleadoId = null;
		filtroMes = null;
		filtroAnio = null;

		this.cargarDatos();
	}

}