package org.proyectouno.usersystem.controller;

import org.proyectouno.usersystem.entity.Usuarios;
import org.proyectouno.usersystem.service.UsuariosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuariosRestController {

    @Autowired
    private UsuariosService usuariosService;

    @GetMapping
    public List<Usuarios> getTodos() {
    	System.out.println("Lista de Usuarios");
        return usuariosService.listarTodos();
    }

    @PostMapping
    public Usuarios crear(@RequestBody Usuarios usuario) {
        return usuariosService.guardar(usuario);
    }
}
