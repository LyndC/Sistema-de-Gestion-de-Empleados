package org.proyectouno.usersystem.bean;

import java.io.IOException;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;

import org.hibernate.Hibernate;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.enums.Rol;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.service.UsuarioService;
import org.proyectouno.usersystem.util.UtilBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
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

	private static final long serialVersionUID = 1L;
	private final UsuarioService usuarioService;
	private final PasswordEncoder passwordEncoder;
	private final UtilBean utilBean;

	private Usuario usuarioLogin;
	private Usuario usuarioLogueado;

	private String claveActual;
	private String nuevaClave;
	private String confirmarClave;

	@PostConstruct
	public void init() {
		this.usuarioLogin = new Usuario();

	}

	public Usuario getUsuarioLogin() {
		if (this.usuarioLogin == null) {
			this.usuarioLogin = new Usuario();
		}
		return usuarioLogin;
	}

	public Empleado getEmpleadoLogueado() {
		if (usuarioLogueado instanceof Empleado empleado) {
			return empleado;
		}
		return null;
	}

	public String login() {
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
					Hibernate.initialize(u);
					if (u instanceof Empleado) {
						Empleado e = (Empleado) u;
						Hibernate.initialize(e.getDepartamento());
						if (e.getDepartamento() != null) {
							Hibernate.initialize(e.getDepartamento().getCompania());
						}
					}
					usuarioService.registrarAcceso(u.getId());

					this.usuarioLogueado = u;

					return (u.getRol() == Rol.ADMIN) ? "adminPanel?faces-redirect=true"
							: "includes/inicio?faces-redirect=true";

				} else {
					utilBean.addError("Error", "Contraseña Incorrecta: ");
					return null;
				}

			}

			else {
				utilBean.addWarn("Error", "El usuario no existe: ");
				return null;

			}
		} catch (Exception e) {
			utilBean.addError("Error Técnico", e.getMessage());
		}
		return null;
	}

	// si es admin podrá gestionar
	public boolean isAdmin() {
		return usuarioLogueado != null && usuarioLogueado.getRol() == Rol.ADMIN;
	}

	// si es user
	public boolean isSoloLectura() {
		return usuarioLogueado != null && Rol.USER.equals(usuarioLogueado.getRol());
	}

	public void logout() {
		try {
			FacesContext fc = FacesContext.getCurrentInstance();
			SecurityContextHolder.clearContext();
			fc.getExternalContext().invalidateSession();

			String contextPath = fc.getExternalContext().getRequestContextPath();
			fc.getExternalContext().redirect(contextPath + "/login.xhtml");
			fc.responseComplete();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void actualizarClave() {
		try {
			if (!this.nuevaClave.equals(this.confirmarClave)) {
				utilBean.addError("Error", "Las contraseñas no coinciden.");
				return;
			}
			usuarioService.actualizarClave(usuarioLogueado, this.claveActual, this.nuevaClave);
			this.claveActual = this.nuevaClave = this.confirmarClave = "";
			utilBean.addInfo("Éxito", "Contraseña actualizada con éxito.");
		} catch (BusinessException e) {
			utilBean.addError("Error", e.getMessage());
		} catch (Exception e) {
			utilBean.addError("Error Técnico", e.getMessage());
		}
	}
}
