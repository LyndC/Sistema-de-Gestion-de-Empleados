package org.proyectouno.usersystem.mapper;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.google.common.base.Objects;

public interface BaseMapper<E, D> {
	D toDTO(E entity);

	E toEntity(D dto);

	default List<D> toDTOList(List<E> entities) {
		if (entities == null) {
			return Collections.emptyList();
		}
		return entities.stream()
				.filter(e-> e!= null)
				.map(this::toDTO)
				.collect(Collectors.toList());
	}

	default List<E> toEntityList(List<D> dtos) {
		if (dtos == null) {
			return Collections.emptyList();
		}
		return dtos.stream()
				.filter(d->d!= null)
				.map(this::toEntity)
				.collect(Collectors.toList());
	}

}
