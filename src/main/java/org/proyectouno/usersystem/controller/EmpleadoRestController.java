package org.proyectouno.usersystem.controller;

import java.util.List;

import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.service.EmpleadoService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
public class EmpleadoRestController {

    private final EmpleadoService empleadoService;

    @GetMapping
    public List<EmpleadoDTO> getInfoEmpleados() {
        return empleadoService.listarTodos();
    }

    @PostMapping
    public void crearEmpleado(@RequestBody EmpleadoDTO nuevoEmpleado) {
        empleadoService.guardarDTO(nuevoEmpleado);
    }

    @PutMapping("/{id}")
    public void actualizarEmpleado(@PathVariable Long id, @RequestBody EmpleadoDTO empleado) {
        empleadoService.actualizar(id, empleado);
    }

    @DeleteMapping("/{id}")
    public void eliminarEmpleado(@PathVariable Long id) {
        empleadoService.eliminar(id);
    }
}