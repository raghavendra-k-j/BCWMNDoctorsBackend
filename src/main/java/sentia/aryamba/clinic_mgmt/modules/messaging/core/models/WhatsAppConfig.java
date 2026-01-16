package sentia.aryamba.clinic_mgmt.modules.messaging.core.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Configuration for WhatsApp channel.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WhatsAppConfig {

    /** API key for WhatsApp service provider. */
    private String apiKey;
}
