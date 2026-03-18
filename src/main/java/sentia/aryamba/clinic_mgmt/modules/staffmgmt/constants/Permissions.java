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

    // Patient Obstetric Profile Management
    public static final String PATIENT_OBSTETRIC_PROFILE_VIEW = "patient_obstetric_profile_view";
    public static final String PATIENT_OBSTETRIC_PROFILE_CREATE = "patient_obstetric_profile_create";
    public static final String PATIENT_OBSTETRIC_PROFILE_EDIT = "patient_obstetric_profile_edit";

    // Gynae Visit Management
    public static final String GYNAE_VISIT_VIEW = "gynae_visit_view";
    public static final String GYNAE_VISIT_CREATE = "gynae_visit_create";
    public static final String GYNAE_VISIT_EDIT = "gynae_visit_edit";
    public static final String GYNAE_VISIT_PRINT = "gynae_visit_print";

    // ANC PNC Management
    public static final String MATERNAL_CARE_VIEW = "maternal_care_view";
    public static final String ANCPNC_VISIT_VIEW = "ancpnc_visit_view";
    public static final String ANCPNC_VISIT_CREATE = "ancpnc_visit_create";
    public static final String ANCPNC_VISIT_EDIT = "ancpnc_visit_edit";
    public static final String ANCPNC_VISIT_PRINT = "ancpnc_visit_print";

    // Obstetric Summary
    public static final String OBSTETRIC_SUMMARY_VIEW = "obstetric_summary_view";
    public static final String OBSTETRIC_SUMMARY_CREATE = "obstetric_summary_create";
    public static final String OBSTETRIC_SUMMARY_EDIT = "obstetric_summary_edit";

    // Obstetric History
    public static final String OBSTETRIC_HISTORY_VIEW = "obstetric_history_view";
    public static final String OBSTETRIC_HISTORY_CREATE = "obstetric_history_create";
    public static final String OBSTETRIC_HISTORY_EDIT = "obstetric_history_edit";

    // ANC PNC Medical History
    public static final String ANCPNC_MEDICAL_HISTORY_VIEW = "ancpnc_medical_history_view";
    public static final String ANCPNC_MEDICAL_HISTORY_UPSERT = "ancpnc_medical_history_upsert";

    // Online Appointments
    public static final String ONLINE_APPOINTMENTS_VIEW = "online_appointments_view";
    public static final String ONLINE_APPOINTMENTS_CREATE = "online_appointments_create";
    public static final String ONLINE_APPOINTMENTS_RESCHEDULE = "online_appointments_reschedule";
    public static final String ONLINE_APPOINTMENTS_CANCEL = "online_appointments_cancel";
    public static final String ONLINE_APPOINTMENTS_COMPLETE = "online_appointments_complete";
    public static final String ONLINE_APPOINTMENTS_MANAGE_EXPIRED = "online_appointments_manage_expired";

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

    // Doctor Availability Management
    public static final String DOCTOR_AVAILABILITY_VIEW = "doctor_availability_view";
    public static final String DOCTOR_AVAILABILITY_CREATE = "doctor_availability_create";
    public static final String DOCTOR_AVAILABILITY_EDIT = "doctor_availability_edit";
    public static final String DOCTOR_AVAILABILITY_DELETE = "doctor_availability_delete";

    // Doctor Unavailability
    public static final String DOCTOR_UNAVAILABILITY_VIEW = "doctor_unavailability_view";
    public static final String DOCTOR_UNAVAILABILITY_CREATE = "doctor_unavailability_create";
    public static final String DOCTOR_UNAVAILABILITY_EDIT = "doctor_unavailability_edit";
    public static final String DOCTOR_UNAVAILABILITY_DELETE = "doctor_unavailability_delete";

    // Patient Reports / Medical Records
    public static final String PATIENT_MEDICAL_RECORDS_VIEW = "patient_medical_records_view";
    public static final String PATIENT_MEDICAL_RECORDS_CREATE = "patient_medical_records_create";
    public static final String PATIENT_MEDICAL_RECORDS_EDIT = "patient_medical_records_edit";
    public static final String PATIENT_MEDICAL_RECORDS_DELETE = "patient_medical_records_delete";

    // Medical History Master Data
    public static final String MASTER_DATA_MEDICAL_HISTORY_VIEW = "master_data_medical_history_view";
    public static final String MASTER_DATA_MEDICAL_HISTORY_CREATE = "master_data_medical_history_create";
    public static final String MASTER_DATA_MEDICAL_HISTORY_EDIT = "master_data_medical_history_edit";
    public static final String MASTER_DATA_MEDICAL_HISTORY_DELETE = "master_data_medical_history_delete";

    // Facility Management
    public static final String FACILITY_SETTINGS_EDIT = "facility_settings_edit";
    public static final String FACILITY_HOLIDAY_VIEW = "facility_holiday_view";
    public static final String FACILITY_HOLIDAY_CREATE = "facility_holiday_create";
    public static final String FACILITY_HOLIDAY_EDIT = "facility_holiday_edit";
    public static final String FACILITY_HOLIDAY_DELETE = "facility_holiday_delete";

    // Branch Management
    public static final String BRANCH_VIEW = "branch_view";
    public static final String BRANCH_CREATE = "branch_create";
    public static final String BRANCH_EDIT = "branch_edit";
    public static final String BRANCH_DEACTIVATE = "branch_deactivate";

    // Patient Overview
    public static final String PATIENT_OVERVIEW_VIEW = "patient_overview_view";
}