package sentia.aryamba.clinic_mgmt.modules.doctor_availability.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;

import java.util.List;

@Converter
public class BreakSlotConverter implements AttributeConverter<List<BreakSlotDTO>, String> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<BreakSlotDTO> breakSlots) {
        if (breakSlots == null) return null;
        try {
            return mapper.writeValueAsString(breakSlots);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting breakSlots to JSON", e);
        }
    }

    @Override
    public List<BreakSlotDTO> convertToEntityAttribute(String json) {
        if (json == null) return null;
        try {
            return mapper.readValue(
                    json,
                    mapper.getTypeFactory().constructCollectionType(List.class, BreakSlotDTO.class)
            );
        } catch (Exception e) {
            throw new RuntimeException("Error converting JSON to breakSlots", e);
        }
    }

}

