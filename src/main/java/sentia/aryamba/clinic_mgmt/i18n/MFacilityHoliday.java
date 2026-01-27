package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MFacilityHoliday implements Msg {
    get_faciityholiday_failed_title("Facility Holiday Not Found"),
    get_faciityholiday_failed_details("The Facility Holiday details you are looking for could not be found."),

    create_facility_holiday_failed_title("Create Facility Holiday Failed"),
    update_facility_holiday_failed_title("Update Facility Holiday Failed"),



    faciityholiday_exists_for_selecteddates_details("The Facility Holiday exists for selected dates");


    public static final String PREFIX = "current_pregnancy.";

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
