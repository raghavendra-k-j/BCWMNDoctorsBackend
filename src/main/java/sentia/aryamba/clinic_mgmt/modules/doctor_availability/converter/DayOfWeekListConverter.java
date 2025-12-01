package sentia.aryamba.clinic_mgmt.modules.doctor_availability.converter;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;

import java.util.List;

@Converter
public class DayOfWeekListConverter implements AttributeConverter<List<DoctorAvailability.DayOfWeek>, String> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<DoctorAvailability.DayOfWeek> dayList) {
        try {
            return objectMapper.writeValueAsString(dayList);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert day list to JSON", e);
        }
    }

    @Override
    public List<DoctorAvailability.DayOfWeek> convertToEntityAttribute(String dbData) {
        try {
            return objectMapper.readValue(dbData,
                    new TypeReference<List<DoctorAvailability.DayOfWeek>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert JSON to day list", e);
        }
    }
}

