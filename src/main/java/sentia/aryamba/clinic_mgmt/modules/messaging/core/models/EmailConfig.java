package sentia.aryamba.clinic_mgmt.modules.messaging.core.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Properties;

/**
 * Configuration for Email channel (SMTP settings).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailConfig {

    /** SMTP Host. */
    private String host;

    /** SMTP Port. */
    private int port;

    /** SMTP Username. */
    private String username;

    /** SMTP Password. */
    private String password;

    /** Sender display name (optional). */
    private String fromName;

    /** Protocol (e.g., "smtp", "smtps"). Defaults to "smtp". */
    @Builder.Default
    private String protocol = "smtp";

    /** Additional JavaMail properties (e.g., mail.smtp.auth, mail.smtp.starttls.enable). */
    @Builder.Default
    private Properties properties = new Properties();
}
