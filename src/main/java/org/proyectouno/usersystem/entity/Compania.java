package org.proyectouno.usersystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "companias")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Compania {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    private String cif; 

    @OneToMany(mappedBy = "compania")
    private List<Departamento> departamentos;
}
