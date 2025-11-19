package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class PregnancyStatusConverter implements AttributeConverter<PregnancyStatus, String> {

    @Override
    public String convertToDatabaseColumn(PregnancyStatus status) {
        return status == null ? null : status.getLabel();
    }

    @Override
    public PregnancyStatus convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        PregnancyStatus c = PregnancyStatus.fromLabel(dbValue);
        return (c != null) ? c : PregnancyStatus.fromValue(dbValue);
    }
}
