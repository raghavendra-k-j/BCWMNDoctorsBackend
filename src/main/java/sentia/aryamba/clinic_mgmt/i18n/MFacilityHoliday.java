package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MFacilityHoliday implements Msg {
    get_faciityholiday_failed_title("Facility Unavailability Not Found"),
    get_faciityholiday_failed_details("The Facility Unavailability details you are looking for could not be found."),

    create_facility_holiday_failed_title("Create Facility Unavailability Failed"),
    update_facility_holiday_failed_title("Update Facility Unavailability Failed"),

    facilityholiday_already_deleted("The Facility Unavailability already deleted"),

    facilityholiday_can_not_be_deleted("Cannot delete facility unavailability for past dates."),

    faciityholiday_exists_for_selecteddates_details("The Facility Unavailability exists for selected dates");


    public static final String PREFIX = "facility_unavailability.";

    @Getter
    private final String value;

    MFacilityHoliday(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
