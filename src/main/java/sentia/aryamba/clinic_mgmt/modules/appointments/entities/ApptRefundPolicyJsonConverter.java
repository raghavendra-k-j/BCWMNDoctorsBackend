package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRefundPolicy;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRefundPolicyType;

import java.io.IOException;

@Converter(autoApply = false)
public class ApptRefundPolicyJsonConverter implements AttributeConverter<ApptRefundPolicy, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Override
    public String convertToDatabaseColumn(ApptRefundPolicy attribute) {
        if (attribute == null) {
            return "{}";
        }
        validate(attribute, true);
        try {
            return MAPPER.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize ApptRefundPolicy to JSON", e);
        }
    }

    @Override
    public ApptRefundPolicy convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return new ApptRefundPolicy();
        }
        try {
            ApptRefundPolicy policy = MAPPER.readValue(dbData, ApptRefundPolicy.class);
            validate(policy, false);
            return policy;
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to deserialize JSON to ApptRefundPolicy", e);
        }
    }

    private void validate(ApptRefundPolicy policy, boolean allowEmptyObject) {
        if (policy == null) {
            if (allowEmptyObject) {
                return;
            }
            throw new IllegalArgumentException("ApptRefundPolicy cannot be null.");
        }

        if (policy.getType() == null) {
            if (allowEmptyObject
                    && policy.getRefundPercentage() == null
                    && policy.getAbsorbPgFee() == null) {
                return;
            }
            if (!allowEmptyObject
                    && policy.getRefundPercentage() == null
                    && policy.getAbsorbPgFee() == null) {
                return;
            }
            throw new IllegalArgumentException("Refund policy type is required for non-empty policy objects.");
        }

        if (ApptRefundPolicyType.FIXED_PERCENTAGE.equals(policy.getType())) {
            if (policy.getRefundPercentage() == null) {
                throw new IllegalArgumentException("refundPercentage is required for FIXED_PERCENTAGE policy.");
            }
            if (policy.getRefundPercentage() < 0 || policy.getRefundPercentage() > 100) {
                throw new IllegalArgumentException("refundPercentage must be in range [0,100].");
            }
            if (policy.getAbsorbPgFee() == null) {
                throw new IllegalArgumentException("absorbPgFee is required for FIXED_PERCENTAGE policy.");
            }
            return;
        }

        if (policy.getRefundPercentage() != null || policy.getAbsorbPgFee() != null) {
            throw new IllegalArgumentException("refundPercentage and absorbPgFee are allowed only for FIXED_PERCENTAGE policy.");
        }
    }
}
