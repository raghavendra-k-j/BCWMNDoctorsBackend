package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.VerificationEntityPrerequisite;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.OtpVerificationService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ChannelType;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.OTPSessionResponse;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationIntent;
import sentia.aryamba.clinic_mgmt.modules.verification.models.VerificationRequest;

import java.util.Optional;

@Slf4j
@Service
public class VerificationService {
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final OtpGenerator otpGenerator;
    private final VerificationHelper verificationHelper;
    private final OtpVerificationService otpVerificationService;

    public VerificationService(StaffRepo staffRepo, PatientRepo patientRepo, OtpGenerator otpGenerator, VerificationHelper verificationHelper,
                               OtpVerificationService otpVerificationService) {
        this.staffRepo = staffRepo;
        this.patientRepo = patientRepo;
        this.otpGenerator = otpGenerator;
        this.verificationHelper = verificationHelper;
        this.otpVerificationService = otpVerificationService;
    }

    public OTPSessionResponse initiateMobileVerification(RequestMetadata metadata, VerificationRequest request, VerificationIntent intent) {
        {
            ChannelType channelType = request.getChannelType();
            String recipient = request.getRecipient();
            UserType userType = request.getUserType();
            if (VerificationIntent.VERIFY_PHONE==intent) {
                if (ChannelType.email==channelType) {
                    throw new InvalidChannelTypeException();
                }
            }
            log.debug("Initiating Forget Password with {} {} {}", recipient, userType.getValue(), channelType);
            //[Note], have hardcoded the facilityId as 0L by default,
            // if facilityId need to consider for logic, parameter to be added in the Request Model.
            Long facilityId = 0L;
            if (userType.isStaff()) {
                Optional<StaffEntity> optionalStaffEntity = staffRepo.findFirstByEmailOrPhone(recipient, recipient);
                if (optionalStaffEntity.isPresent()) {
                    Long staffId = optionalStaffEntity.get().getStaffId();
                    String otp = otpGenerator.generateOtp();
                    VerificationEntityPrerequisite prerequisite = new VerificationEntityPrerequisite();
                    prerequisite.setOtp(otp);
                    prerequisite.setRecipient(recipient);
                    prerequisite.setChannelType(channelType);
                    prerequisite.setUserType(userType);
                    prerequisite.setStaffId(staffId);
                    prerequisite.setFacilityId(facilityId);
                    prerequisite.setMetadata(metadata);
                    Boolean isSuccess = otpVerificationService.sendOtpToRecipient(prerequisite);
                    if (isSuccess) {
                        log.info("OTP is sent to Staff {}", recipient);
                        String otpSessionId = writeNewRowInVerification(prerequisite, intent);
                        return new OTPSessionResponse(otpSessionId);
                    } else {
                        log.error("OTP failed to send for {}", recipient);
                    }
                } else {
                    log.error("Staff not found with recipient : {}", recipient);
                    throw new UserNotFoundException();
                }
            } else if (userType.isPatient()) {
                Optional<PatientEntity> optionalPatientEntity = patientRepo.findFirstByEmailOrPhone(recipient, recipient);
                if (optionalPatientEntity.isPresent()) {
                    String patientId = optionalPatientEntity.get().getPatientId();
                    String otp = otpGenerator.generateOtp();
                    VerificationEntityPrerequisite prerequisite = new VerificationEntityPrerequisite();
                    prerequisite.setOtp(otp);
                    prerequisite.setRecipient(recipient);
                    prerequisite.setChannelType(channelType);
                    prerequisite.setUserType(userType);
                    prerequisite.setPatientId(patientId);
                    prerequisite.setFacilityId(facilityId);
                    prerequisite.setMetadata(metadata);
                    Boolean isSuccess = otpVerificationService.sendOtpToRecipient(prerequisite);
                    if (isSuccess) {
                        log.info("OTP is sent to Patient {}", recipient);
                        String otpSessionId = writeNewRowInVerification(prerequisite, intent);
                        return new OTPSessionResponse(otpSessionId);
                    } else {
                        System.out.println("OTP failed to send " + recipient);
                    }
                } else {
                    log.error("Patient not found with recipient : {}", recipient);
                    throw new UserNotFoundException();
                }
            } else {
                throw new UserTypeInvalidException();
            }
            return null;
        }
    }

    @Transactional
    private String writeNewRowInVerification(VerificationEntityPrerequisite prerequisite, VerificationIntent intent) {
        VerificationEntity savedEntity = verificationHelper.createEntityWithoutActor(prerequisite, intent);
        verificationHelper.createAndSaveOtp(savedEntity, prerequisite);
        String otpSessionId = savedEntity.getActionId();
        if (otpSessionId!=null) {
            log.info("OTP session Id is create for {}", prerequisite.getRecipient());
            return otpSessionId;
        } else {
            log.error("Otp Session Id is not Created for {}", prerequisite.getRecipient());
            throw new ForgetPasswordInitiateException();
        }
    }
}
