package sentia.aryamba.clinic_mgmt.modules.verification.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

/**
 * Response after initiating a verification request.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitiateVerificationRes {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long verificationId;

    private String maskedEmail;

    private String maskedPhone;

    private PhoneOtpChannel phoneOtpChannel;
}
