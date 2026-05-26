package org.proyectouno.usersystem.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.BiConsumer;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.exception.BusinessException;

public class UtilExcel {

	private static <T> byte[] generarExcel(String nombreHoja, String[] cabeceras, List<T> datos,
			BiConsumer<Row, T> rowMapper) throws BusinessException {

		try (XSSFWorkbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			XSSFSheet sheet = wb.createSheet(nombreHoja);

			Row cabecera = sheet.createRow(0);

			for (int i = 0; i < cabeceras.length; i++) {
				cabecera.createCell(i).setCellValue(cabeceras[i]);
			}

			int numFila = 1;

			for (T item : datos) {
				Row fila = sheet.createRow(numFila++);
				rowMapper.accept(fila, item);
			}

			// AutoSize
			for (int i = 0; i < cabeceras.length; i++) {
				sheet.autoSizeColumn(i);
			}

			wb.write(out);

			return out.toByteArray();

		} catch (IOException e) {
			throw new BusinessException("Error al generar Excel: " + e.getMessage());
		}
	}

	public static byte[] generarInformeEmpleados(List<EmpleadoDTO> empleados) throws BusinessException {

		String[] cabeceras = { "Nombre", "Apellidos", "DNI", "Estado", "Compañía", "Departamento", "Fecha Alta",
				"Fecha Baja" };

		return generarExcel("Empleados", cabeceras, empleados, (fila, e) -> {
			fila.createCell(0).setCellValue(e.getNombre());
			fila.createCell(1).setCellValue(e.getApellidos());
			fila.createCell(2).setCellValue(e.getDni());
			fila.createCell(3).setCellValue(e.getEstado().name());
			fila.createCell(4).setCellValue(e.getDepartamento().getCompania().getNombre());
			fila.createCell(5).setCellValue(e.getDepartamento().getNombre());
			fila.createCell(6).setCellValue(e.getFechaAlta() != null ? e.getFechaAlta().format(FORMATO_FECHA) : "");

			fila.createCell(7).setCellValue(e.getFechaBaja() != null ? e.getFechaBaja().format(FORMATO_FECHA) : "");
		});
	}

	public static byte[] generarInformeCompanias(List<CompaniaDTO> companias) throws BusinessException {

		String[] cabeceras = { "Nombre", "CIF", "Estado", "Nº Departamentos", "Fecha Registro" };

		return generarExcel("Compañías", cabeceras, companias, (fila, c) -> {
			fila.createCell(0).setCellValue(c.getNombre());
			fila.createCell(1).setCellValue(c.getCif());
			fila.createCell(2).setCellValue(c.getEstado().name());
			fila.createCell(3).setCellValue(c.getTotalDeptos());

			fila.createCell(4).setCellValue(c.getFechaRegistro() != null ? c.getFechaRegistro().toString() : "");
		});
	}

	public static byte[] generarInformeDepartamentos(List<DepartamentoDTO> departamentos) throws BusinessException {

		String[] cabeceras = { "Compañía", "Departamento", "Estado", "Nº Empleados" };

		return generarExcel("Departamentos", cabeceras, departamentos, (fila, d) -> {
			fila.createCell(0).setCellValue(d.getCompania().getNombre());

			fila.createCell(1).setCellValue(d.getNombre());

			fila.createCell(2).setCellValue(d.getEstado().name());

			fila.createCell(3).setCellValue(d.getTotalEmpleados());
		});
	}

	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
}
