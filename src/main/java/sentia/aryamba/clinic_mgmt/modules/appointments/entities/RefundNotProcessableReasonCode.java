package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

@Getter
@AllArgsConstructor
public enum RefundNotProcessableReasonCode {
    AMOUNT_TOO_LOW("AMOUNT_TOO_LOW"),
    GATEWAY_UNAVAILABLE("GATEWAY_UNAVAILABLE"),
    TRANSACTION_TOO_OLD("TRANSACTION_TOO_OLD");

    private final String value;

    // Static map for O(1) lookup
    private static final Map<String, RefundNotProcessableReasonCode> ENUM_MAP;

    static {
        Map<String, RefundNotProcessableReasonCode> map = new HashMap<>();
        for (RefundNotProcessableReasonCode instance : RefundNotProcessableReasonCode.values()) {
            // Using uppercase key to ensure case-insensitive safety if needed
            map.put(instance.getValue().toUpperCase(), instance);
        }
        ENUM_MAP = Collections.unmodifiableMap(map);
    }

    public static RefundNotProcessableReasonCode fromCode(String code) {
        if (code == null) {
            return null;
        }
        return ENUM_MAP.get(code.toUpperCase());
    }
}