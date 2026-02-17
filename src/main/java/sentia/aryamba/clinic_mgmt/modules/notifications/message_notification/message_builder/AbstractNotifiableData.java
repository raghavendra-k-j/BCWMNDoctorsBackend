package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

// [Important]
// The class should be extended to the Entity or class , which needs to be used as Source Value for the Notification
@SuperBuilder
@Getter
public abstract class AbstractNotifiableData {

    protected String appName;
    protected String appUrl;
    protected String supportPhoneNo;
    protected String apptBookingNo;

    protected AbstractNotifiableData() {
        this.appName = "WMN Doctors";
        this.appUrl = "wmnhealthcareservices.com";
        this.supportPhoneNo = "+919787877777";
        this.apptBookingNo = "+918069207100, +919741992186";
    }
}
