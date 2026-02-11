package sentia.aryamba.clinic_mgmt.modules.messagingchannel.constants;

/**
 * Constants for Messaging Channel Master table.
 */
public class MessagingChannelConst {

    // Table Name
    public static final String TBL_MESSAGING_CHANNEL_MASTER = "messaging_channel_master";

    // Primary Key
    public static final String COL_MESSAGING_CHANNEL_ID = "messaging_channel_id";

    // Identification
    public static final String COL_CHANNEL_CODE = "channel_code";
    public static final String COL_CHANNEL_NAME = "channel_name";
    public static final String COL_DESCRIPTION = "description";

    // SMS Configuration
    public static final String COL_SMS_ENABLED = "sms_enabled";
    public static final String COL_SMS_TEMPLATE_ID = "sms_template_id";

    // WhatsApp Configuration
    public static final String COL_WHATSAPP_ENABLED = "whatsapp_enabled";
    public static final String COL_WHATSAPP_TEMPLATE_NAME = "whatsapp_template_name";

    // Email Configuration
    public static final String COL_EMAIL_ENABLED = "email_enabled";
    public static final String COL_EMAIL_TEMPLATE_PATH = "email_template_path";

    // Template Parameters
    public static final String COL_TEMPLATE_PARAMS_PATH = "template_params_path";

    // Data Length Constants
    public static final int CHANNEL_CODE_MAX_LEN = 50;
    public static final int CHANNEL_NAME_MAX_LEN = 100;
    public static final int TEMPLATE_ID_MAX_LEN = 100;
    public static final int TEMPLATE_NAME_MAX_LEN = 100;
    public static final int TEMPLATE_PATH_MAX_LEN = 200;
}
