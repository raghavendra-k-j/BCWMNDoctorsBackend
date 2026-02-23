package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants;

/**
 * Constants for patient_med_history_option table.
 * <p>
 * Code Review: COMPLETED
 */
public class PatientMedicalHistoryOptionConst {

    // Table Name
    public static final String TBL_PATIENT_MED_HISTORY_OPTION = "patient_med_history_option";

    // Primary Key
    public static final String COL_PATIENT_MED_HISTORY_OPTION_ID = "patient_med_history_option_id";

    // Foreign Keys
    public static final String COL_MED_HISTORY_MASTER_OPTION_ID = "med_history_master_option_id";
    public static final String COL_PATIENT_MED_HISTORY_ID = "patient_med_history_id";
}
