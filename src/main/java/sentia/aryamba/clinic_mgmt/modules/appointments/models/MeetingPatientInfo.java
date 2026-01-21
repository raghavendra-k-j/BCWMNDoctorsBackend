package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO used in meeting screen to show the patient information
 * */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingPatientInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private String patientId;
    private String name;
    private String email;
    private String phone;
    private String phoneSecondary;
    private String profilePictureUrl;
}
