package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

/**
 * Permission identifiers used across the application.
 */
public final class Permissions {

	private Permissions() {
		// utility class
	}

	// Patient Management
	public static final String PATIENT_VIEW = "patient_view";
	public static final String PATIENT_CREATE = "patient_create";
	public static final String PATIENT_EDIT = "patient_edit";
	public static final String PATIENT_DEACTIVATE = "patient_deactivate";

	// Online Appointments
	public static final String ONLINE_APPOINTMENTS_VIEW = "online_appointments_view";
	public static final String ONLINE_APPOINTMENTS_CREATE = "online_appointments_create";
	public static final String ONLINE_APPOINTMENTS_EDIT = "online_appointments_edit";
	public static final String ONLINE_APPOINTMENTS_RESCHEDULE = "online_appointments_reschedule";
	public static final String ONLINE_APPOINTMENTS_CANCEL = "online_appointments_cancel";
	public static final String ONLINE_APPOINTMENTS_COMPLETE = "online_appointments_complete";

	// Staff Management
	public static final String STAFF_VIEW = "staff_view";
	public static final String STAFF_CREATE = "staff_create";
	public static final String STAFF_EDIT = "staff_edit";
	public static final String STAFF_DEACTIVATE = "staff_deactivate";

	// Role Management
	public static final String ROLE_VIEW = "role_view";
	public static final String ROLE_CREATE = "role_create";
	public static final String ROLE_EDIT = "role_edit";
	public static final String ROLE_DEACTIVATE = "role_deactivate";

	// Facility Settings
	public static final String FACILITY_SETTINGS_VIEW = "facility_settings_view";
	public static final String FACILITY_SETTINGS_EDIT = "facility_settings_edit";

	// Email Settings & Templates
	public static final String EMAIL_CONFIG_VIEW = "email_config_view";
	public static final String EMAIL_CONFIG_EDIT = "email_config_edit";
	public static final String EMAIL_TEMPLATE_VIEW = "email_template_view";
	public static final String EMAIL_TEMPLATE_CREATE = "email_template_create";
	public static final String EMAIL_TEMPLATE_EDIT = "email_template_edit";

	// SMS Settings & Templates
	public static final String SMS_CONFIG_VIEW = "sms_config_view";
	public static final String SMS_CONFIG_EDIT = "sms_config_edit";
	public static final String SMS_TEMPLATE_VIEW = "sms_template_view";
	public static final String SMS_TEMPLATE_CREATE = "sms_template_create";
	public static final String SMS_TEMPLATE_EDIT = "sms_template_edit";

	// WhatsApp Settings & Templates
	public static final String WHATSAPP_CONFIG_VIEW = "whatsapp_config_view";
	public static final String WHATSAPP_CONFIG_EDIT = "whatsapp_config_edit";
	public static final String WHATSAPP_TEMPLATE_VIEW = "whatsapp_template_view";
	public static final String WHATSAPP_TEMPLATE_CREATE = "whatsapp_template_create";
	public static final String WHATSAPP_TEMPLATE_EDIT = "whatsapp_template_edit";


    // Doctor non workingdays
    public static final String DOCTOR_NONWORKING_DAYS_CREATE = "doctor_unavailability_create";
    public static final String DOCTOR_NONWORKING_DAYS_EDIT = "doctor_unavailability_edit";
    public static final String DOCTOR_NONWORKING_DAYS_DELETE = "doctor_nonworking_days_delete";

    // Facility Holiday
    public static final String FACILITY_HOLIDAY_CREATE = "facility_holiday_create";
    public static final String FACILITY_HOLIDAY_EDIT = "facility_holiday_edit";
    public static final String FACILITY_HOLIDAY_DELETE = "facility_holiday_delete";

    // Doctor Availability
    public static final String DOCTOR_AVAILABILITY_CREATE = "doctor_availability_create";
    public static final String DOCTOR_AVAILABILITY_EDIT = "doctor_availability_edit";
    public static final String DOCTOR_AVAILABILITY_DELETE = "doctor_availability_delete";

    // visit
    public static final String VISIT_CREATE = "visit_create";
    public static final String VISIT_EDIT = "visit_edit";


    // patient report upload
    public static final String REPORT_CREATE = "report_create";
    public static final String REPORT_EDIT = "report_edit";
    public static final String REPORT_DEACTIVATE = "report_delete";

    // Notification channel
    public static final String NOTIFICATION_CHANNEL_CREATE = "notification_channel_create";
    public static final String NOTIFICATION_CHANNEL_EDIT = "notification_channel_edit";
    public static final String NOTIFICATION_CHANNEL_DEACTIVATE = "notification_channel_deactivate";

    // Facility
    public static final String FACILITY_VIEW = "facility_view";
    public static final String FACILITY_CREATE = "facility_create";
    public static final String FACILITY_EDIT = "facility_edit";
    public static final String FACILITY_DEACTIVATE = "facility_deactivate";

    // Medical History Master
    public static final String MEDICAL_HISTORY_MASTER_CREATE = "medical_history_master_create";
    public static final String  MEDICAL_HISTORY_MASTER_EDIT = "medical_history_master_edit";
    public static final String  MEDICAL_HISTORY_MASTER_DELETE = "medical_history_master_delete";

    // Branch
    // Code Review: COMPLETED
    public static final String BRANCH_VIEW = "branch_view";
    public static final String BRANCH_CREATE = "branch_create";
    public static final String BRANCH_EDIT = "branch_edit";
    public static final String BRANCH_DEACTIVATE = "branch_deactivate";

}
