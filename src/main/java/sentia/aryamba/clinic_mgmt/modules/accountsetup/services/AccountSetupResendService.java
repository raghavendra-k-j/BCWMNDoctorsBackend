package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.session.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for resending account setup link notifications.
 * <p>
 * Handles:
 * - Finding or creating valid account setup tokens
 * - Invalidating old tokens when generating new ones
 * - Delegation to AccountSetupLinkNotificationService for sending
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupResendService {

    private final AccountSetupRepo accountSetupRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final AccountSetupHelper accountSetupHelper;
    private final AccountSetupLinkNotificationService linkNotificationService;

    /**
     * Resend account setup link to a staff member.
     * <p>
     * If no valid token exists or the existing token is expired, a new token is generated.
     * All previous tokens are invalidated.
     *
     * @param facilityId The facility ID
     * @param staffId    The staff ID
     * @param channels   Optional specific channels to use (null = use defaults)
     * @param resendBy   The user ID triggering the resend
     */
    @Transactional
    public void resendToStaff(
            @NotNull Long facilityId,
            @NotNull Long staffId,
            List<Channels> channels,
            Long resendBy
    ) {
        // Fetch active staff
        StaffEntity staff = staffRepo.findByFacilityIdAndStaffIdAndIsActiveTrue(facilityId, staffId)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "Staff not found or inactive"));

        // Get or create a valid account setup token
        AccountSetupEntity accountSetup = getOrCreateValidSetupForStaff(facilityId, staffId, resendBy);

        // Send notification
        if (channels != null && !channels.isEmpty()) {
            linkNotificationService.sendToStaff(staff, accountSetup, channels);
        } else {
            linkNotificationService.sendToStaff(staff, accountSetup);
        }

        log.info("Resent account setup link for staffId: {}", staffId);
    }

    /**
     * Resend account setup link to a patient.
     * <p>
     * If no valid token exists or the existing token is expired, a new token is generated.
     * All previous tokens are invalidated.
     *
     * @param facilityId The facility ID
     * @param patientId  The patient ID
     * @param channels   Optional specific channels to use (null = use defaults)
     * @param resendBy   The user ID triggering the resend
     */
    @Transactional
    public void resendToPatient(
            @NotNull Long facilityId,
            @NotNull Long patientId,
            List<Channels> channels,
            Long resendBy
    ) {
        // Fetch active patient
        PatientEntity patient = patientRepo.findByFacilityIdAndPatientIdAndIsActiveTrue(facilityId, patientId)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "Patient not found or inactive"));

        // Get or create a valid account setup token
        AccountSetupEntity accountSetup = getOrCreateValidSetupForPatient(facilityId, patientId, resendBy);

        // Send notification
        if (channels != null && !channels.isEmpty()) {
            linkNotificationService.sendToPatient(patient, accountSetup, channels);
        } else {
            linkNotificationService.sendToPatient(patient, accountSetup);
        }

        log.info("Resent account setup link for patientId: {}", patientId);
    }

    /**
     * Gets a valid (non-expired) account setup for staff, or creates a new one.
     * Invalidates old tokens when creating new ones.
     */
    private AccountSetupEntity getOrCreateValidSetupForStaff(Long facilityId, Long staffId, Long createdBy) {
        // Try to find existing valid token
        var existingSetup = accountSetupRepo.findFirstByFacilityIdAndStaffIdAndIsInvalidatedFalseOrderByCreatedAtDesc(facilityId, staffId);

        if (existingSetup.isPresent() && !isTokenExpired(existingSetup.get())) {
            return existingSetup.get();
        }

        // Invalidate all existing tokens for this staff
        accountSetupRepo.invalidateAllForStaff(facilityId, staffId);

        // Create new token
        AccountSetupEntity newSetup = accountSetupHelper.createAccountSetupEntity(createdBy, facilityId, staffId, null);
        return accountSetupRepo.save(newSetup);
    }

    /**
     * Gets a valid (non-expired) account setup for patient, or creates a new one.
     * Invalidates old tokens when creating new ones.
     */
    private AccountSetupEntity getOrCreateValidSetupForPatient(Long facilityId, Long patientId, Long createdBy) {
        // Try to find existing valid token
        var existingSetup = accountSetupRepo.findFirstByFacilityIdAndPatientIdAndIsInvalidatedFalseOrderByCreatedAtDesc(facilityId, patientId);

        if (existingSetup.isPresent() && !isTokenExpired(existingSetup.get())) {
            return existingSetup.get();
        }

        // Invalidate all existing tokens for this patient
        accountSetupRepo.invalidateAllForPatient(facilityId, patientId);

        // Create new token
        AccountSetupEntity newSetup = accountSetupHelper.createAccountSetupEntity(createdBy, facilityId, null, patientId);
        return accountSetupRepo.save(newSetup);
    }

    private boolean isTokenExpired(AccountSetupEntity accountSetup) {
        return accountSetup.getExpiresAt() != null &&
                accountSetup.getExpiresAt().isBefore(LocalDateTime.now());
    }
}
