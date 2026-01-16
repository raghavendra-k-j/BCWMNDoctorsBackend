package sentia.aryamba.clinic_mgmt.modules.patientmgmt.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.RiskDTO;

import java.util.List;

@Converter
public class RiskConverter implements AttributeConverter<List<RiskDTO>, String> {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(List<RiskDTO> breakSlots) {
        if (breakSlots == null) return null;
        try {
            return mapper.writeValueAsString(breakSlots);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting breakSlots to JSON", e);
        }
    }

    @Override
    public List<RiskDTO> convertToEntityAttribute(String json) {
        if (json == null) return null;
        try {
            return mapper.readValue(
                    json,
                    mapper.getTypeFactory().constructCollectionType(List.class, RiskDTO.class)
            );
        } catch (Exception e) {
            throw new RuntimeException("Error converting JSON to Risk", e);
        }
    }

}