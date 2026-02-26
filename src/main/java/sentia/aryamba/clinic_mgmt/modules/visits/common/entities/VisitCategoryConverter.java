package sentia.aryamba.clinic_mgmt.modules.visits.common.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class VisitCategoryConverter implements AttributeConverter<VisitCategory, String> {

    @Override
    public String convertToDatabaseColumn(VisitCategory category) {
        return category == null ? null : category.getValue();
    }

    @Override
    public VisitCategory convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return VisitCategory.fromValue(dbValue);
    }
}
