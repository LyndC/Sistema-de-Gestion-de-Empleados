package org.proyectouno.usersystem.config;

import java.time.LocalDate;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Rol;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
//archivo para cargar los datos del admin de la app

@RequiredArgsConstructor
@Component
public class DataLoader implements CommandLineRunner {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(String... args) throws Exception {
		
		if (usuarioRepository.findByUsername("Admin").isEmpty()) {
			Empleado empAdmin = new Empleado();
			empAdmin.setDni("12345678A");
			empAdmin.setNombre("Administrador");
			empAdmin.setApellidos("Sistema");
			empAdmin.setEmail("admin.sistema@pruebas.com");
			empAdmin.setTelefono("612345678");
			empAdmin.setSalario(0.0);
			empAdmin.setFechaAlta(LocalDate.now());
			
			Usuario admin = new Usuario();
			admin.setUsername("Admin");
			admin.setActivo(true);
			admin.setRol(Rol.ADMIN);

			// Ciframos la contraseña antes de guardar
			admin.setPassword(passwordEncoder.encode("admin123"));
			

			usuarioRepository.save(admin);
			System.out.println("Usuario creado con username:Admin y password:admin123");
		}
	}
}