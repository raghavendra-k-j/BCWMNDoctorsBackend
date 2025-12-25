package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MObstetricHistory implements Msg{

    patient_id_required("Patient ID is required."),
    get_patientObstetrichistory_details_failed_title("Patient Obstetric History Not Found"),
    get_patientObstetrichistory_details_failed_details("The patient  Obstetric History details you are looking for could not be found."),

    create_patientObstetrichistory_failed_title("Create Patient  Obstetric History Failed"),
    update_patientObstetrichistory_failed_title("Update Patient  Obstetric History Failed"),

    patientObstetrichistory_not_found_title("Patient  Obstetric History Not Found"),
    patientObstetrichistory_not_found_details("The requested patient  Obstetric History could not be found."),

    patientpregnancyyear_bf_dob_title("Pregnancy Year can't be before DOB"),
    patientpregnancyyear_bf_dob_details("Patient's Pregnancy Year can't be before DOB."),

    upsert_patientObstetrichistory_hospital_no_conflict_details("Patient Obstetric History already exits!"),;

    public static final String PREFIX = "Obstetrichistory-mgmt.";

    @Getter
    private final String value;

    MObstetricHistory(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}

