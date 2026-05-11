package org.proyectouno.usersystem.bean;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Rol;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.service.CompaniaService;
import org.proyectouno.usersystem.service.DepartamentoService;
import org.proyectouno.usersystem.service.UsuarioService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
@Named
@SessionScoped
@Getter
@Setter
public class UsuarioBean implements Serializable {

	private final UsuarioService usuarioService;
	private final PasswordEncoder passwordEncoder;

	private Usuario usuarioLogin;
	private Empleado nuevoEmpleado;
	private Usuario usuarioLogueado;

	@PostConstruct
	public void init() {
		usuarioLogin = new Usuario();
		nuevoEmpleado = new Empleado();
		nuevoEmpleado.setSalario(0.0);
		nuevoEmpleado.setFechaAlta(LocalDate.now());
	}

	public String login() { // para el login usaremos usuario(sólo necesitamos username y password)
		try {
			java.util.Optional<Usuario> usuarioEncontrado = usuarioService.findByUsername(usuarioLogin.getUsername());
			if (usuarioEncontrado.isPresent()) {
				Usuario u = usuarioEncontrado.get();
				if (passwordEncoder.matches(usuarioLogin.getPassword(), u.getPassword())) {
					UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(u.getUsername(),
							null, List.of(new SimpleGrantedAuthority(u.getRol().name())));

					SecurityContextHolder.getContext().setAuthentication(auth);

					jakarta.servlet.http.HttpSession session = (jakarta.servlet.http.HttpSession) FacesContext
							.getCurrentInstance().getExternalContext().getSession(true);
					session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

					
						this.usuarioLogueado = u;
						
					

					return (u.getRol() == Rol.ADMIN) ? "adminPanel?faces-redirect=true" : "index?faces-redirect=true";

				} else {
					FacesContext.getCurrentInstance().addMessage(null,
							new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Contraseña Incorrecta: "));
					return null;
				}

			}

			else {
				FacesContext.getCurrentInstance().addMessage(null,
						new FacesMessage(FacesMessage.SEVERITY_WARN, "Error", "El usuario no existe: "));
				return null;

			}
		} catch (Exception e) {
			FacesContext.getCurrentInstance().addMessage(null,
					new FacesMessage(FacesMessage.SEVERITY_FATAL, "Error Técnico", "Fallo de la conexión"));
		}
		return null;
	}

	// si es admin podrá gestionar todo
	public boolean isAdmin() {
		return usuarioLogueado != null && usuarioLogueado.getRol() == Rol.ADMIN;
	}

	// si es user, sólo verá su info
	public boolean isSoloLectura() {
		return usuarioLogueado != null && Rol.USER.equals(usuarioLogueado.getRol());
	}
	//casteamos para poder ver los datos completos de emp
	public Empleado getEmpleadoLogueado() {
		if(usuarioLogueado instanceof Empleado) {
			return(Empleado) usuarioLogueado;
		}
		return null;
	}

	public String logout() {
		// destruimos la sesión en el servidor
		FacesContext.getCurrentInstance().getExternalContext().invalidateSession();

		return "login?faces-redirect=true";
	}
}
