package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MDoctorNonWorkingDays  implements Msg {

    doctor_id_required("Doctor ID is required."),
    get_doctor_details_failed_title("Doctor Non Working days Not Found"),
    get_doctor_details_failed_details("The Doctor Non Working days details you are looking for could not be found."),

    create_doctor_failed_title("Create Doctor Non Working days Failed"),
    update_doctor_failed_title("Update Doctor Non Working days Failed"),

    doctornonworkingdays_can_not_be_deleted("Cannot delete doctor unavailability for past dates."),



    doctor_not_found_title("Doctor Non Working days Not Found"),
    doctor_not_found_details("The requested Doctor Non Working days could not be found."),
    doctorunavailability_exists_for_selecteddates_details("The Doctor Unavailability exists for selected dates"),

    upsert_doctor_noworking_days_details("The Doctor Non Working days number provided is already exists"),;

    public static final String PREFIX = "Doctor_NonWorking_days.";

    @Getter
    private final String value;

    MDoctorNonWorkingDays(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
