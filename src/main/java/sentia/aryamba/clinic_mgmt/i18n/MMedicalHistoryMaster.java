package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MMedicalHistoryMaster implements Msg  {


    medicalhistorymaster_inactive_title("Medical History Master Inactive"),
    medicalhistorymaster_inactive_details("The requested  Medical History Master data is marked as inactive."),

    medicalhistorymaster_data_exists("Entered Name exists for the selected Category in Medical History Master"),

    create_medicalhistorymaster_failed_title("Create Medical History Master Failed"),
    update_medicalhistorymaster_failed_title("Update Medical History Master Failed"),


    get_medicalhistorymaster_details_failed_title(" Medical History Master Not Found"),
    get_medicalhistorymaster_details_failed_details("The  Medical History Master details you are looking for could not be found.");


    public static final String PREFIX = "medical history-master.";

    @Getter
    private final String value;

    MMedicalHistoryMaster(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
