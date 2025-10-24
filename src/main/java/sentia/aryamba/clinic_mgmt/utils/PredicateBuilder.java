package sentia.aryamba.clinic_mgmt.utils;

import jakarta.persistence.criteria.*;
import java.util.*;

public class PredicateBuilder {

    public static <T> List<Predicate> buildPredicates(
            Root<T> root,
            CriteriaBuilder cb,
            Map<String, String> filters,
            Map<String, String> operators,
            List<String> allowedFields) {

        List<Predicate> predicates = new ArrayList<>();

        if (filters == null || filters.isEmpty()) return predicates;

        for (Map.Entry<String, String> entry : filters.entrySet()) {
            String field = entry.getKey();
            Object value = entry.getValue();
            String operator = operators != null ? operators.getOrDefault(field, "equals") : "equals";

            if (allowedFields.contains(field) && value != null) {
                Expression<String> expression = cb.lower(root.get(field).as(String.class));
                String val = value.toString().toLowerCase();

                switch (operator.toLowerCase()) {
                    case "contains":
                        predicates.add(cb.like(expression, "%" + val + "%"));
                        break;
                    case "startswith":
                        predicates.add(cb.like(expression, val + "%"));
                        break;
                    case "equals":
                        predicates.add(cb.equal(expression, val));
                        break;
                    default:
                        predicates.add(cb.like(expression, "%" + val + "%"));
                }
            }
        }
        return predicates;
    }
}