package sentia.aryamba.clinic_mgmt.modules.commons.entities;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MenstrualCycleConverter implements AttributeConverter<MenstrualCycle, String> {

    @Override
    public String convertToDatabaseColumn(MenstrualCycle cycle) {
        return cycle == null ? null : cycle.getLabel();
    }

    @Override
    public MenstrualCycle convertToEntityAttribute(String dbValue) {
        if (dbValue == null || dbValue.isBlank()) return null;
        MenstrualCycle c = MenstrualCycle.fromLabel(dbValue);
        return (c != null) ? c : MenstrualCycle.fromValue(dbValue);
    }
}
