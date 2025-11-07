package sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants;

public final class PermissionIds {

    private PermissionIds() {
    }

    // PERMISSION GROUPS
    public static final String GROUP_ADMINISTRATION = "ADMINISTRATION";
    public static final String GROUP_ONLINE_APPOINTMENT_MANAGEMENT = "ONLINE_APPOINTMENT_MANAGEMENT";
    public static final String GROUP_PATIENT_MANAGEMENT = "PATIENT_MANAGEMENT";
    public static final String GROUP_ROLE_MANAGEMENT = "ROLE_MANAGEMENT";
    public static final String GROUP_STAFF_MANAGEMENT = "STAFF_MANAGEMENT";

    // ADMINISTRATION
    public static final String FACILITY_SETTINGS = "FACILITY_SETTINGS";
    public static final String EMAIL_CONFIGURATION = "EMAIL_CONFIGURATION";
    public static final String EMAIL_TEMPLATES = "EMAIL_TEMPLATES";
    public static final String SMS_CONFIGURATION = "SMS_CONFIGURATION";
    public static final String SMS_TEMPLATES = "SMS_TEMPLATES";
    public static final String WHATSAPP_CONFIGURATION = "WHATSAPP_CONFIGURATION";
    public static final String WHATSAPP_TEMPLATES = "WHATSAPP_TEMPLATES";

    // ONLINE APPOINTMENT MANAGEMENT
    public static final String CREATE_ONLINE_APPOINTMENT = "CREATE_ONLINE_APPOINTMENT";
    public static final String RESCHEDULE_ONLINE_APPOINTMENT = "RESCHEDULE_ONLINE_APPOINTMENT";
    public static final String CANCEL_ONLINE_APPOINTMENT = "CANCEL_ONLINE_APPOINTMENT";
    public static final String VIEW_ALL_APPOINTMENTS = "VIEW_ALL_APPOINTMENTS";

    // PATIENT MANAGEMENT
    public static final String VIEW_PATIENT_LIST = "VIEW_PATIENT_LIST";
    public static final String VIEW_PATIENT_DETAILS = "VIEW_PATIENT_DETAILS";
    public static final String CREATE_PATIENT = "CREATE_PATIENT";
    public static final String EDIT_PATIENT = "EDIT_PATIENT";
    public static final String DELETE_PATIENT = "DELETE_PATIENT";
    public static final String VIEW_PATIENT_MEDICAL_RECORDS = "VIEW_PATIENT_MEDICAL_RECORDS";
    public static final String EDIT_PATIENT_MEDICAL_RECORDS = "EDIT_PATIENT_MEDICAL_RECORDS";

    // ROLE MANAGEMENT
    public static final String CREATE_ROLE = "CREATE_ROLE";
    public static final String EDIT_ROLE = "EDIT_ROLE";
    public static final String VIEW_ROLE = "VIEW_ROLE";
    public static final String DEACTIVATE_ACTIVATE_ROLE = "DEACTIVATE_ACTIVATE_ROLE";

    // STAFF MANAGEMENT
    public static final String CREATE_STAFF = "CREATE_STAFF";
    public static final String EDIT_STAFF = "EDIT_STAFF";
    public static final String DEACTIVATE_ACTIVATE_STAFF = "DEACTIVATE_ACTIVATE_STAFF";
    public static final String ADD_DOCTOR_AVAILABILITY = "ADD_DOCTOR_AVAILABILITY";
    public static final String EDIT_DOCTOR_AVAILABILITY = "EDIT_DOCTOR_AVAILABILITY";
    public static final String VIEW_DOCTOR_AVAILABILITY = "VIEW_DOCTOR_AVAILABILITY";
}