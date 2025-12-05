package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO used in meeting screen to show the doctor information
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingDoctorInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String phone;
    private String profilePictureUrl;
    private Boolean showProfilePicture;
    private String speciality;
    private Integer yearsOfExperience;
}
