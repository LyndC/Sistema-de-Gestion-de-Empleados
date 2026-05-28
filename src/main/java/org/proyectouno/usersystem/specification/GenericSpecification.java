package org.proyectouno.usersystem.specification;

import java.util.ArrayList;
import java.util.List;

import org.proyectouno.usersystem.enums.OperadorRelacional;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

public class GenericSpecification {

    public static <T> Specification<T> conFiltros(List<ConditionFilter> filtros) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtros != null) {
                for (ConditionFilter f : filtros) {
                    if (f.getValor() == null) continue;

                    Path<Object> path = obtenerPath(root, f.getField());
                    predicates.add(crearPredicado(cb, path, f.getOperador(), f.getValor()));
                }
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static Path<Object> obtenerPath(Root<?> root, String field) {
        if (field.contains(".")) {
            String[] parts = field.split("\\.");
            Join<Object, Object> join = root.join(parts[0], JoinType.INNER);
           
            for (int i = 1; i < parts.length - 1; i++) {
                join = join.join(parts[i], JoinType.INNER);
            }
            return join.get(parts[parts.length - 1]);
        }
        return root.get(field);
    }

    private static Predicate crearPredicado(CriteriaBuilder cb, Path<Object> path, OperadorRelacional op, Object valor) {

        if (valor instanceof Number) {
            @SuppressWarnings("unchecked")
            Path<Double> pathDouble = (Path<Double>) (Path<?>) path;
            Double num = ((Number) valor).doubleValue();

            return switch (op) {
                case IGUAL           -> cb.equal(path, valor);
                case DIFERENTE       -> cb.notEqual(path, valor);
                case MAYOR_QUE       -> cb.gt(pathDouble, num);
                case MENOR_QUE       -> cb.lt(pathDouble, num);
                case MAYOR_IGUAL_QUE -> cb.ge(pathDouble, num);
                case MENOR_IGUAL_QUE -> cb.le(pathDouble, num);
                case CONTIENE        -> cb.like(cb.lower(path.as(String.class)), 
                                           "%" + valor.toString().toLowerCase() + "%");
                default              -> cb.conjunction();
            };
        }

        return switch (op) {
            case IGUAL     -> cb.equal(path, valor);
            case DIFERENTE -> cb.notEqual(path, valor);
            case CONTIENE  -> cb.like(cb.lower(path.as(String.class)), 
                                  "%" + valor.toString().toLowerCase() + "%");
            default        -> cb.conjunction();
        };
    }
}