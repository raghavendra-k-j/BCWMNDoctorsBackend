package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class ApptRefundStatusConverter implements AttributeConverter<ApptRefundStatus, String> {

    @Override
    public String convertToDatabaseColumn(ApptRefundStatus status) {
        return status != null ? status.getValue() : null;
    }

    @Override
    public ApptRefundStatus convertToEntityAttribute(String value) {
        return ApptRefundStatus.fromValue(value);
    }
}
