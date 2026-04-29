package org.proyectouno.usersystem.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name ="departamento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Departamento {
	@Id
	@GeneratedValue(strategy= GenerationType.IDENTITY)
	private long id;
	
	@Column(nullable = false, unique = true)
    private String nombre;

    private String descripcion;
    
    @Column(nullable = false)
    private boolean activo = true;
    
    //un departamento tiene muchos empleados
    @OneToMany(mappedBy = "departamento")
    private List<Empleado> empleados;
    
    @ManyToOne
    @JoinColumn(name ="compania_id")
    private Compania compania;
	
}
