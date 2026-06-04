package org.proyectouno.usersystem.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.dto.DepartamentoDTO;
import org.proyectouno.usersystem.dto.EmpleadoDTO;



public class UtilImportExcel {

	private static final DataFormatter formatter = new DataFormatter();

	public static List<EmpleadoDTO> leerExcel(InputStream inputStream) throws IOException {
		List<EmpleadoDTO> empleados = new ArrayList<>();

		try (Workbook workbook = new XSSFWorkbook(inputStream)) {
			Sheet sheet = workbook.getSheetAt(0);

			for (Row fila : sheet) {
				if (fila.getRowNum() == 0) continue;
				if (isRowEmpty(fila)) continue;

				EmpleadoDTO dto = new EmpleadoDTO();
				dto.setUsername(getCellValue(fila, 0));
				dto.setPassword(getCellValue(fila, 1));
				dto.setNombre(getCellValue(fila, 2));
				dto.setApellidos(getCellValue(fila, 3));
				dto.setDni(getCellValue(fila, 4));
				dto.setEmail(getCellValue(fila, 5));
				dto.setTelefono(getCellValue(fila, 6));
				dto.setSalario(getCellDouble(fila, 7));

				DepartamentoDTO dpto = new DepartamentoDTO();
				dpto.setNombre(getCellValue(fila, 8));
				dto.setDepartamento(dpto);

				CompaniaDTO compania = new CompaniaDTO();
				compania.setNombre(getCellValue(fila, 9));
				dto.setCompania(compania);

				empleados.add(dto);
			}
		}
		return empleados;
	}

	
	private static boolean isRowEmpty(Row fila) {
		if (fila == null) return true;

	    for (int i = 0; i < 10; i++) { 
	        Cell cell = fila.getCell(i, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
	        if (cell != null && !formatter.formatCellValue(cell).trim().isEmpty()) {
	            return false;
	        }
	    }
	    return true;
	}


	private static String getCellValue(Row fila, int col) {
		Cell cell = fila.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
		if (cell == null) return null;
		String valor =formatter.formatCellValue(cell).trim();
		return valor.isEmpty() ? null : valor;
		
	}

	private static Double getCellDouble(Row fila, int col) {
		Cell cell = fila.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
		if (cell == null)
			return null;
		return cell.getCellType() == CellType.NUMERIC ? cell.getNumericCellValue() : null;
	}

	private static Long getCellLong(Row fila, int col) {
		Cell cell = fila.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
		if (cell == null)
			return null;
		return cell.getCellType() == CellType.NUMERIC ? (long) cell.getNumericCellValue() : null;
	}
}
