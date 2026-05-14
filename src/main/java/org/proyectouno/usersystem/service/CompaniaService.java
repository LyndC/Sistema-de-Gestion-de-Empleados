package org.proyectouno.usersystem.service;

import java.util.List;
import java.util.Optional;

import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.enums.Estado;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.CompaniaMapper;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
	protected CompaniaDTO toDTO(Compania entity) {
		return companiaMapper.toDTO(entity);
	}

	@Override
	protected Compania toEntity(CompaniaDTO dto) {
		return companiaMapper.toEntity(dto);
	}

	@Override
	protected String getNombreEntidad() {
		return "Compañia";
	}


	@Override
	@Transactional
	protected void antesDeGuardar(Compania entidad, CompaniaDTO dto) {
		companiaRepository.findByCif(dto.getCif())
        .ifPresent(c -> {
            if (dto.getId() == null || !c.getId().equals(dto.getId())) {
                throw new BusinessException("El CIF " + dto.getCif() + " ya está registrado.");
            }
        });

    if (entidad.getEstado() == null) {
        entidad.setEstado(Estado.ACTIVO);
    }
		
	}

	@Override
	@Transactional
	public void datosActualizados(Compania entidad, CompaniaDTO dto) {

		entidad.setNombre(dto.getNombre());
		entidad.setCif(dto.getCif());
		entidad.setEstado(dto.getEstado());

		// cambiamos el estado en cascada a los deptos y emp de la compania
		for (Departamento d : entidad.getDepartamentos()) {
			d.setEstado(dto.getEstado());

			for (Empleado e : d.getEmpleados()) {
				e.setEstado(dto.getEstado());
			}
		}

	}

	@Override
	@Transactional
	public void bajaLogica(Compania compania) {

		compania.setEstado(Estado.BAJA_DEFINITIVA);

		for (Departamento d : compania.getDepartamentos()) {
			d.setEstado(Estado.BAJA_DEFINITIVA);
			for (Empleado e : d.getEmpleados()) {
				e.setEstado(Estado.BAJA_DEFINITIVA);
			}
		}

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

	public List<CompaniaDTO> buscar(String nombre, String cif, Estado estado) {
		return companiaRepository.buscar(nombre, cif, estado).stream().map(companiaMapper::toDTO).toList();
	}
}