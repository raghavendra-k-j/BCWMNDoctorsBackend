package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA converter for ApptCancelReasonCode enum.
 */
@Converter(autoApply = false)
public class ApptCancelReasonCodeConverter implements AttributeConverter<ApptCancelReasonCode, String> {

    @Override
    public String convertToDatabaseColumn(ApptCancelReasonCode attribute) {
        return attribute != null ? attribute.getValue() : null;
    }

    @Override
    public ApptCancelReasonCode convertToEntityAttribute(String dbData) {
        return ApptCancelReasonCode.fromValue(dbData);
    }
}
