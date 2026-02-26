package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants;

/**
 * Constants for patient_med_history table.
 * <p>
 * Code Review: COMPLETED
 */
public class PatientMedHistoryConst {

    // Table Name
    public static final String TBL_PATIENT_MED_HISTORY = "patient_med_history";

    // Primary Key
    public static final String COL_PATIENT_MED_HISTORY_ID = "patient_med_history_id";

    // Foreign Keys
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_MED_HISTORY_MASTER_ID = "med_history_master_id";

    // Business Columns
    public static final String COL_VISIT_CATEGORY = "visit_category";
    public static final String COL_VISIT_ID = "visit_id";
    public static final String COL_PREGNANCY_EPISODE_ID = "pregnancy_episode_id";
    public static final String COL_PMDH_TEXT_VALUE = "pmdh_text_value";
    public static final String COL_PMDH_SINCE = "pmdh_since";
    public static final String COL_PMDH_NOTES = "pmdh_notes";
    public static final String COL_PMED_IS_RISK = "pmed_is_risk";
    public static final String COL_PMED_PLAN_OF_MANAGEMENT = "pmed_plan_of_management";

    // Length Constants
    public static final int TEXT_VALUE_MAX_LEN = 500;
    public static final int SINCE_MAX_LEN = 255;
    public static final int NOTES_MAX_LEN = 500;
    public static final int PLAN_OF_MANAGEMENT_MAX_LEN = 500;
}
