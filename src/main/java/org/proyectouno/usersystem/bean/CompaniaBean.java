package org.proyectouno.usersystem.bean;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.entity.Compania_;
import org.proyectouno.usersystem.enums.EstadoCompania;
import org.proyectouno.usersystem.enums.OperadorRelacional;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.CompaniaFilter;
import org.proyectouno.usersystem.service.CompaniaService;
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
public class CompaniaBean implements Serializable {

	private static final long serialVersionUID = 1L;

	private final CompaniaService companiaService;
	private final UtilBean utilBean;
	private final AdminBean adminBean;
	private CompaniaFilter filtro = new CompaniaFilter();
	private List<CompaniaDTO> listaCompanias;

	private CompaniaDTO companiaSeleccionada;
	private CompaniaDTO companiaADarDeBaja;

	private boolean editarC;
	
	private List<ConditionFilter> filtros = new ArrayList<>();

	@PostConstruct
	public void init() {
		cargarDatos();
		companiaSeleccionada = new CompaniaDTO();
	}

	public void cargarDatos() {
		this.listaCompanias = companiaService.listarActivas();
	}

	public void registrarNuevaCompania() {
		try {
			boolean editando = companiaSeleccionada.getId() != null;

			if (editando) {
				companiaService.actualizar(companiaSeleccionada.getId(), companiaSeleccionada);
			} else {
				companiaService.guardarDTO(companiaSeleccionada);
			}

			cargarDatos();
			companiaSeleccionada = new CompaniaDTO();

			utilBean.addInfo("Éxito",
					editando ? "Compañía actualizada correctamente" : "Compañía registrada correctamente");
			this.adminBean.cambiarVista("LISTA_COMPANIAS");

		} catch (BusinessException e) {
			utilBean.addWarn("Error de validación", e.getMessage());
		} catch (Exception e) {
			utilBean.addWarn("Error", e.getMessage());
		}
	}

	public void cambiarEstadoCompania(CompaniaDTO dto) {
		try {
			companiaService.actualizar(dto.getId(), dto);
			cargarDatos();
		} catch (BusinessException e) {
			utilBean.addWarn("Error", e.getMessage());
		}
	}

	public EstadoCompania[] getEstados() {
		return EstadoCompania.values();
	}

	public void prepararNuevaCompania() {
		this.companiaSeleccionada = new CompaniaDTO();
		this.companiaSeleccionada.setEstado(EstadoCompania.ACTIVA);
		this.editarC = false;
	}

	public void prepararEditarCompania(CompaniaDTO dto) {
		this.companiaSeleccionada = dto;
		this.editarC = true;
	}

	public void prepararBaja(CompaniaDTO dto) {
		this.companiaADarDeBaja = dto;
	}

	public void dardeBaja(CompaniaDTO dto) {
		try {
			companiaService.eliminar(dto.getId());
			cargarDatos();
			companiaADarDeBaja = null;
			utilBean.addInfo("Éxito", "Compañía dada de baja correctamente.");
		} catch (BusinessException e) {
			utilBean.addError("Error", "Operación no completada");
		}
	}

	public void exportarExcel() {
		try {
			byte[] bytes = UtilExcel.generarInformeCompanias(this.listaCompanias);

			UtilDescarga.descargarExcel(bytes, "informe_companias.xlsx");
		} catch (BusinessException e) {
			utilBean.addError("Error al exportar el Excel", e.getMessage());
		} catch (IOException e) {
			utilBean.addError("Error", "Error al escribir el archivo");
		}
	}

	public void agregarFiltro() {
		if (filtro.getNombre() != null && !filtro.getNombre().isBlank()) {
			filtros.add(new ConditionFilter(Compania_.NOMBRE, this.filtro.getNombre(), OperadorRelacional.CONTIENE));
		}

		if (filtro.getCif() != null && !filtro.getCif().isBlank()) {
			filtros.add(new ConditionFilter(Compania_.CIF, this.filtro.getCif(), OperadorRelacional.CONTIENE));
		}

		if (filtro.getEstado() != null) {
			filtros.add(new ConditionFilter(Compania_.ESTADO, this.filtro.getEstado(), OperadorRelacional.IGUAL));
		}

		buscar();
	}

	public void eliminarFiltro(ConditionFilter filtro) {
		filtros.remove(filtro);
		buscar();
	}

	public void buscar() {
		this.listaCompanias = companiaService.buscarConFiltrosGenericos(filtros);
	}

	public void limpiarFiltros() {
		filtros.clear();
		filtro = new CompaniaFilter();
		buscar();
	}

	public OperadorRelacional[] getOperadores() {
		return OperadorRelacional.values();
	}

	public String[] getCampos() {
		return new String[] { "nombre", "cif", "estado" };
	}

}