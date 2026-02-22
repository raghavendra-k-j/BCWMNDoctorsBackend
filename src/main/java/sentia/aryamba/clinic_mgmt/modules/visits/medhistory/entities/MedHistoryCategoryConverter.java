package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class MedHistoryCategoryConverter implements AttributeConverter<MedHistoryCategory, String> {

    @Override
    public String convertToDatabaseColumn(MedHistoryCategory category) {
        return category == null ? null : category.getValue();
    }

    @Override
    public MedHistoryCategory convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return MedHistoryCategory.fromValue(dbValue);
    }
}
