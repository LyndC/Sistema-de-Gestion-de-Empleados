package org.proyectouno.usersystem.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.enums.EstadoCompania;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.CompaniaFilter;
import org.proyectouno.usersystem.mapper.BaseMapper;
import org.proyectouno.usersystem.mapper.CompaniaMapper;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompaniaService extends BaseService<Compania, CompaniaDTO, Long> {

	private final CompaniaRepository companiaRepository;
	private final CompaniaMapper companiaMapper;

	@Override
	protected JpaRepository<Compania, Long> getRepository() {
		return companiaRepository;
	}

	@Override
	protected BaseMapper<Compania, CompaniaDTO> getMapper() {
		return companiaMapper;
	} 

	@Override
	protected String getNombreEntidad() {
		return "Compañia";
	}

	@Override
	protected void antesDeGuardar(Compania entidad, CompaniaDTO dto) {
		companiaRepository.findByCif(dto.getCif()).ifPresent(c -> {
			if (dto.getId() == null || !c.getId().equals(dto.getId())) {
				throw new BusinessException("El CIF " + dto.getCif() + " ya está registrado.");
			}
		});
		
		companiaRepository.findByNombre(dto.getNombre()).ifPresent(c->{
			if(dto.getId()== null || !c.getId().equals(dto.getId())) {
				throw new BusinessException("El nombre" + dto.getNombre() + "ya esta registrado.");
			}
		});

	}

	@Override
	public void datosActualizados(Compania entidad, CompaniaDTO dto) {

		entidad.setNombre(dto.getNombre());
		entidad.setCif(dto.getCif());
		entidad.setEstado(dto.getEstado());

	}

	@Override
	public void bajaLogica(Compania compania) {

		compania.setEstado(EstadoCompania.BAJA);

		for (Departamento d : compania.getDepartamentos()) {
			d.setEstado(EstadoDepartamento.INACTIVO);
			for (Empleado e : d.getEmpleados()) {
				e.setEstado(EstadoUsuario.INACTIVO);
				e.setFechaBaja(LocalDateTime.now());
			}
		}

	}

	@Override
	public boolean esInactiva(Compania entidad) {
		return entidad.getEstado() == EstadoCompania.BAJA;
	}

	public List<CompaniaDTO> listarTodoConDeptos() {
		return companiaRepository.findAllWithDepartamentos().stream().map(companiaMapper::toDTO).toList();
	}
 
	public Optional<CompaniaDTO> buscarPorNombre(String nombre) {
		return companiaRepository.findByNombre(nombre).map(companiaMapper::toDTO);
	}

	public Optional<CompaniaDTO> buscarPorCif(String cif) {
		return companiaRepository.findByCif(cif).map(companiaMapper::toDTO);
	}

	public List<CompaniaDTO> buscar(CompaniaFilter filtro) {
		return companiaRepository.buscar(filtro.getNombre(), filtro.getCif(), filtro.getEstado()).stream().map(companiaMapper::toDTO).toList();
	}

	public List<CompaniaDTO> listarActivas() {
		List<Compania> todas = companiaRepository.findAll();
		todas.forEach(c -> System.out.println("Compania: " + c.getNombre() + " | Estado: " + c.getEstado()));
		return companiaRepository.findByEstado(EstadoCompania.ACTIVA).stream().map(companiaMapper::toDTO).toList();
	}

	public List<CompaniaDTO> listaParaExcel(String nombre, String cif, EstadoCompania estado) {
		String n = (nombre == null || nombre.isBlank()) ? null : nombre.trim().toLowerCase();
		String c = (cif == null || cif.isBlank()) ? null : cif.trim().toLowerCase();
		return companiaRepository.findAllWithDepartamentos().stream().map(companiaMapper::toDTO)
				.filter(x -> n == null || x.getNombre().toLowerCase().contains(n))
				.filter(x -> c == null || x.getCif().toLowerCase().contains(c))
				.filter(x -> estado == null || x.getEstado() == estado).toList();
	}

} 