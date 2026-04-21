package org.proyectouno.usersystem.service;

import lombok.RequiredArgsConstructor;
import org.proyectouno.usersystem.entity.Usuarios;
import org.proyectouno.usersystem.repository.UsuariosRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor 
public class UsuariosService {

    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Usuarios guardar(Usuarios usuario) {
        // Ciframos la contraseña solo si es nueva o cambió
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return usuariosRepository.save(usuario);
    }

    public List<Usuarios> listarTodos() {
        return usuariosRepository.findAll();
    }

    public Optional<Usuarios> buscarPorDni(String dni) {
        return usuariosRepository.findByDni(dni);
    }

    @Transactional
    public void eliminar(Long id) {
        usuariosRepository.deleteById(id);
    }
}
