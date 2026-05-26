package org.proyectouno.usersystem.bean;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;

import org.primefaces.PrimeFaces;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.DepartamentoFilter;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;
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
public class DepartamentoBean implements Serializable {

	private static final long serialVersionUID = 1L;
	private final DepartamentoService departamentoService;
	private final CompaniaService companiaService;
	private final AdminBean adminBean;
	private final UtilBean utilBean;
	private DepartamentoFilter filtro = new DepartamentoFilter();

	private List<DepartamentoDTO> listaDepartamentos;
	private List<CompaniaDTO> listaCompanias;

	private DepartamentoDTO departamentoSeleccionado;
	private CompaniaDTO companiaSeleccionada;

	private Long idCompaniaActual;
	private boolean editarDepartamento;

	@PostConstruct
	public void init() {
		this.cargarDatos();
		departamentoSeleccionado = new DepartamentoDTO();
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
		if (this.companiaSeleccionada == null) {
			return;
		}
		filtro.setCompaniaId(this.companiaSeleccionada.getId());
		this.departamentosFiltrados = departamentoService.buscar(filtro);
	}

	private List<DepartamentoDTO> departamentosFiltrados;

	public void listarPorCompania(CompaniaDTO comp) {

		this.departamentosFiltrados = departamentoService.listarPorCompania(comp.getId());
		this.companiaSeleccionada = comp;
	}

	public void limpiarFiltros() {

		this.filtro = new DepartamentoFilter();

		if (this.companiaSeleccionada != null) {
			this.listarPorCompania(this.companiaSeleccionada);
		}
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
