package sentia.aryamba.clinic_mgmt.modules.notification.constants;

public final class MessagingTemplateConst {

    private MessagingTemplateConst() {
    }

    // Table name
    public static final String TBL_NAME = "messaging_template";

    // Column names
    public static final String COL_TEMPLATE_ID = "template_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_TEMPLATE_KEY = "template_key";
    public static final String COL_SUBJECT = "subject";
    public static final String COL_CONTENT = "content";

    // Length Constants
    public static final int TEMPLATE_KEY_MAX_LEN = 120;
}
