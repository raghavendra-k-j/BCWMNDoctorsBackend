package sentia.aryamba.clinic_mgmt.modules.verification.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.OTPSessionResponse;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationRequest;
import sentia.aryamba.clinic_mgmt.modules.verification.services.VerificationService;

@RestController
@RequestMapping("/verify")
@RequiredArgsConstructor
@Tag(
        name = "Verification",
        description = "Generic Verification Controller")
public class VerificationController {
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final VerificationService verificationService;

    @Operation(
            summary = "Initiate Mobile Verification",
            description = "To initiate the Forget Password, Required Params [Recipient, UserType, ChannelType]",
            parameters = {
                    @Parameter(
                            name = "recipient",
                            description = "Only Phone no is allowed",
                            required = true,
                            schema = @Schema(type = "String")),
                    @Parameter(
                            name = "userType",
                            description = "Staff or Patient",
                            required = true),
                    @Parameter(
                            name = "channelType",
                            description = "ChannelType - sms, whatsapp",
                            required = true)})
    @PostMapping("/mobile/initiate")
    public ResponseEntity<OTPSessionResponse> initiateMobileVerification(HttpServletRequest servletRequest, @Valid @RequestBody VerificationRequest request) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        OTPSessionResponse response = verificationService.initiateMobileVerification(metadata, request, VerificationIntent.VERIFY_PHONE);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Initiate Mobile Verification",
            description = "To initiate the Forget Password, Required Params [Recipient, UserType, ChannelType]",
            parameters = {
                    @Parameter(
                            name = "recipient",
                            description = "Only Phone no is allowed",
                            required = true,
                            schema = @Schema(type = "String")),
                    @Parameter(
                            name = "userType",
                            description = "Staff or Patient",
                            required = true),
                    @Parameter(
                            name = "channelType",
                            description = "ChannelType - sms, whatsapp, email",
                            required = true)})
    @PostMapping("/2fa/initiate")
    public ResponseEntity<OTPSessionResponse> initiate2FA(HttpServletRequest servletRequest, @Valid @RequestBody VerificationRequest request) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        OTPSessionResponse response = verificationService.initiateMobileVerification(metadata, request, VerificationIntent.TWO_FACTOR_VERIFY);
        return ResponseEntity.ok(response);
    }
}
