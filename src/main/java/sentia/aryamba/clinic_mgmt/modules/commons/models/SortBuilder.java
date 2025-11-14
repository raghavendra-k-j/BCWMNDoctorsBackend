package sentia.aryamba.clinic_mgmt.modules.commons.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Simple utility to build ORDER BY clauses safely
 */
public class SortBuilder {
    private final Map<String, String> allowedFields;
    private final List<SortCriteria> defaultSort;

    public SortBuilder(Map<String, String> allowedFields, List<SortCriteria> defaultSort) {
        this.allowedFields = allowedFields;
        this.defaultSort = defaultSort != null ? defaultSort : new ArrayList<>();
    }

    /**
     * Build ORDER BY clause from sort criteria
     * Falls back to default if criteria is empty
     */
    public String buildOrderBy(List<SortCriteria> criteria) {
        List<SortCriteria> effective = (criteria == null || criteria.isEmpty())
                ? defaultSort
                : criteria;

        if (effective.isEmpty()) {
            return null;
        }

        return effective.stream()
                .map(this::toOrderByClause)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }

    private String toOrderByClause(SortCriteria criteria) {
        String jpqlField = allowedFields.get(criteria.getField());
        if (jpqlField == null) {
            return null; // Ignore invalid fields
        }
        return jpqlField + " " + criteria.getDirection();
    }

    /**
     * Parse sort string like "name:asc,createdAt:desc"
     */
    public static List<SortCriteria> parse(String sortString) {
        if (sortString == null || sortString.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<SortCriteria> result = new ArrayList<>();
        String[] parts = sortString.split(",");

        for (String part : parts) {
            part = part.trim();
            if (part.isEmpty()) continue;

            String[] fieldAndDir = part.split(":");
            String field = fieldAndDir[0].trim();
            SortDirection direction = SortDirection.ASC;

            if (fieldAndDir.length > 1) {
                try {
                    direction = SortDirection.valueOf(fieldAndDir[1].trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    // Invalid direction, use default ASC
                }
            }

            result.add(new SortCriteria(field, direction));
        }

        return result;
    }
}
