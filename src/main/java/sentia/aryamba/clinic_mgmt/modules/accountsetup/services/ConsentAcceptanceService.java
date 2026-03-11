package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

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
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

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
    public void acceptConsent(@NotNull CurrentActor actor, @NotNull RequestMetadata requestMetadata) {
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
            acceptConsentForStaff(actor, currentVersion, requestMetadata);
        } else {
            acceptConsentForPatient(actor, currentVersion, requestMetadata);
        }

        log.info("Consent accepted successfully: userId={}, userType={}, version={}", actor.getActorId(), userType.getValue(), currentVersion);
    }

    private void acceptConsentForStaff(CurrentActor actor, Integer currentVersion, RequestMetadata requestMetadata) {
        // Find staff entity
        var staffEither = staffHelperService.findActiveSelfEither(actor.getFacilityId(), Long.parseLong(actor.getActorId()));
        if (staffEither.isError()) {
            throw failAcceptConsent(staffEither.getError());
        }
        StaffEntity staffEntity = staffEither.getValue();

        // Clone for audit
        StaffEntity oldStaff = staffEntity.clone();

        // Check if already accepted for current version
        if (staffEntity.getConsentAccepted() != null && staffEntity.getConsentAcceptedVersion() != null && staffEntity.getConsentAcceptedVersion().equals(currentVersion)) {
            log.debug("Consent already accepted for staff: staffId={}, version={}", actor.getActorId(), currentVersion);
            return; // Already accepted, ignore silently
        }

        // Get request metadata
        Map<String, Object> consentMetaData = new HashMap<>();
        consentMetaData.put("ipAddress", requestMetadata.getIpAddress());
        consentMetaData.put("userAgent", requestMetadata.getUserAgent());
        consentMetaData.put("acceptanceMode", "checkbox");

        // Update consent fields
        staffEntity.setConsentAccepted(Boolean.TRUE);
        staffEntity.setConsentAcceptedVersion(currentVersion);
        staffEntity.setConsentAcceptedAt(LocalDateTime.now());
        staffEntity.setConsentAcceptedMetaData(consentMetaData);
        staffEntity.setUpdatedBy(actor.getActorId());
        staffEntity.setUpdatedAt(LocalDateTime.now());

        // Save and audit
        staffRepo.saveAndFlush(staffEntity);
        auditHelperService.auditUpdates(staffEntity, oldStaff, actor);
    }

    private void acceptConsentForPatient(CurrentActor actor, Integer currentVersion, RequestMetadata requestMetadata) {
        // Find patient entity
        var patientEither = patientHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getActorId());
        if (patientEither.isError()) {
            throw failAcceptConsent(patientEither.getError());
        }
        PatientEntity patientEntity = patientEither.getValue();

        // Clone for audit
        PatientEntity oldPatient = patientEntity.clone();

        // Check if already accepted for current version
        if (patientEntity.getConsentAccepted() != null && patientEntity.getConsentAcceptedVersion() != null && patientEntity.getConsentAcceptedVersion().equals(currentVersion)) {
            log.debug("Consent already accepted for patient: patientId={}, version={}", actor.getActorId(), currentVersion);
            return; // Already accepted, ignore silently
        }

        // Get request metadata
        Map<String, Object> consentMetaData = new HashMap<>();
        consentMetaData.put("ipAddress", requestMetadata.getIpAddress());
        consentMetaData.put("userAgent", requestMetadata.getUserAgent());
        consentMetaData.put("acceptanceMode", "checkbox");

        // Update consent fields
        patientEntity.setConsentAccepted(Boolean.TRUE);
        patientEntity.setConsentAcceptedVersion(currentVersion);
        patientEntity.setConsentAcceptedAt(LocalDateTime.now());
        patientEntity.setConsentAcceptedMetaData(consentMetaData);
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
    public ConsentAcceptance getConsentAcceptanceForPatient(@NotNull String patientId) {
        PatientEntity patient = patientRepo.findById(patientId).orElseThrow(() -> HttpException.fromError(HttpError.notFound("Patient not found with id: " + patientId)));
        return getConsentAcceptanceForPatient(patient);
    }

    /**
     * Retrieves consent acceptance details for a patient.
     */
    public ConsentAcceptance getConsentAcceptanceForPatient(@NotNull PatientEntity patient) {
        ConsentAcceptance acceptance = new ConsentAcceptance();
        acceptance.setConsentAccepted(patient.getConsentAccepted());
        acceptance.setUserAcceptedVersion(patient.getConsentAcceptedVersion());
        acceptance.setConsentAcceptedAt(patient.getConsentAcceptedAt());
        acceptance.setConsentAcceptedMetaData(patient.getConsentAcceptedMetaData());
        return acceptance;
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
        ConsentAcceptance acceptance = new ConsentAcceptance();
        acceptance.setConsentAccepted(staff.getConsentAccepted());
        acceptance.setUserAcceptedVersion(staff.getConsentAcceptedVersion());
        acceptance.setConsentAcceptedAt(staff.getConsentAcceptedAt());
        acceptance.setConsentAcceptedMetaData(staff.getConsentAcceptedMetaData());
        return acceptance;
    }
    //#endregion

    //#region Private Helpers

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