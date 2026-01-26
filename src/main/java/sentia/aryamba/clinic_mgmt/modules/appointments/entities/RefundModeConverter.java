package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class RefundModeConverter implements AttributeConverter<RefundMode, String> {

    @Override
    public String convertToDatabaseColumn(RefundMode mode) {
        return mode == null ? null : mode.getValue();
    }

    @Override
    public RefundMode convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return RefundMode.fromValue(dbValue);
    }
}