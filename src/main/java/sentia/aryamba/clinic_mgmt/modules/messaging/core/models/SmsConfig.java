package sentia.aryamba.clinic_mgmt.modules.messaging.core.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Configuration for SMS channel.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SmsConfig {

    /** API key for SMS service provider. */
    private String apiKey;
}
