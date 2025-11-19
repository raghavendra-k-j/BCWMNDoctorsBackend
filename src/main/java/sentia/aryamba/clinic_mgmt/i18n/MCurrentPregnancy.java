package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MCurrentPregnancy implements Msg {

    patient_id_required("Patient ID is required."),
    get_patient_details_failed_title("Patient Not Found"),
    get_patient_details_failed_details("The pregnancy details you are looking for could not be found."),

    create_patient_failed_title("Create Patient pregnancy Failed"),
    update_patient_failed_title("Update Patient pregnancy Failed"),

    patient_not_found_title("Patient pregnancy Not Found"),
    patient_not_found_details("The requested patient pregnancy could not be found."),
    upsert_patient_hospital_no_conflict_details("The pregnancy number provided is already exists"),;

    public static final String PREFIX = "current_pregnancy.";

    @Getter
    private final String value;

    MCurrentPregnancy(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
