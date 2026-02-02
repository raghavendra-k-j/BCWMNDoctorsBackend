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

    // Pregnancy Management
    public static final String PATIENT_PREGNANCY_VIEW = "patient_pregnancy_view";
    public static final String PATIENT_PREGNANCY_CREATE = "patient_pregnancy_create";
    public static final String PATIENT_PREGNANCY_EDIT = "patient_pregnancy_edit";


    // Gynae Visit Management
    public static final String GYNAE_VISIT_VIEW = "gynae_visit_view";
    public static final String GYNAE_VISIT_CREATE = "gynae_visit_create";
    public static final String GYNAE_VISIT_EDIT = "gynae_visit_edit";
    public static final String GYNAE_VISIT_PRINT = "gynae_visit_print";

    // Online Appointments
    public static final String ONLINE_APPOINTMENTS_VIEW = "online_appointments_view";
    public static final String ONLINE_APPOINTMENTS_CREATE = "online_appointments_create";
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


    // Doctor non workingdays
    public static final String DOCTOR_NONWORKING_DAYS_CREATE = "doctor_unavailability_create";
    public static final String DOCTOR_NONWORKING_DAYS_EDIT = "doctor_unavailability_edit";
    public static final String DOCTOR_NONWORKING_DAYS_DELETE = "doctor_nonworking_days_delete";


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

    // Medical History Master
    public static final String MEDICAL_HISTORY_MASTER_CREATE = "master_data_medical_history_create";
    public static final String MEDICAL_HISTORY_MASTER_EDIT = "master_data_medical_history_edit";
    public static final String MEDICAL_HISTORY_MASTER_DELETE = "master_data_medical_history_delete";

    //#region Facility Management
    //Code Review: COMPLETED
    public static final String FACILITY_SETTINGS_EDIT = "facility_settings_edit";
    public static final String FACILITY_HOLIDAY_VIEW = "facility_holiday_view";
    public static final String FACILITY_HOLIDAY_CREATE = "facility_holiday_create";
    public static final String FACILITY_HOLIDAY_EDIT = "facility_holiday_edit";
    public static final String FACILITY_HOLIDAY_DELETE = "facility_holiday_delete";
    //#endregion


    //#region Branch Management
    //Code Review: COMPLETED
    public static final String BRANCH_VIEW = "branch_view";
    public static final String BRANCH_CREATE = "branch_create";
    public static final String BRANCH_EDIT = "branch_edit";
    public static final String BRANCH_DEACTIVATE = "branch_deactivate";
    //#endregion

}
