package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneVerificationConfig {
    private Integer codeLength;
    private List<PhoneOtpChannel> phoneOtpChannels;
    private PhoneOtpChannel defaultPhoneOtpChannel;
    private Boolean enabled;
    private Boolean required;
}
