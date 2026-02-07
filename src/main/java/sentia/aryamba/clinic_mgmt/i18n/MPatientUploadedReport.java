package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MPatientUploadedReport implements Msg {

    patient_uploaded_report_id_required("patient uploaded report ID is required."),
    patient_id_required("patient ID is required."),

    get_patient_uploaded_report_details_failed_title("patient uploaded report Not Found"),
    get_patient_uploaded_report_details_failed_details("The patient uploaded report details you are looking for could not be found."),

    create_patient_uploaded_report_failed_title("Create patient uploaded report Failed"),
    update_patient_uploaded_report_failed_title("Update patient uploaded report Failed"),

    patient_uploaded_report_not_found_title("patient uploaded report Not Found"),
    patient_uploaded_report_not_found_details("The requested patient uploaded report could not be found."),
    patient_uploaded_report_inactive_title("patient uploaded report Inactive"),
    patient_uploaded_report_inactive_details("The requested patient uploaded report is marked as inactive."),

    upsert_patient_uploaded_report_hospital_no_conflict_details("The ID provided is already associated with another patient uploaded report."),
    upsert_patient_uploaded_report_email_conflict_details("The email provided is already associated with another patient uploaded report."),
    upsert_patient_uploaded_report_phone_conflict_details("The phone number provided is already associated with another patient uploaded report."),
    update_profile_picture_failed_title("Couldn't Update Profile Picture"),
    remove_profile_picture_failed_title("Couldn't Remove Profile Picture");

    public static final String PREFIX = "patient uploaded report-uploaded-report.";

    @Getter
    private final String value;

    MPatientUploadedReport(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
