package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Represents the verification state of a phone number. */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneVerificationState {
    private String phone;
    private Boolean isVerified;
    private Boolean isSkipped;
    private LocalDateTime skippedAt;
}
