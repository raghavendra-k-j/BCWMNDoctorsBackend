package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Represents the verification state of a phone number. */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneVerificationState {
    private String phone;
    private Boolean isVerified;
    private Boolean isSkipped;
}