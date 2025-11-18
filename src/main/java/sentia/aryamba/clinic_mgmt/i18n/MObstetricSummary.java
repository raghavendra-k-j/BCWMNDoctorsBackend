package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MObstetricSummary implements Msg{

    patient_id_required("Patient ID is required."),
    get_patientobstetricsummary_details_failed_title("Patient Obstetric Summary Not Found"),
    get_patientobstetricsummary_details_failed_details("The patient  Obstetric Summary details you are looking for could not be found."),

    create_patientobstetricsummary_failed_title("Create Patient  Obstetric Summary Failed"),
    update_patientobstetricsummary_failed_title("Update Patient Obstetric Summary Failed"),

    patientobstetricsummary_not_found_title("Patient  Obstetric Summary Not Found"),
    patientobstetricsummary_not_found_details("The requested patient  Obstetric Summary could not be found."),
    upsert_patientobstetricsummary_hospital_no_conflict_details("The hospital number provided is already associated with another patient  Obstetric Summary."),;

    public static final String PREFIX = "obstetricsummary-mgmt.";

    @Getter
    private final String value;

    MObstetricSummary(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}

