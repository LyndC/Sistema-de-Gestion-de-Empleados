package org.proyectouno.usersystem.util;

import java.io.IOException;

import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;

public class UtilDescarga {

	public static void descargarExcel(byte[] bytes, String nombreArchivo) throws IOException {

		FacesContext fc = FacesContext.getCurrentInstance();
		ExternalContext ec = fc.getExternalContext();

		ec.responseReset();

		ec.setResponseContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

		ec.setResponseContentLength(bytes.length);

		ec.setResponseHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");

		ec.getResponseOutputStream().write(bytes);

		fc.responseComplete();
	}
}