package org.proyectouno.usersystem.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.data.repository.query.Param;

@NoRepositoryBean
public interface BaseRepository<T, ID> extends JpaRepository<T, ID>, JpaSpecificationExecutor<T>  {

	//@Query("SELECT e FROM #{#entityName} e WHERE e.nombre = :nombre")
	Optional<T> findByNombre(@Param("nombre") String nombre);

	

}
