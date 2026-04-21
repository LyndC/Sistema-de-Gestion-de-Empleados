package org.proyectouno.usersystem.config;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.faces.webapp.FacesServlet;

@Configuration
public class FacesServletConfig {
	@Bean
	public ServletRegistrationBean<FacesServlet> facesServletRegistration(){
		FacesServlet servlet = new FacesServlet();
		ServletRegistrationBean<FacesServlet> registration = new ServletRegistrationBean<>(servlet, "*.xhtml", "*.jsf");
		registration.setName("Faces Servlet");
		registration.setLoadOnStartup(1);
		return registration;
				
		
	}

}
