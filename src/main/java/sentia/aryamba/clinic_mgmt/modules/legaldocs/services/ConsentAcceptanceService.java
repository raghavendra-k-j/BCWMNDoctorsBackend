package sentia.aryamba.clinic_mgmt.modules.legaldocs.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ConsentDocument;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.ConsentAcceptance;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;

/**
 * Service for handling consent acceptance logic for patients and staff.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ConsentAcceptanceService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final AppMessageSource ms;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;
    private final IDAConfigHelper idaConfigHelper;
    private final AuditHelperService auditHelperService;

    //#region Accept Consent
    @Transactional
    public void acceptConsent(@NotNull CurrentActor actor) {
        ConsentDocument consentDocument;
        UserType userType = actor.getType();

        // Retrieve the appropriate consent document based on user type
        if (userType.isStaff()) {
            consentDocument = idaConfigHelper.getStaffConsentDocument(actor.getFacilityId());
        } else if (userType.isPatient()) {
            consentDocument = idaConfigHelper.getPatientConsentDocument(actor.getFacilityId());
        } else {
            throw new UnsupportedOperationException("Consent acceptance not supported for user type: " + userType);
        }

        // Validate consent document existence
        if (consentDocument == null || consentDocument.getVersion() == null) {
            throw failAcceptConsent(HttpError.notFound(ms.get(MIdentityAccess.accept_consent_document_not_found_detail)));
        }

        Integer currentVersion = consentDocument.getVersion();

        if (userType.isStaff()) {
            acceptConsentForStaff(actor, currentVersion);
        } else {
            acceptConsentForPatient(actor, currentVersion);
        }

        log.info("Consent accepted successfully: userId={}, userType={}, version={}", actor.getId(), userType.getValue(), currentVersion);
    }

    private void acceptConsentForStaff(CurrentActor actor, Integer currentVersion) {
        // Find staff entity
        var staffEither = staffHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
        if (staffEither.isError()) {
            throw failAcceptConsent(staffEither.getError());
        }
        StaffEntity staffEntity = staffEither.getValue();

        // Clone for audit
        StaffEntity oldStaff = staffEntity.clone();

        // Check if already accepted for current version
        if (staffEntity.getConsentAcceptedAt() != null && staffEntity.getConsentAcceptedVersion() != null && staffEntity.getConsentAcceptedVersion().equals(currentVersion)) {
            log.debug("Consent already accepted for staff: staffId={}, version={}", actor.getId(), currentVersion);
            return; // Already accepted, ignore silently
        }

        // Update consent fields
        staffEntity.setConsentAcceptedAt(LocalDateTime.now());
        staffEntity.setConsentAcceptedVersion(currentVersion);
        staffEntity.setUpdatedBy(actor.getId());
        staffEntity.setUpdatedAt(LocalDateTime.now());

        // Save and audit
        staffRepo.saveAndFlush(staffEntity);
        auditHelperService.auditUpdates(staffEntity, oldStaff, actor);
    }

    private void acceptConsentForPatient(CurrentActor actor, Integer currentVersion) {
        // Find patient entity
        var patientEither = patientHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
        if (patientEither.isError()) {
            throw failAcceptConsent(patientEither.getError());
        }
        PatientEntity patientEntity = patientEither.getValue();

        // Clone for audit
        PatientEntity oldPatient = patientEntity.clone();

        // Check if already accepted for current version
        if (patientEntity.getConsentAcceptedAt() != null && patientEntity.getConsentAcceptedVersion() != null && patientEntity.getConsentAcceptedVersion().equals(currentVersion)) {
            log.debug("Consent already accepted for patient: patientId={}, version={}", actor.getId(), currentVersion);
            return; // Already accepted, ignore silently
        }

        // Update consent fields
        patientEntity.setConsentAcceptedAt(LocalDateTime.now());
        patientEntity.setConsentAcceptedVersion(currentVersion);
        patientEntity.setUpdatedBy(actor.getId());
        patientEntity.setUpdatedAt(LocalDateTime.now());

        // Save and audit
        patientRepo.saveAndFlush(patientEntity);
        auditHelperService.auditUpdates(patientEntity, oldPatient, actor);
    }

    private HttpException failAcceptConsent(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.accept_consent_failed_title), error);
    }
    //#endregion

    //#region Get Consent Acceptance

    /**
     * Retrieves consent acceptance details for a patient.
     */
    public ConsentAcceptance getConsentAcceptanceForPatient(@NotNull Long patientId) {
        PatientEntity patient = patientRepo.findById(patientId).orElseThrow(() -> HttpException.fromError(HttpError.notFound("Patient not found with id: " + patientId)));
        return getConsentAcceptanceForPatient(patient);
    }

    /**
     * Retrieves consent acceptance details for a patient.
     */
    public ConsentAcceptance getConsentAcceptanceForPatient(@NotNull PatientEntity patient) {
        return getConsentAcceptance(patient.getFacilityId(), UserType.PATIENT, patient.getConsentAcceptedVersion());
    }

    /**
     * Retrieves consent acceptance details for a staff member.
     */
    public ConsentAcceptance getConsentAcceptanceForStaff(@NotNull Long staffId) {
        StaffEntity staff = staffRepo.findById(staffId).orElseThrow(() -> HttpException.fromError(HttpError.notFound("Staff not found with id: " + staffId)));
        return getConsentAcceptanceForStaff(staff);
    }

    /**
     * Retrieves consent acceptance details for a staff member.
     */
    public ConsentAcceptance getConsentAcceptanceForStaff(@NotNull StaffEntity staff) {
        return getConsentAcceptance(staff.getFacilityId(), UserType.STAFF, staff.getConsentAcceptedVersion());
    }
    //#endregion

    //#region Private Helpers

    /**
     * Builds a consent acceptance object with current and user-accepted versions.
     */
    private ConsentAcceptance getConsentAcceptance(Long facilityId, UserType userType, Integer userAcceptedVersion) {
        Integer currentVersion = getCurrentDocumentVersionForUserType(facilityId, userType);
        ConsentAcceptance acceptance = new ConsentAcceptance();
        acceptance.setCurrentDocumentVersion(currentVersion);
        acceptance.setUserAcceptedVersion(userAcceptedVersion);
        return acceptance;
    }

    /**
     * Retrieves the current version number of the consent document for a user type.
     */
    public Integer getCurrentDocumentVersionForUserType(@NotNull Long facilityId, @NotNull UserType userType) {
        ConsentDocument consentDocument;
        if (userType.isStaff()) {
            consentDocument = idaConfigHelper.getStaffConsentDocument(facilityId);
        } else if (userType.isPatient()) {
            consentDocument = idaConfigHelper.getPatientConsentDocument(facilityId);
        } else {
            return null;
        }
        return consentDocument != null ? consentDocument.getVersion() : null;
    }
    //#endregion
}