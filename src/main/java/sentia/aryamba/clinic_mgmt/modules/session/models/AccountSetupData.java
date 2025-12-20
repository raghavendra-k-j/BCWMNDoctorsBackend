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

    private String name;
    private Boolean setupCompleted;
    private UserType userType;
    private Boolean isTokenExpired;

    // Masked Details for Resend Options
    private String maskedEmail;
    private String maskedPhone;
    private String maskedWhatsApp;
}