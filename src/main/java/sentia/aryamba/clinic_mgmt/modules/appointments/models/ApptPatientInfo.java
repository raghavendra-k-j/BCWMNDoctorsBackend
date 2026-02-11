package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dto representing patient information in an appointment.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptPatientInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private String patientId;
    private String hospitalNo;
    private String salutation;
    private String name;
    private String profilePictureUrl;
    private String phone;
    private String email;


}
