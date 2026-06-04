package org.proyectouno.usersystem.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.entity.Compania;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.enums.EstadoCompania;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.filter.CompaniaFilter;
import org.proyectouno.usersystem.mapper.CompaniaMapper;
import org.proyectouno.usersystem.repository.CompaniaRepository;
import org.proyectouno.usersystem.util.TestUtils;

@ExtendWith(MockitoExtension.class)
class CompaniaServiceTest {
	@Mock
	private CompaniaRepository companiaRepository;

	@Mock
	private CompaniaMapper companiaMapper;

	@InjectMocks
	private CompaniaService companiaService;
	
	@Test
	void getMapperRetornaCompaniaMapper() {
	    assertNotNull(companiaService.getMapper());
	}

	@Test
	void getNombreEntidadRetornaCompania() {
	    assertEquals("Compañia", companiaService.getNombreEntidad());
	}

	@Test // cuando creamos una empresa nueva
	void buscarPorNombre() {
		// GIVEN
		Compania companiaPrueba = TestUtils.getCompania();
		CompaniaDTO companiaDtoPrueba = TestUtils.getCompaniaDTO();

		// WHEN
		when(companiaRepository.findByNombre("JUPITER SL")).thenReturn(Optional.of(companiaPrueba));
		when(companiaMapper.toDTO(companiaPrueba)).thenReturn(companiaDtoPrueba);

		Optional<CompaniaDTO> resultado = companiaService.buscarPorNombre("JUPITER SL");
		// THEN
		assertTrue(resultado.isPresent(), "El optional no debe estar vacío");
		assertEquals("JUPITER SL", resultado.get().getNombre(), "El nombre del DTO debe coincidir");
		
		verify(companiaRepository, times(1)).findByNombre("JUPITER SL");
		verify(companiaMapper, times(1)).toDTO(companiaPrueba);
	}

	@Test
	void buscarPorNombreNoEncontrado() {
		// GIVEN
		String nombreCompania = "No existe";
		// WHEN
		when(companiaRepository.findByNombre(nombreCompania)).thenReturn(Optional.empty());

		Optional<CompaniaDTO> resultado = companiaService.buscarPorNombre(nombreCompania);
		// THEN
		assertTrue(resultado.isEmpty());

		verify(companiaRepository, times(1)).findByNombre(nombreCompania);
		verifyNoInteractions(companiaMapper); // no se llama al mapper, ya que no hay entidad para convertir
	}

	@Test
	void buscarPorNombreDuplicado() {
		// GIVEN
		String nombreCompania = "Nombre existente";
		Compania entidadExistente = TestUtils.getCompania();
		entidadExistente.setNombre(nombreCompania);

		CompaniaDTO dtoExistente = TestUtils.getCompaniaDTO();
		dtoExistente.setNombre(nombreCompania);

		// WHEN
		when(companiaRepository.findByNombre(nombreCompania)).thenReturn(Optional.of(entidadExistente));
		when(companiaMapper.toDTO(entidadExistente)).thenReturn(dtoExistente);

		Optional<CompaniaDTO> resultado = companiaService.buscarPorNombre(nombreCompania);
		// THEN
		assertTrue(resultado.isPresent());
		assertEquals(nombreCompania, resultado.get().getNombre());
		assertEquals(dtoExistente, resultado.get(),
				"El objeto DTO retornado debería ser exactamente el que devolvió el mapper");

		verify(companiaRepository, times(1)).findByNombre(nombreCompania);
		verify(companiaMapper, times(1)).toDTO(entidadExistente);
	}

	@Test // cuando creamos compania y ya existe el nombre
	void antesDeGuardarNombre() {
		// GIVEN
		Compania companiaPruebaExistente = TestUtils.getCompania();
		companiaPruebaExistente.setId(1L);
		companiaPruebaExistente.setNombre("Nombre Existente");

		CompaniaDTO companiaPruebaDTO = TestUtils.getCompaniaDTO();
		companiaPruebaDTO.setId(null);
		companiaPruebaDTO.setNombre("Nombre Existente");

		// WHEN
		when(companiaRepository.findByNombre("Nombre Existente")).thenReturn(Optional.of(companiaPruebaExistente));
		// THEN
		assertThrows(BusinessException.class,
				() -> companiaService.antesDeGuardar(companiaPruebaExistente, companiaPruebaDTO));
		verify(companiaRepository, times(1)).findByNombre("Nombre Existente");
	}

	@Test
	void antesDeGuardarEditarMismoNombre() {
		// GIVEN
		Compania existente = TestUtils.getCompania();
		existente.setId(1L);
		existente.setNombre("Nombre Existente");

		CompaniaDTO editar = TestUtils.getCompaniaDTO();
		editar.setId(1L);
		editar.setNombre("Nombre Existente");

		// WHEN
		when(companiaRepository.findByNombre("Nombre Existente")).thenReturn(Optional.of(existente));

		// THEN
		assertDoesNotThrow(() -> companiaService.antesDeGuardar(existente, editar));

		verify(companiaRepository, times(1)).findByNombre("Nombre Existente");
	}

	@Test
	void antesDeGuardarSiNombrePerteneceAOtraEmpresa() {
		// GIVEN
		Compania otraEmpresa = TestUtils.getCompania();
		otraEmpresa.setId(2L);
		otraEmpresa.setNombre("Nombre Existente");

		CompaniaDTO intentoEditar = TestUtils.getCompaniaDTO();
		intentoEditar.setId(1L);
		intentoEditar.setNombre("Nombre Existente");

		// WHEN
		when(companiaRepository.findByNombre("Nombre Existente")).thenReturn(Optional.of(otraEmpresa));

		// THEN
		assertThrows(BusinessException.class, () -> companiaService.antesDeGuardar(otraEmpresa, intentoEditar));

		verify(companiaRepository, times(1)).findByNombre("Nombre Existente");
	}

	@Test // cuando creamos una compania nueva con cif ya registrado
	void antesDeGuardarCif() {
		// GIVEN
		Compania companiaPruebaExistente = TestUtils.getCompania();
		companiaPruebaExistente.setId(1L);
		companiaPruebaExistente.setCif("B12345678");

		CompaniaDTO companiaPruebaDTO = TestUtils.getCompaniaDTO();
		companiaPruebaDTO.setId(null);
		companiaPruebaDTO.setCif("B12345678");
		// WHEN
		when(companiaRepository.findByCif("B12345678")).thenReturn(Optional.of(companiaPruebaExistente));
		// THEN
		assertThrows(BusinessException.class,
				() -> companiaService.antesDeGuardar(companiaPruebaExistente, companiaPruebaDTO));

		verify(companiaRepository, times(1)).findByCif("B12345678");

	}

	@Test // cuando editamos compania existente
	void antesDeGuardarEditarMismaCif() {
		// GIVEN
		Compania existente = TestUtils.getCompania();
		existente.setId(1L);
		existente.setCif("B12345678");

		CompaniaDTO editar = TestUtils.getCompaniaDTO();
		editar.setId(1L);
		editar.setCif("B12345678");
		// WHEN
		when(companiaRepository.findByCif("B12345678")).thenReturn(Optional.of(existente));
		// RETURN
		assertDoesNotThrow(() -> companiaService.antesDeGuardar(existente, editar));

		verify(companiaRepository, times(1)).findByCif("B12345678");
	}

	@Test // cuando intentamos editar compania y poner el cif que ya tiene otro id
	void antesDeGuardarSiCifPerteneceAOtraEmpresa() {
		Compania otraEmpresa = TestUtils.getCompania();
		otraEmpresa.setId(2L);
		otraEmpresa.setCif("B12345678");

		CompaniaDTO intentoEditar = TestUtils.getCompaniaDTO();
		intentoEditar.setId(1L);
		intentoEditar.setCif("B12345678");

		when(companiaRepository.findByCif("B12345678")).thenReturn(Optional.of(otraEmpresa));

		assertThrows(BusinessException.class, () -> companiaService.antesDeGuardar(otraEmpresa, intentoEditar));

		verify(companiaRepository, times(1)).findByCif("B12345678");
	}

	@Test // actualizar datos nombre
	void datosActualizadosNombre() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		entidad.setNombre("Nombre Existente");
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setNombre("Nueva Compania SL");

		// WHEN
		companiaService.datosActualizados(entidad, dto);

		// THEN
		assertEquals("Nueva Compania SL", entidad.getNombre());

	}

	@Test // actualizar datos cif
	void datosActualizadosCif() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		entidad.setCif("A87654321");
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setCif("B12345678");

		companiaService.datosActualizados(entidad, dto);

		assertEquals("B12345678", entidad.getCif());

	}

	@Test
	void datosActualizadosEstado() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		entidad.setEstado(EstadoCompania.BAJA);
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setEstado(EstadoCompania.ACTIVA);

		// WHEN
		companiaService.datosActualizados(entidad, dto);

		// THEN
		assertEquals(EstadoCompania.ACTIVA, entidad.getEstado());

	}

	@Test
	void testBajaLogicaCompania() {
		// GIVEN
		Empleado empleado = new Empleado();
		empleado.setEstado(EstadoUsuario.ACTIVO);

		Departamento departamento = new Departamento();
		departamento.setEstado(EstadoDepartamento.ACTIVO);
		departamento.setEmpleados(List.of(empleado));

		Compania compania = TestUtils.getCompania();
		compania.setEstado(EstadoCompania.ACTIVA);
		compania.setDepartamentos(List.of(departamento));

		// WHEN
		companiaService.bajaLogica(compania);

		// THEN
		assertEquals(EstadoCompania.BAJA, compania.getEstado());
		assertEquals(EstadoDepartamento.INACTIVO, departamento.getEstado());
		assertEquals(EstadoUsuario.INACTIVO, empleado.getEstado());
		assertNotNull(empleado.getFechaBaja());

	}

	@Test
	void esInactivaCompaniaTrue() {
		// GIVEN
		Compania compania = TestUtils.getCompania();
		compania.setEstado(EstadoCompania.BAJA);

		// WHEN
		boolean resultado = companiaService.esInactiva(compania);

		// THEN
		assertTrue(resultado);

	}

	@Test
	void esInactivaCompaniaFalse() {
		Compania compania = TestUtils.getCompania();
		compania.setEstado(EstadoCompania.ACTIVA);

		boolean resultado = companiaService.esInactiva(compania);
		assertFalse(resultado);
	}

	@Test
	void listarTodoConDeptos() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		// WHEN
		when(companiaRepository.findAllWithDepartamentos()).thenReturn(List.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		List<CompaniaDTO> resultado = companiaService.listarTodoConDeptos();
		// THEN
		assertEquals(1, resultado.size());
		verify(companiaRepository, times(1)).findAllWithDepartamentos();
		verify(companiaMapper, times(1)).toDTO(entidad);
	}

	@Test
	void buscarPorCif() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		entidad.setCif("B12345678");
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setCif("B12345678");
		// WHEN
		when(companiaRepository.findByCif("B12345678")).thenReturn(Optional.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		Optional<CompaniaDTO> resultado = companiaService.buscarPorCif("B12345678");
		// THEN
		assertTrue(resultado.isPresent());
		assertEquals("B12345678", resultado.get().getCif());
		verify(companiaRepository, times(1)).findByCif("B12345678");
		verify(companiaMapper, times(1)).toDTO(entidad);
	}

	@Test
	void buscar() {
		// GIVEN
		CompaniaFilter filtro = new CompaniaFilter();
		filtro.setNombre("Empresa");
		filtro.setCif("B12345678");
		filtro.setEstado(EstadoCompania.ACTIVA);

		Compania entidad = TestUtils.getCompania();
		CompaniaDTO dto = TestUtils.getCompaniaDTO();

		// WHEN
		when(companiaRepository.buscar("Empresa", "B12345678", EstadoCompania.ACTIVA)).thenReturn(List.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		List<CompaniaDTO> resultado = companiaService.buscar(filtro);

		// THEN
		assertEquals(1, resultado.size());
		verify(companiaRepository, times(1)).buscar("Empresa", "B12345678", EstadoCompania.ACTIVA);
		verify(companiaMapper, times(1)).toDTO(entidad);
	}

	@Test
	void listarActivas() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		entidad.setEstado(EstadoCompania.ACTIVA);
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setEstado(EstadoCompania.ACTIVA);
		// WHEN
		when(companiaRepository.findAll()).thenReturn(List.of(entidad));
		when(companiaRepository.findByEstado(EstadoCompania.ACTIVA)).thenReturn(List.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		List<CompaniaDTO> resultado = companiaService.listarActivas();
		// THEN
		assertEquals(1, resultado.size());
		verify(companiaRepository, times(1)).findByEstado(EstadoCompania.ACTIVA);
	}

	@Test
	void listaParaExcelSinFiltros() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setNombre("Empresa A");
		dto.setCif("A12345678");
		dto.setEstado(EstadoCompania.ACTIVA);
		// WHEN
		when(companiaRepository.findAllWithDepartamentos()).thenReturn(List.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		List<CompaniaDTO> resultado = companiaService.listaParaExcel(null, null, null);
		// THEN
		assertEquals(1, resultado.size());
		verify(companiaRepository, times(1)).findAllWithDepartamentos();
		verify(companiaMapper, times(1)).toDTO(entidad);

	}

	@Test
	void listaParaExcelNombre() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setNombre("Empresa SL");
		// WHEN
		when(companiaRepository.findAllWithDepartamentos()).thenReturn(List.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		List<CompaniaDTO> resultado = companiaService.listaParaExcel("empresa", null, null);
		// THEN
		assertEquals(1, resultado.size());
	}

	@Test
	void listaParaExcelFiltroNombreNoCoincide() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setNombre("Empresa SL");
		// WHEN
		when(companiaRepository.findAllWithDepartamentos()).thenReturn(List.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		List<CompaniaDTO> resultado = companiaService.listaParaExcel("otra", null, null);
		// THEN
		assertEquals(0, resultado.size());
	}

	@Test
	void listaParaExcelFiltroEstado() {
		// GIVEN
		Compania entidad = TestUtils.getCompania();
		CompaniaDTO dto = TestUtils.getCompaniaDTO();
		dto.setEstado(EstadoCompania.ACTIVA);
		// WHEN
		when(companiaRepository.findAllWithDepartamentos()).thenReturn(List.of(entidad));
		when(companiaMapper.toDTO(entidad)).thenReturn(dto);

		List<CompaniaDTO> resultado = companiaService.listaParaExcel(null, null, EstadoCompania.ACTIVA);
		// THEN
		assertEquals(1, resultado.size());
	}

}
