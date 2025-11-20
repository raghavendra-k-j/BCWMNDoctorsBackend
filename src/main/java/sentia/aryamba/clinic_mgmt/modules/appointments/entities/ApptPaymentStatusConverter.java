package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ApptPaymentStatusConverter implements AttributeConverter<ApptPaymentStatus, String> {

    @Override
    public String convertToDatabaseColumn(ApptPaymentStatus status) {
        return status == null ? null : status.value();
    }

    @Override
    public ApptPaymentStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        ApptPaymentStatus s = ApptPaymentStatus.fromValue(dbValue);
        return (s != null) ? s : ApptPaymentStatus.fromLabel(dbValue);
    }
}
