package org.proyectouno.usersystem.bean;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.entity.Departamento_;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.enums.OperadorRelacional;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.DepartamentoFilter;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;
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
import lombok.extern.slf4j.Slf4j;

@Named
@ViewScoped
@Getter
@Setter
@RequiredArgsConstructor
@Slf4j
public class DepartamentoBean implements Serializable {

	private static final long serialVersionUID = 1L;
	private final DepartamentoService departamentoService;
	private final CompaniaService companiaService;
	private final AdminBean adminBean;
	private final UtilBean utilBean;
	private DepartamentoFilter filtro = new DepartamentoFilter();

	private List<DepartamentoDTO> listaDepartamentos;
	private List<CompaniaDTO> listaCompanias;
	private List<ConditionFilter> filtros = new ArrayList<>();

	private DepartamentoDTO departamentoSeleccionado;
	private CompaniaDTO companiaSeleccionada;

	private Long idCompaniaActual;
	private boolean editarDepartamento;

	@PostConstruct
	public void init() {
		this.cargarDatos();
		departamentoSeleccionado = new DepartamentoDTO();
		this.departamentosFiltrados = new ArrayList<>();
	}

	public void cargarDatos() {
		this.listaDepartamentos = departamentoService.listarTodos();
		this.listaCompanias = companiaService.listarActivas();
	}

	public void guardarDepartamento() {

		try {
			departamentoSeleccionado.setCompania(companiaSeleccionada);
			if (departamentoSeleccionado.getId() == null) {
				departamentoService.guardarDTO(departamentoSeleccionado);
			} else {
				departamentoService.actualizar(departamentoSeleccionado.getId(), departamentoSeleccionado);
			}

			this.departamentosFiltrados = departamentoService.listarPorCompania(companiaSeleccionada.getId());
			adminBean.cargarDatos();

			departamentoSeleccionado = new DepartamentoDTO();
			utilBean.addInfo("Éxito", "Departamento guardado correctamente");
			this.adminBean.cambiarVista("LISTA_DEPTOS");
		} catch (BusinessException e) {
			utilBean.addError("Error", e.getMessage());
		}
	}

	public void prepararNuevoDepartamento(Long companiaId) {
		this.departamentoSeleccionado = new DepartamentoDTO();
		this.departamentoSeleccionado.setCompania(companiaSeleccionada);
		this.departamentoSeleccionado.setEstado(EstadoDepartamento.ACTIVO);
		this.editarDepartamento = false;

		if (companiaId != null) {
			this.companiaSeleccionada = companiaService.buscarPorId(companiaId);
		}
	}

	public void prepararEditarDepartamento(DepartamentoDTO dto) {
		this.departamentoSeleccionado = dto;
		this.editarDepartamento = true;
	}
	
	public void buscar() {
	    if (this.companiaSeleccionada != null) {
	        filtros.removeIf(f -> f.getField().equals("compania.id"));
	        filtros.add(new ConditionFilter("compania.id", companiaSeleccionada.getId(), OperadorRelacional.IGUAL));
	    }
	    log.info("companiaSeleccionada: {}", companiaSeleccionada);
	    log.info("filtros: {}", filtros.size());
	    this.departamentosFiltrados = departamentoService.buscarConFiltros(filtros);
	    log.info("resultados: {}", departamentosFiltrados.size());
	}

	public void agregarFiltro() {
		if (filtro.getNombre() != null && !filtro.getNombre().isBlank()) {
			filtros.add(new ConditionFilter(Departamento_.NOMBRE, filtro.getNombre(), OperadorRelacional.CONTIENE));
		}
		if(filtro.getEstado() != null) {
			filtros.add(new ConditionFilter(Departamento_.ESTADO, filtro.getEstado(), OperadorRelacional.IGUAL));
		}
		if (filtro.getCompaniaId() != null) {
	        filtros.add(new ConditionFilter("compania.id", filtro.getCompaniaId(), OperadorRelacional.IGUAL));
	    }
		log.info("filtros despues: {}", filtros.size());
	    this.departamentosFiltrados = departamentoService.buscarConFiltros(filtros);
	    log.info("resultados: {}", departamentosFiltrados.size());
	    buscar();
	}

	private List<DepartamentoDTO> departamentosFiltrados;

	public void listarPorCompania(CompaniaDTO comp) {

		this.departamentosFiltrados = departamentoService.listarPorCompania(comp.getId());
		this.companiaSeleccionada = comp;
	}

	public void limpiarFiltros() {
		filtros.clear();
		filtro = new DepartamentoFilter();
		buscar();
	}
	
	public void eliminarFiltro(ConditionFilter filtro) {
	    filtros.remove(filtro);
	    buscar();
	}

	public void cambiarEstadoDepartamento(DepartamentoDTO dto) {
		try {
			departamentoService.actualizar(dto.getId(), dto);
			cargarDatos();
		} catch (BusinessException e) {
			utilBean.addWarn("Error", e.getMessage());
		}
	}

	public EstadoDepartamento[] getEstados() {
		return EstadoDepartamento.values();
	}

	public void exportarExcel() {

		try {
			byte[] bytes = UtilExcel.generarInformeDepartamentos(this.departamentosFiltrados);
			UtilDescarga.descargarExcel(bytes, "informe_departamentos.xlsx");
		} catch (BusinessException e) {
			utilBean.addError("Error al exportar el Excel", e.getMessage());
		} catch (IOException e) {
			utilBean.addError("Error", "Error al escribir el archivo");
		}
	}
}
