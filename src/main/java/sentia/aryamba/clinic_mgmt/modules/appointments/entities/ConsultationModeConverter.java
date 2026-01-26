package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class ConsultationModeConverter implements AttributeConverter<ConsultationMode, String> {

    @Override
    public String convertToDatabaseColumn(ConsultationMode mode) {
        return mode == null ? null : mode.getValue();
    }

    @Override
    public ConsultationMode convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        ConsultationMode s = ConsultationMode.fromValue(dbValue);
        return (s != null) ? s : ConsultationMode.fromValue(dbValue);
    }
}
