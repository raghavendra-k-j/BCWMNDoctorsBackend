package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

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
public class PhoneVerificationPolicy {

    /***
     * Weather phone verification is enabled or not
     * If not enabled, users won't be prompted for phone verification during account setup
     * */
    private Boolean enabled;

    /***
     * Weather phone verification is required or not
     * If required, users must verify their phone to complete account setup
     * If not required, users can skip phone verification during account setup
     * */
    private Boolean required;

    /***
     * List of OTP channels available for phone verification
     * */
    private List<PhoneOtpChannel> otpChannels;

    /**
     * Default OTP channel for phone verification
     * */
    private PhoneOtpChannel defaultOtpChannel;

    /***
     * Interval in seconds before a new OTP can be requested for phone verification
     * */
    private Integer otpResentIntervalSeconds;


}
