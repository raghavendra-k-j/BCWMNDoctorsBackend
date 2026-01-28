package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MDoctorAvailability  implements Msg {
    doctorid_required("Doctor Id is required"),
    get_doctor_availability_failed_title("Availablity Not Found"),

    common_doctor_availability_not_active_title("Doctor availability Not Active"),
    common_doctor_availability_not_active_detail("Doctor availability account is not active."),

    create_doctor_availability_failed_title("Create Doctor Availability Failed"),
    update_doctor_availability_failed_title("Update Doctor Availability Failed"),



    doctoravailability_exists_for_selecteddates_details("The Doctor Availability exists for selected dates"),
    get_doctor_availability_failed_details("The availability details you are looking for could not be found.");

    public static final String PREFIX = "doctor_availability.";

    @Getter
    private final String value;

    MDoctorAvailability(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
    }
