package org.proyectouno.usersystem.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "compania")
@Getter
@Setter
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
