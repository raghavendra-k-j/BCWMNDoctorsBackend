package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MMedicalHistoryMaster implements Msg  {


    patient_id_required("Patient ID is required."),
    patient_medicalhistorymaster_inactive_title("Patient Medical History Master Inactive"),
    patient_medicalhistorymaster_inactive_details("The requested patient  Medical History Master data is marked as inactive."),

    patient_medicalhistorymaster_not_found_title("Patient Medical History Master Not Found"),
    patient_medicalhistorymaster_not_found_details("The requested patient  Medical History Master data could not be found."),
    get_patient_medicalhistorymaster_details_failed_title("Patient Medical History Master Not Found"),
    get_patient_medicalhistorymaster_details_failed_details("The patient Medical History Master details you are looking for could not be found.");


    public static final String PREFIX = "medical history-master.";

    @Getter
    private final String value;

    MMedicalHistoryMaster(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
