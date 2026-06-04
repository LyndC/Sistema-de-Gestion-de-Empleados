package org.proyectouno.usersystem.controller;

import java.util.List;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.service.CompaniaService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/companias")
@RequiredArgsConstructor
public class CompaniaRestController {
	private final CompaniaService companiaService;
	
	@GetMapping
	public List<CompaniaDTO> getInfoCompanias(){
		return companiaService.listarActivas();
		
	}
	
	 @PostMapping
	    public void crearCompania(@RequestBody @Valid CompaniaDTO nuevaCompania) {
		 System.out.println(">>> ENTRANDO AL POST: " + nuevaCompania.getNombre());
	        companiaService.guardarDTO(nuevaCompania);
	    }

	    @PutMapping("/{id}")
	    public void actualizarCompania(@PathVariable Long id, @RequestBody CompaniaDTO compania) {
	        companiaService.actualizar(id, compania);
	    }

	    @DeleteMapping("/{id}")
	    public void eliminarCompania(@PathVariable Long id) {
	        companiaService.eliminar(id);
	    }


}
