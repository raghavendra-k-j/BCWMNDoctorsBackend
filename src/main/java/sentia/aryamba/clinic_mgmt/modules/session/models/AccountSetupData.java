package sentia.aryamba.clinic_mgmt.modules.session.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccountSetupData {

    private String name;
    private Boolean setupCompleted;
    private UserType userType;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long staffId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long patientId;

    private Boolean isTokenExpired;

    // Masked Details for Resend Options
    private String maskedEmail;
    private String maskedPhone;
    private String maskedWhatsApp;
}