package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MVisitHistory implements Msg {

    patient_id_required("Patient ID is required."),
    get_patient_visithistory_failed_title("Patient Visit History Not Found"),
    get_patient_visithistory_details_failed_details("The visit history details you are looking for could not be found."),

    create_patient_failed_title("Create Patient visit history Failed"),
    update_patient_failed_title("Update Patient visit history Failed"),

    patient_visit_not_found_title("Patient visit history Not Found"),
    patient_visit_not_found_details("The requested patient visit history could not be found."),
    upsert_visitid_conflict_details("The visit Id provided is already exists for this patient"),
    visit_upsert_common_appt_already_exists("Visit has already been created for this appointment. A visit can only be linked to an appointment once."),

    visit_edit_restricted_after_24hrs("Edit is restriced after 24 hrs."),


    create_visit_failed_title("Failed to create visit"),
    update_visit_failed_title("Failed to update visit")
    ;

    public static final String PREFIX = "visit_history";

    @Getter
    private final String value;

    MVisitHistory(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}

