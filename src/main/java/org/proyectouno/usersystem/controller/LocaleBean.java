package org.proyectouno.usersystem.controller;

import java.io.Serializable;
import java.util.Locale;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;

@Named
@SessionScoped
public class LocaleBean implements Serializable {
    private static final long serialVersionUID = 1L;

    @Getter
    private Locale locale;

    @PostConstruct
    public void init() {
        locale = Locale.forLanguageTag("es"); // Idioma por defecto
    }

    public void setLanguage(String language) {
        locale = Locale.forLanguageTag(language);
        FacesContext.getCurrentInstance().getViewRoot().setLocale(locale);
    }
}
