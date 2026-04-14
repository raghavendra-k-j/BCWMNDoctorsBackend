package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Represents the verification state of an email address.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmailVerificationState {
    private String email;
    private Boolean isVerified;
    private Boolean isSkipped;
    private LocalDateTime skippedAt;
}
