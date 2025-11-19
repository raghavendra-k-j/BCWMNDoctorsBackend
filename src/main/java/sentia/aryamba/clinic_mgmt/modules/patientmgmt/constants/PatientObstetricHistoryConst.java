package sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants;

public final class PatientObstetricHistoryConst {

    private PatientObstetricHistoryConst() {}

    // Table Name
    public static final String TBL_PATIENT_OBSTETRIC_HISTORY = "patient_obstetric_history";

    // Column Names
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_YEAR = "year";
    public static final String COL_ANTENATAL = "antenatal";
    public static final String COL_MODE_OF_DELIVERY = "mode_of_delivery";
    public static final String COL_SEX = "sex";
    public static final String COL_WEIGHT = "weight";
    public static final String COL_REMARKS = "remarks";

    // Column Keys
    public static final String FK_PATIENT_OBSTETRIC_HISTORY_PATIENT = "fk_patient_obstetric_history_patient";

}