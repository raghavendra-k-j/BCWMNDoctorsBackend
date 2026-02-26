package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class MedHistoryInputTypeConverter implements AttributeConverter<MedHistoryInputType, String> {

    @Override
    public String convertToDatabaseColumn(MedHistoryInputType type) {
        return type == null ? null : type.getValue();
    }

    @Override
    public MedHistoryInputType convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return MedHistoryInputType.fromValue(dbValue);
    }
}
