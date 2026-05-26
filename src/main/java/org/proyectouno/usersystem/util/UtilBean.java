package org.proyectouno.usersystem.util;

import org.springframework.stereotype.Component;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;

@Component
public class UtilBean {

    public void addInfo(String resumen, String detalle) {
        addMensaje(FacesMessage.SEVERITY_INFO, resumen, detalle);
    }

    public void addWarn(String resumen, String detalle) {
        addMensaje(FacesMessage.SEVERITY_WARN, resumen, detalle);
    }

    public void addError(String resumen, String detalle) {
        addMensaje(FacesMessage.SEVERITY_ERROR, resumen, detalle);
    }

    private void addMensaje(FacesMessage.Severity severity, String resumen, String detalle) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, resumen, detalle));
    }
}