package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class ApptStatusConverter implements AttributeConverter<ApptStatus, String> {

    @Override
    public String convertToDatabaseColumn(ApptStatus status) {
        return status == null ? null : status.getValue();
    }

    @Override
    public ApptStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        ApptStatus s = ApptStatus.fromValue(dbValue);
        return (s != null) ? s : ApptStatus.fromValue(dbValue);
    }
}