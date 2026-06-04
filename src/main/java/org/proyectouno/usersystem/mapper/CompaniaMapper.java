package org.proyectouno.usersystem.mapper;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.proyectouno.usersystem.dto.CompaniaDTO;
import org.proyectouno.usersystem.entity.Compania;

@Mapper(config = CentralMapperConfig.class, uses = DepartamentoMapper.class)
public interface CompaniaMapper extends BaseMapper<Compania, CompaniaDTO> {

	@Override
	@Mapping(target = "totalDeptos", expression = "java(entity.getDepartamentos()!= null ? entity.getDepartamentos().size() : 0)")
	@Mapping(target = "departamentos.compania", ignore = true)
	CompaniaDTO toDTO(Compania entity);

	@Override
	@Mapping(target = "departamentos", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
	@Mapping(target = "estado", defaultExpression = "java(org.proyectouno.usersystem.enums.EstadoCompania.ACTIVA)")
	@Mapping(target = "fechaRegistro", defaultExpression = "java(java.time.LocalDateTime.now())")
	Compania toEntity(CompaniaDTO dto);

	@AfterMapping
	default void enlazarRelacionInversa(CompaniaDTO dto, @MappingTarget Compania entity) {
		if (entity.getDepartamentos() != null) {
			entity.getDepartamentos().forEach(depto -> depto.setCompania(entity));
		}
	}

}