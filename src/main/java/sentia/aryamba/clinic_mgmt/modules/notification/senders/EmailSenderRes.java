package sentia.aryamba.clinic_mgmt.modules.notification.senders;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response object for email sending operation.
 * Code Review: COMPLETED
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailSenderRes {

    /**
     * Indicates whether the email was sent successfully.
     */
    private boolean success;

    /**
     * Creates a successful response.
     *
     * @return EmailSenderRes with success = true
     */
    public static EmailSenderRes success() {
        return EmailSenderRes.builder()
                .success(true)
                .build();
    }

    /**
     * Creates a failure response.
     *
     * @return EmailSenderRes with success = false
     */
    public static EmailSenderRes failure() {
        return EmailSenderRes.builder()
                .success(false)
                .build();
    }
}
