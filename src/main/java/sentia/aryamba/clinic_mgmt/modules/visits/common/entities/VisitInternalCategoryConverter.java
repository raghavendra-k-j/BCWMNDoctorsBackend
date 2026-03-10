package sentia.aryamba.clinic_mgmt.modules.visits.common.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class VisitInternalCategoryConverter implements AttributeConverter<VisitInternalCategory, String> {

    @Override
    public String convertToDatabaseColumn(VisitInternalCategory category) {
        return category == null ? null : category.getValue();
    }

    @Override
    public VisitInternalCategory convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return VisitInternalCategory.fromValue(dbValue);
    }
}
