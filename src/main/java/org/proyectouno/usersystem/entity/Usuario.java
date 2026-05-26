package org.proyectouno.usersystem.entity;

import java.time.LocalDateTime;

import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.enums.Rol;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
//@AllArgsConstructor
//@NoArgsConstructor
@Inheritance(strategy = InheritanceType.JOINED)
public class Usuario {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String username;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false, unique = true)
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private Rol rol = Rol.USER;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private EstadoUsuario estado = EstadoUsuario.ACTIVO;
	
	@Column(name = "intentos_login", nullable = false)
	private int intentosLogin = 0;
	
	@Column(name = "fecha_ultimo_acceso")
    private LocalDateTime fechaUltimoAcceso;

	@Column(name = "fecha_alta", updatable = false)
	private LocalDateTime fechaAlta = LocalDateTime.now();
	
	@Column(name = "fecha_baja")
	private LocalDateTime fechaBaja;
	
	
	public Usuario() {
	}

	public Usuario(String username, String password, String email) {
	    this.username = username;
	    this.password = password;
	    this.email = email;
	}

}
