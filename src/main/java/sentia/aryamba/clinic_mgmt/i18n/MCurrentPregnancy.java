package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MCurrentPregnancy implements Msg {

    patientpregnancy_id_required("Patient ID is required."),
    get_patientpregnancy_details_failed_title("Patient Pregnancy Not Found"),
    get_patientpregnancy_details_failed_details("The pregnancy  Pregnancy details you are looking for could not be found."),

    create_patientpregnancy_failed_title("Create Patient pregnancy Failed"),
    update_patientpregnancy_failed_title("Update Patient pregnancy Failed"),

    patientpregnancy_not_found_title("Patient pregnancy Not Found"),
    patientpregnancy_not_found_details("The requested patient pregnancy could not be found."),
    upsert_patientpregnancy_hospital_no_conflict_details("The pregnancy number provided is already exists"),;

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
