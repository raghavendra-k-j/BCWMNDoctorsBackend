package sentia.aryamba.clinic_mgmt.modules.session.models;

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

    private UserType userType;
    private Long staffId;
    private String patientId;

//    private String name;
//    private Boolean accountSetupCompleted;
//
//    @JsonSerialize(using = ToStringSerializer.class)
//    private Long staffId;
//
//    @JsonSerialize(using = ToStringSerializer.class)
//    private String patientId;
//
//    private Boolean isTokenExpired;
//
//    // Masked Details for Resend Options
//    private String maskedEmail;
//    private String maskedPhone;
//    private String maskedWhatsApp;
}