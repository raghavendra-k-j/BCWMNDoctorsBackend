package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.enums.OtpDeliveryChannel;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountSetupVerificationInitReq {

    @NotBlank
    private String accountSetupId;

    /**
     * Step returned from the client side for double-checking that the server and client is in sync.
     */
    @NotNull
    private AccountSetupStep currentStep;


    /**
     * For primary step, this is null or if even it is provided by the client,
     * It will be ignored by the server and server uses the identifier provided during the account setup initiation.
     * This is to prevent any tampering of the identifier for the primary verification step.
     * For secondary step, this is the identifier can be null. If it is not null, server will use this identifier for
     * the secondary verification instead of the identifier provided during the account creation.
     */
    private String identifier;


    /**
     * For email verification, this is always ignored and server will use EMAIL as the otp delivery channel.
     * For phone verification, if this is provided by the client, server will use the provided otp delivery channel.
     * If not provided by the client, server will decide the otp delivery channel based on the configuration.
     */
    private OtpDeliveryChannel otpDeliveryChannel;

}
