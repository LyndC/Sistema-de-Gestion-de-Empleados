package org.proyectouno.usersystem.config;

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

    
    private final UsuarioRepository usuariosRepository;  
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Buscamos si ya existe el admin por su DNI para no duplicarlo
        if (usuariosRepository.findByDni("12345678A").isEmpty()) {
            Usuario admin = new Usuario();
            admin.setNombre("Admin");
            admin.setApellidos("Sistema");
            admin.setDni("12345678A");
            admin.setEmail("admin@proyectouno.com");
            admin.setRol(Rol.ADMIN);
            
            // Ciframos la contraseña antes de guardar
            admin.setPassword(passwordEncoder.encode("admin123"));
            
            usuariosRepository.save(admin);
            System.out.println("Base de Datos: Usuario ADMIN creado con DNI: 12345678A / Pass: admin123");
        }
    }
}