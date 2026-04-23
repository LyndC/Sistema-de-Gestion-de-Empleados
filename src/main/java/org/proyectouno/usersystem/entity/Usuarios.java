package org.proyectouno.usersystem.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "usuarios")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Usuarios {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(unique =true)
	private String dni;
	
	@Column(nullable = false)
    private String nombre;
	
	@Column(nullable = false)
	private String apellidos;

    @Column(nullable = false)
    private String password;
    
    @Column( unique = true, nullable = false)
    private String email;
    
    @Column(name="telefono", length =15)
    private String telefono;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;
    
    @Column(nullable = false)
    private boolean activo = true;
    

}
