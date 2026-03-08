package sentia.aryamba.clinic_mgmt.modules.notification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * Data class to hold the to recipient details for notifications.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class NotificationRecipient {
    private String email;
    private String phoneNumber;
    private String whatsappNumber;
}
