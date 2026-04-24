package org.proyectouno.usersystem.controller;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Usuario;
import org.proyectouno.usersystem.service.UsuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioRestController {

    private final UsuarioService usuariosService;

    @GetMapping
    public List<Usuario> getListaUsuarios() {
    	System.out.println("Lista de Usuarios");
        return usuariosService.listarTodos();
    }
    
    @GetMapping("/dni/{dni}")
    public Optional<Usuario> getPorDni(@PathVariable String dni){
    	return usuariosService.buscarPorDni(dni);
    }

    @PostMapping
    public Usuario crear(@RequestBody Usuario usuario) {
        return usuariosService.registrarNuevoEmpleado(usuario, new Empleado());
    }
}
