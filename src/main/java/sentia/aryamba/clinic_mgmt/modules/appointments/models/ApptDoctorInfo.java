package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptDoctorInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorId;
    private String salutation;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;
    private Boolean showProfilePicture;
    private String email;
    private String phone;
    private String speciality;
}
