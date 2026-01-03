package sentia.aryamba.clinic_mgmt.modules.verification.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.constants.OtpConst;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpDeliveryStatus;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;

/**
 * Abstract base for OTP delivery services.
 * 
 * Implements the Template Method pattern for OTP delivery lifecycle:
 * 1. Retrieve OTP entity from database
 * 2. Set status to SUBMITTED
 * 3. Execute channel-specific delivery (implemented by subclass)
 * 4. Set status to DELIVERED (or FAILED on exception)
 * 
 * Subclasses: EmailOtpDeliveryService, PhoneOtpDeliveryService
 */
@Slf4j
@RequiredArgsConstructor
public abstract class AbstractOtpDeliveryService {

    protected final OtpRepo otpRepo;
    protected final FacilityRepo facilityRepo;
    protected final AppMessageSource ms;

    @FunctionalInterface
    public interface DeliveryAction {
        void execute() throws Exception;
    }

    /**
     * Template method to handle the OTP delivery lifecycle:
     * 1. Retrieve OTP
     * 2. Set status to SUBMITTED
     * 3. Execute delivery action (specific logic)
     * 4. Set status to DELIVERED
     * 5. Handle exceptions and set status to FAILED
     */
    protected void processDelivery(Long otpId, String logPrefix, DeliveryAction action) {
        log.debug("Starting {} for OTP ID: {}", logPrefix, otpId);

        OtpEntity otpEntity = otpRepo.findById(otpId).orElse(null);
        if (otpEntity == null) {
            log.error("OTP entity not found for ID: {}. Skipping delivery.", otpId);
            return;
        }

        try {
            // Update status to submitted
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.SUBMITTED);
            otpRepo.save(otpEntity);

            // Execute specific delivery logic
            action.execute();

            // Update success status
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.DELIVERED);
            otpRepo.save(otpEntity);
            log.info("{} completed successfully for OTP ID: {}", logPrefix, otpId);

        } catch (Exception e) {
            log.error("{} failed for OTP ID: {}", logPrefix, otpId, e);
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.DELIVERY_FAILED);
            otpEntity.setDeliveryFailReason(truncateReason(e.getMessage()));
            otpRepo.save(otpEntity);
        }
    }

    protected String getFacilityName(Long facilityId) {
        FacilityEntity facility = facilityRepo.findById(facilityId).orElse(null);
        if (facility == null || facility.getName() == null || facility.getName().isBlank()) {
            throw new DataInConsistentException(
                    ms.get(MIdentityAccess.email_otp_delivery_facility_not_found_detail)
            );
        }
        return facility.getName();
    }

    private String truncateReason(String reason) {
        if (reason == null) {
            return ms.get(MIdentityAccess.email_otp_delivery_unknown_error_detail);
        }
        int maxLength = OtpConst.MAX_DELIVERY_FAIL_REASON_LENGTH;
        return reason.length() > maxLength ? reason.substring(0, maxLength) : reason;
    }
}
