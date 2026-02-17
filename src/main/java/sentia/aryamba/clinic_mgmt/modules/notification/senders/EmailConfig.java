package sentia.aryamba.clinic_mgmt.modules.notification.senders;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Properties;

/**
 * Configuration for email sending.
 * Code Review: COMPLETED
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailConfig {

    /**
     * SMTP host.
     */
    private String host;

    /**
     * SMTP port.
     */
    private Integer port;

    /**
     * Username for authentication.
     */
    private String username;

    /**
     * Password for authentication.
     */
    private String password;

    /**
     * Protocol to use (smtp, smtps, etc.). Defaults to smtp.
     */
    private String protocol;

    /**
     * From email address.
     */
    private String fromEmail;

    /**
     * From name (optional).
     */
    private String fromName;

    /**
     * Additional JavaMail properties.
     */
    private Properties properties;
}
