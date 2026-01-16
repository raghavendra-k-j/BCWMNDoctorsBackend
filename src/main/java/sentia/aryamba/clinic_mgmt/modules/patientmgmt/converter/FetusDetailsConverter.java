package sentia.aryamba.clinic_mgmt.modules.patientmgmt.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.FetusDTO;

import java.util.List;

public class FetusDetailsConverter implements AttributeConverter<List<FetusDTO>, String> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<FetusDTO> breakSlots) {
        if (breakSlots == null) return null;
        try {
            return mapper.writeValueAsString(breakSlots);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting breakSlots to JSON", e);
        }
    }

    @Override
    public List<FetusDTO> convertToEntityAttribute(String json) {
        if (json == null) return null;
        try {
            return mapper.readValue(
                    json,
                    mapper.getTypeFactory().constructCollectionType(List.class, FetusDTO.class)
            );
        } catch (Exception e) {
            throw new RuntimeException("Error converting JSON to breakSlots", e);
        }
    }

}
