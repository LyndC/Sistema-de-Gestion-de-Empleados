package org.proyectouno.usersystem.util;

import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import jakarta.inject.Named;
import java.util.Map;

@Named("entityConverter") 
public class EntityConverter implements Converter<Object> {

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) return "";
        
       
        String id = String.valueOf(value.hashCode());
        getAttributes(component).put(id, value);
        return id;
    }

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isEmpty()) return null;
        
     
        return getAttributes(component).get(value);
    }

    private Map<String, Object> getAttributes(UIComponent component) {
        return component.getAttributes();
    }
}