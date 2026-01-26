package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA Converter for CancellationRefundStatus to ensure persistence as a String value.
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class CancellationRefundStatusConverter implements AttributeConverter<CancellationRefundStatus, String> {

    @Override
    public String convertToDatabaseColumn(CancellationRefundStatus attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.getValue();
    }

    @Override
    public CancellationRefundStatus convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return null;
        }
        return CancellationRefundStatus.fromValue(dbData);
    }
}