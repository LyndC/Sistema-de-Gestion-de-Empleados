package org.proyectouno.usersystem.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.proyectouno.usersystem.dto.EmpleadoDTO;
import org.proyectouno.usersystem.entity.Departamento;
import org.proyectouno.usersystem.entity.Empleado;
import org.proyectouno.usersystem.entity.Nomina;
import org.proyectouno.usersystem.enums.EstadoCompania;
import org.proyectouno.usersystem.enums.EstadoDepartamento;
import org.proyectouno.usersystem.enums.EstadoNomina;
import org.proyectouno.usersystem.enums.EstadoUsuario;
import org.proyectouno.usersystem.exception.BusinessException;
import org.proyectouno.usersystem.mapper.EmpleadoMapper;
import org.proyectouno.usersystem.repository.DepartamentoRepository;
import org.proyectouno.usersystem.repository.EmpleadoRepository;
import org.proyectouno.usersystem.repository.NominaRepository;
import org.proyectouno.usersystem.specification.ConditionFilter;
import org.proyectouno.usersystem.util.TestUtils;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class EmpleadoServiceTest {

	@Mock
	private EmpleadoRepository empleadoRepository;

	@Mock
	private NominaRepository nominaRepository;

	@Mock
	private EmpleadoMapper empleadoMapper;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private DepartamentoRepository departamentoRepository;

	@InjectMocks
	private EmpleadoService empleadoService;
	
	@Test
	void getMapperRetornaEmpleadoMapper() {
	    assertNotNull(empleadoService.getMapper());
	}

	@Test
	void getNombreEntidadRetornaEmpleado() {
	    assertEquals("Empleado", empleadoService.getNombreEntidad());
	}

	@Test
	void antesDeGuardarCrear() {
		// GIVEN
		Empleado entidad = new Empleado();
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		Departamento departamento = TestUtils.getDepartamento();

		when(empleadoRepository.findByDni(dto.getDni())).thenReturn(Optional.empty());
		when(empleadoRepository.findByEmail(dto.getEmail())).thenReturn(Optional.empty());
		when(departamentoRepository.findById(dto.getDepartamento().getId())).thenReturn(Optional.of(departamento));
		when(passwordEncoder.encode(anyString())).thenReturn("hashed_pass");

		// WHEN
		empleadoService.antesDeGuardar(entidad, dto);

		// THEN
		assertEquals(departamento, entidad.getDepartamento());
		assertEquals("hashed_pass", entidad.getPassword());

		verify(empleadoRepository, times(1)).findByDni(dto.getDni());
		verify(empleadoRepository, times(1)).findByEmail(dto.getEmail());
		verify(departamentoRepository, times(1)).findById(dto.getDepartamento().getId());
	}

	@Test
	void antesDeGuardarDniDuplicadoCrear() {
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		Empleado existente = TestUtils.getEmpleado();

		when(empleadoRepository.findByDni(dto.getDni())).thenReturn(Optional.of(existente));

		assertThrows(BusinessException.class, () -> {
			empleadoService.antesDeGuardar(new Empleado(), dto);
		});
		verify(empleadoRepository, times(1)).findByDni(dto.getDni());
	}

	@Test
	void antesDeGuardarDniDuplicadoEditar() {
		// GIVEN
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
	
		Empleado otroEmpleado = TestUtils.getEmpleado();
		otroEmpleado.setId(2L);

		when(empleadoRepository.findByDni(dto.getDni())).thenReturn(Optional.of(otroEmpleado));

		// THEN
		assertThrows(BusinessException.class, () -> {
			empleadoService.antesDeGuardar(new Empleado(), dto);
		});
	}
	
	@Test
	void antesDeGuardarDniExito() {
	    // GIVEN
	    EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		    
	    Empleado miRegistro = TestUtils.getEmpleado();
	   
	    // WHEN
	    when(empleadoRepository.findByDni(dto.getDni())).thenReturn(Optional.of(miRegistro));
	    when(empleadoRepository.findByEmail(any())).thenReturn(Optional.empty());
	    when(departamentoRepository.findById(anyLong())).thenReturn(Optional.of(TestUtils.getDepartamento()));

	    // THEN
	    assertDoesNotThrow(() -> empleadoService.antesDeGuardar(new Empleado(), dto));
	  
	    verify(empleadoRepository, times(1)).findByDni(dto.getDni());
	}

	@Test
	void antesDeGuardarEmailDuplicadoCrear() {
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		Empleado existente = TestUtils.getEmpleado();

		when(empleadoRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(existente));

		assertThrows(BusinessException.class, () -> {
			empleadoService.antesDeGuardar(new Empleado(), dto);
		});
		verify(empleadoRepository, times(1)).findByEmail(dto.getEmail());
	}

	@Test
	void antesDeGuardaEmailDuplicadoEditar() {
		// GIVEN
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		
		Empleado otroEmpleado = TestUtils.getEmpleado();
		otroEmpleado.setId(2L);
		//WHEN
		when(empleadoRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(otroEmpleado));

		// THEN
		assertThrows(BusinessException.class, () -> {
			empleadoService.antesDeGuardar(new Empleado(), dto);
		});
	}

	@Test
	void antesDeGuardarEmailExito() {
		// GIVEN
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();

		Empleado miRegistro = TestUtils.getEmpleado();
		
		//WHEN
		when(empleadoRepository.findByEmail(dto.getEmail())).thenReturn(Optional.of(miRegistro));
		when(empleadoRepository.findByDni(any())).thenReturn(Optional.empty());
		when(departamentoRepository.findById(any())).thenReturn(Optional.of(TestUtils.getDepartamento()));

		//THEN
		assertDoesNotThrow(() -> empleadoService.antesDeGuardar(new Empleado(), dto));
	}

	@Test
	void antesDeGuardarCuandoDepartamentoEstaInactivo() {
		// GIVEN
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();

		Departamento dep = TestUtils.getDepartamento();
		dep.setEstado(EstadoDepartamento.INACTIVO);
		dep.getCompania().setEstado(EstadoCompania.ACTIVA);

		// WHEN
		when(empleadoRepository.findByDni(any())).thenReturn(Optional.empty());
		when(empleadoRepository.findByEmail(any())).thenReturn(Optional.empty());
		when(departamentoRepository.findById(anyLong())).thenReturn(Optional.of(dep));

		// THEN
		assertThrows(BusinessException.class, () -> {
			empleadoService.antesDeGuardar(new Empleado(), dto);
		});
		verify(departamentoRepository, times(1)).findById(anyLong());
	}

	@Test
	void antesDeGuardarCompaniaDeBaja() {
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		Departamento dep = TestUtils.getDepartamento();
		dep.getCompania().setEstado(EstadoCompania.BAJA);

		when(empleadoRepository.findByDni(any())).thenReturn(Optional.empty());
		when(empleadoRepository.findByEmail(any())).thenReturn(Optional.empty());
		when(departamentoRepository.findById(anyLong())).thenReturn(Optional.of(dep));

		assertThrows(BusinessException.class, () -> {
			empleadoService.antesDeGuardar(new Empleado(), dto);
		});
		verify(departamentoRepository, times(1)).findById(dto.getDepartamento().getId());
	}

	@Test
	void antesDeGuardarDeptoNoPerteneceALaCompania() {
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		dto.getCompania().setId(1L);

		Departamento dep = TestUtils.getDepartamento();
		dep.getCompania().setId(2L);

		when(empleadoRepository.findByDni(any())).thenReturn(Optional.empty());
		when(empleadoRepository.findByEmail(any())).thenReturn(Optional.empty());
		when(departamentoRepository.findById(anyLong())).thenReturn(Optional.of(dep));

		assertThrows(BusinessException.class, () -> {
			empleadoService.antesDeGuardar(new Empleado(), dto);
		});
	}
	
	@Test
	void antesDeGuardarCuandoDepartamentoEsNulo() {
	    // GIVEN
	    EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
	    dto.setDepartamento(null); 

	    // WHEN & THEN
	    assertThrows(BusinessException.class, () -> {
	        empleadoService.antesDeGuardar(new Empleado(), dto);
	    });
	}

	@Test
	void antesDeGuardarPasswordEsNull() {
		Empleado entidad = new Empleado();
		entidad.setPassword("password_antigua");

		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();
		dto.setPassword(null);

		when(empleadoRepository.findByDni(any())).thenReturn(Optional.empty());
		when(empleadoRepository.findByEmail(any())).thenReturn(Optional.empty());
		when(departamentoRepository.findById(anyLong())).thenReturn(Optional.of(TestUtils.getDepartamento()));

		empleadoService.antesDeGuardar(entidad, dto);

		assertEquals("password_antigua", entidad.getPassword());
		verify(passwordEncoder, never()).encode(any());
	}

	@Test
	void datosActualizadosCopiarTodosLosCamposDelDTO() {
		// GIVEN
		Empleado entidad = new Empleado();
		EmpleadoDTO dto = TestUtils.getEmpleadoDTO();

	
		when(departamentoRepository.findById(anyLong())).thenReturn(Optional.of(TestUtils.getDepartamento()));

		// WHEN
		empleadoService.datosActualizados(entidad, dto);

		// THEN
		assertEquals(dto.getNombre(), entidad.getNombre());
		assertEquals(dto.getApellidos(), entidad.getApellidos());
		assertEquals(dto.getEmail(), entidad.getEmail());
		assertEquals(dto.getDni(), entidad.getDni());
		assertEquals(dto.getTelefono(), entidad.getTelefono());
		assertEquals(1400.0, entidad.getSalario());
		assertEquals(EstadoUsuario.ACTIVO, entidad.getEstado());

		verify(departamentoRepository, times(1)).findById(anyLong());
	}

	@Test
	void bajaLogicaEmpleadoYNominas() {
		// GIVEN
		Empleado empleado = TestUtils.getEmpleado();
		Nomina nomina = new Nomina();
		nomina.setEstado(EstadoNomina.DISPONIBLE);
		List<Nomina> nominas = List.of(nomina);

		when(nominaRepository.findByEmpleadoIdAndEstado(empleado.getId(), EstadoNomina.DISPONIBLE)).thenReturn(nominas);

		// WHEN
		empleadoService.bajaLogica(empleado);

		// THEN
		assertEquals(EstadoUsuario.INACTIVO, empleado.getEstado());
		assertNotNull(empleado.getFechaBaja());

		assertEquals(EstadoNomina.NO_DISPONIBLE, nomina.getEstado());

		verify(nominaRepository, times(1)).saveAll(nominas);
		verify(empleadoRepository, times(1)).save(empleado);
	}

	@Test
	void bajaLogicaEmpleadoSinNominas() {
		// GIVEN
		Empleado empleado = TestUtils.getEmpleado();

		when(nominaRepository.findByEmpleadoIdAndEstado(empleado.getId(), EstadoNomina.DISPONIBLE))
				.thenReturn(Collections.emptyList());

		// WHEN
		empleadoService.bajaLogica(empleado);

		// THEN
		assertEquals(EstadoUsuario.INACTIVO, empleado.getEstado());

		verify(nominaRepository, times(1)).saveAll(Collections.emptyList());
		verify(empleadoRepository, times(1)).save(empleado);
	}

	@Test
	void buscarConFiltrosDevuelveListaDeDTOs() {
		// GIVEN
		List<ConditionFilter> filtros = new ArrayList<>();
		Empleado empleado = new Empleado();
		empleado.setNombre("Juan");
		List<Empleado> listaEntidades = List.of(empleado);

		EmpleadoDTO dto = new EmpleadoDTO();
		dto.setNombre("Juan");

		when(empleadoRepository.findAll(any(Specification.class))).thenReturn(listaEntidades);
		when(empleadoMapper.toDTO(empleado)).thenReturn(dto);

		// WHEN
		List<EmpleadoDTO> resultado = empleadoService.buscarConFiltros(filtros);

		// THEN
		assertEquals(1, resultado.size());
		assertEquals("Juan", resultado.get(0).getNombre());

		verify(empleadoRepository, times(1)).findAll(any(Specification.class));
		verify(empleadoMapper, times(1)).toDTO(empleado);
	}

	@Test
	void buscarConFiltrosSinResultadosDevuelveListaVacia() {
		// GIVEN
		List<ConditionFilter> filtros = new ArrayList<>();

		when(empleadoRepository.findAll(any(Specification.class))).thenReturn(Collections.emptyList());

		// WHEN
		List<EmpleadoDTO> resultado = empleadoService.buscarConFiltros(filtros);

		// THEN
		assertNotNull(resultado);
		assertTrue(resultado.isEmpty());

		verify(empleadoRepository, times(1)).findAll(any(Specification.class));
		verifyNoInteractions(empleadoMapper);

	}

	@Test
	void esInactivaTrue() {
		// GIVEN
		Empleado empleado = TestUtils.getEmpleado();
		empleado.setEstado(EstadoUsuario.INACTIVO);

		// WHEN
		boolean resultado = empleadoService.esInactiva(empleado);

		// THEN
		assertTrue(resultado);
	}

	@Test
	void esInactivaFalse() {
		// GIVEN
		Empleado empleado = TestUtils.getEmpleado();
		empleado.setEstado(EstadoUsuario.ACTIVO);

		// WHEN
		boolean resultado = empleadoService.esInactiva(empleado);

		// THEN
		assertFalse(resultado);
	}
	
	@Test
	void listarPorDepartamentoDevuelveLista() {
	    // GIVEN
	    Departamento dep = TestUtils.getDepartamento();
	    Empleado empleado = TestUtils.getEmpleado();
	    EmpleadoDTO dto = TestUtils.getEmpleadoDTO();

	    when(departamentoRepository.findById(dep.getId())).thenReturn(Optional.of(dep));
	    when(empleadoRepository.findByDepartamento(dep)).thenReturn(List.of(empleado));
	    when(empleadoMapper.toDTO(empleado)).thenReturn(dto);

	    // WHEN
	    List<EmpleadoDTO> resultado = empleadoService.listarPorDepartamento(dep.getId());

	    // THEN
	    assertNotNull(resultado);
	    assertEquals(1, resultado.size());
	    verify(departamentoRepository, times(1)).findById(dep.getId());
	    verify(empleadoRepository, times(1)).findByDepartamento(dep);
	}

	@Test
	void listarPorDepartamentoNoEncontradoLanzaExcepcion() {
	    // GIVEN
	    when(departamentoRepository.findById(anyLong())).thenReturn(Optional.empty());

	    // WHEN & THEN
	    assertThrows(BusinessException.class, () -> {
	        empleadoService.listarPorDepartamento(99L);
	    });
	    verify(empleadoRepository, never()).findByDepartamento(any());
	}

	@Test
	void darBajaEmpleadosActivosActualizaEstadoYRetornaCantidad() {
	    // GIVEN
	    Empleado e1 = TestUtils.getEmpleado();
	    Empleado e2 = TestUtils.getEmpleado();
	    List<Empleado> activos = List.of(e1, e2);

	    when(empleadoRepository.findActivos()).thenReturn(activos);

	    // WHEN
	    int resultado = empleadoService.darBajaEmpleadosActivos();

	    // THEN
	    assertEquals(2, resultado);
	    assertEquals(EstadoUsuario.INACTIVO, e1.getEstado());
	    assertEquals(EstadoUsuario.INACTIVO, e2.getEstado());
	    assertNotNull(e1.getFechaBaja());
	    assertNotNull(e2.getFechaBaja());
	    verify(empleadoRepository, times(1)).saveAll(activos);
	}

	@Test
	void darBajaEmpleadosActivosSinActivosRetornaCero() {
	    // GIVEN
	    when(empleadoRepository.findActivos()).thenReturn(Collections.emptyList());

	    // WHEN
	    int resultado = empleadoService.darBajaEmpleadosActivos();

	    // THEN
	    assertEquals(0, resultado);
	    verify(empleadoRepository, times(1)).saveAll(Collections.emptyList());
	}
}
