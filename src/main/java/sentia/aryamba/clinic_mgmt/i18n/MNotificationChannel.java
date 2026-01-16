package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MNotificationChannel implements Msg {

    NotificationChannel_code_required("Notification Channel Code is required."),

    NotificationChannel_name_required("NotificationChannel Name is required."),
    get_NotificationChannel_details_failed_title("NotificationChannel Not Found"),
    get_NotificationChannel_details_failed_details("The NotificationChannel details you are looking for could not be found."),

    create_NotificationChannel_failed_title("Create NotificationChannel Failed"),
    update_NotificationChannel_failed_title("Update NotificationChannel Failed"),

    NotificationChannel_not_found_title("NotificationChannel Not Found"),
    NotificationChannel_not_found_details("The requested NotificationChannel could not be found."),
    NotificationChannel_inactive_title("NotificationChannel Inactive"),
    NotificationChannel_inactive_details("The requested NotificationChannel is marked as inactive."),

    upsert_NotificationChannel_hospital_no_conflict_details("The Notification code provided is already associated with another NotificationChannel."),
    upsert_NotificationChannel_email_conflict_details("The email provided is already associated with another NotificationChannel."),
    upsert_NotificationChannel_phone_conflict_details("The phone number provided is already associated with another NotificationChannel."),
    update_profile_picture_failed_title("Couldn't Update Profile Picture"),
    remove_profile_picture_failed_title("Couldn't Remove Profile Picture"),

    deactivate_NotificationChannel_failed_title("Deactivate Failed"),
    deactivate_NotificationChannel_failed_details("Already Deactivated!!");

    public static final String PREFIX = "NotificationChannel-mgmt.";



    @Getter
    private final String value;

    MNotificationChannel(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
