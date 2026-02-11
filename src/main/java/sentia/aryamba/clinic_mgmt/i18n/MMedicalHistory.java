package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MMedicalHistory  implements Msg{

    patient_id_required("Patient ID is required."),
    get_patientmedicalhistory_details_failed_title("Patient Medical History Not Found"),
    get_patientmedicalhistory_details_failed_details("The patient  Medical History details you are looking for could not be found."),

    get_patientcurrentmedication_details_failed_title("Patient Current Medication Not Found"),
    get_patientcurrentmedication_details_failed_details("The patient  Current Medication details you are looking for could not be found."),


    create_patientmedicalhistory_failed_title("Create Patient  Medical History Failed"),
    update_patientmedicalhistory_failed_title("Update Patient  Medical History Failed"),

    patientmedicalhistory_not_found_title("Patient  Medical History Not Found"),
    patientmedicalhistory_not_found_details("The requested patient  Medical History could not be found."),
    upsert_patientmedicalhistory_hospital_no_conflict_details("Patient Medical History already exits!"),;

    public static final String PREFIX = "medicalhistory-mgmt.";

    @Getter
    private final String value;

    MMedicalHistory(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
