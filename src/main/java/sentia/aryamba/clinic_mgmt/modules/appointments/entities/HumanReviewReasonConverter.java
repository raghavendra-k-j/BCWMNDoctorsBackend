package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Code Review: COMPLETED
 */
@Converter(autoApply = true)
public class HumanReviewReasonConverter implements AttributeConverter<HumanReviewReason, String> {

    @Override
    public String convertToDatabaseColumn(HumanReviewReason reason) {
        return reason == null ? null : reason.getValue();
    }

    @Override
    public HumanReviewReason convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        return HumanReviewReason.fromValue(dbValue);
    }
}
