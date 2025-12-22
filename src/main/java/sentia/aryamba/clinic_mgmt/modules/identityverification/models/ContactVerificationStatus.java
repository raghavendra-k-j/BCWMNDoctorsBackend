package sentia.aryamba.clinic_mgmt.modules.identityverification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactVerificationStatus {
    // Email verification
    private Boolean emailVerificationEnabled;
    private Boolean emailVerificationRequired;
    private Boolean emailVerified;

    // Phone verification
    private Boolean phoneVerificationEnabled;
    private Boolean phoneVerificationRequired;
    private Boolean phoneVerified;
}
