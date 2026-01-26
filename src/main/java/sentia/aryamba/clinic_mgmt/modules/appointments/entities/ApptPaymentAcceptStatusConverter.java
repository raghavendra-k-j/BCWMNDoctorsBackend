package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * JPA Converter for ApptPaymentAcceptStatus.
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class ApptPaymentAcceptStatusConverter implements AttributeConverter<ApptPaymentAcceptStatus, String> {

    @Override
    public String convertToDatabaseColumn(ApptPaymentAcceptStatus attribute) {
        return (attribute == null) ? null : attribute.getValue();
    }

    @Override
    public ApptPaymentAcceptStatus convertToEntityAttribute(String dbData) {
        return ApptPaymentAcceptStatus.fromValue(dbData);
    }
}