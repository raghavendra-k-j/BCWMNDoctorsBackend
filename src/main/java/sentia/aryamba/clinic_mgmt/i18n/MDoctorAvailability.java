package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MDoctorAvailability  implements Msg {
    get_patient_details_failed_title("Patient Not Found"),
    get_patient_details_failed_details("The pregnancy details you are looking for could not be found.");

    public static final String PREFIX = "current_pregnancy.";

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
