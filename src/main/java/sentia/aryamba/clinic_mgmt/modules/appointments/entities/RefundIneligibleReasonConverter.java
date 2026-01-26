package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA Converter for RefundIneligibleReason to ensure persistence as a String value.
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class RefundIneligibleReasonConverter implements AttributeConverter<RefundIneligibleReason, String> {

    @Override
    public String convertToDatabaseColumn(RefundIneligibleReason attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getValue();
    }

    @Override
    public RefundIneligibleReason convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return RefundIneligibleReason.fromValue(dbData);
    }
}