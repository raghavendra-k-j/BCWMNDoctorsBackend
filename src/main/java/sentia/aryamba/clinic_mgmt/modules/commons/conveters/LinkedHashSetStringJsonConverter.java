package sentia.aryamba.clinic_mgmt.modules.commons.conveters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.io.IOException;
import java.util.LinkedHashSet;

@Converter(autoApply = false)
public class LinkedHashSetStringJsonConverter implements AttributeConverter<LinkedHashSet<String>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(LinkedHashSet<String> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize LinkedHashSet<String> to JSON", e);
        }
    }

    @Override
    public LinkedHashSet<String> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return new LinkedHashSet<>();
        }
        try {
            return MAPPER.readValue(
                    dbData,
                    MAPPER.getTypeFactory().constructCollectionType(LinkedHashSet.class, String.class)
            );
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to deserialize JSON to LinkedHashSet<String>", e);
        }
    }
}
