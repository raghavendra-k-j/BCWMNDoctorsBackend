package sentia.aryamba.clinic_mgmt.modules.notification.models;

import lombok.*;


/**
 * Data class to hold the to recipient details for notifications.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class NotificationRecipient {
    private String email;
    private String phoneNumber;
    private String whatsappNumber;
}
