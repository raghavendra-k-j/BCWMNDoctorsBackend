package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MPatientMgmt implements Msg {

    patient_id_required("Patient ID is required."),
    get_patient_details_failed_title("Patient Not Found"),
    get_patient_details_failed_details("The patient details you are looking for could not be found."),

    create_patient_failed_title("Create Patient Failed"),
    update_patient_failed_title("Update Patient Failed"),

    patient_not_found_title("Patient Not Found"),
    patient_not_found_details("The requested patient could not be found."),
    patient_inactive_title("Patient Inactive"),
    patient_inactive_details("The requested patient is marked as inactive."),

    upsert_patient_hospital_no_conflict_details("The hospital number provided is already associated with another patient."),
    upsert_patient_email_conflict_details("The email provided is already associated with another patient."),
    upsert_patient_phone_conflict_details("The phone number provided is already associated with another patient."),
    update_profile_picture_failed_title("Couldn't Update Profile Picture"),
    remove_profile_picture_failed_title("Couldn't Remove Profile Picture"),


    //#region Common Patient Errors
    common_patient_not_found_title("Patient Not Found"),
    common_patient_not_found_details("Patient does not exist."),

    common_patient_not_active_title("Patient Not Active"),
    common_patient_not_active_detail("Patient account is not active."),

    common_self_patient_not_found_title("Account Not Found"),
    common_self_patient_not_found_details("Your account does not exist."),

    common_self_patient_not_active_title("Account Not Active"),
    common_self_patient_not_active_detail("Your account is not active."),
    //#endregion
    ;

    public static final String PREFIX = "patient-mgmt.";

    @Getter
    private final String value;

    MPatientMgmt(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}