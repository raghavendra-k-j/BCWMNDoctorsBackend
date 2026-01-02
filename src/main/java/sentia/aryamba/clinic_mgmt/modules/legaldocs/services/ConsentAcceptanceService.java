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
import sentia.aryamba.clinic_mgmt.i18n.MAccountSetup;
import sentia.aryamba.clinic_mgmt.modules.legaldocs.constants.LegalDocKeys;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.ConsentAcceptance;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageDetails;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageEntity;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageRepo;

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
    private final WebPageRepo webPageRepo;
    private final WebPageDetailHelper webPageDetailHelper;
    private final AppMessageSource ms;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;


    //#region Accept Consent
    @Transactional
    public void acceptConsent(@NotNull CurrentActor actor) {
        UserType userType = actor.getType();
        Integer currentVersion = getCurrentDocumentVersionForUserType(actor.getFacilityId(), userType);
        if (currentVersion == null) {
            failAcceptConsent(HttpError.notFound(ms.get(MAccountSetup.accept_consent_document_not_found_detail)));
        }
        if (userType.isStaff()) {
            var staffEither = staffHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
            if (staffEither.isError()) {
                HttpError error = staffEither.getError();
                throw HttpException.fromError(error);
            }
            StaffEntity staffEntity = staffEither.getValue();

            // Check if already accepted for current version
            if (staffEntity.getConsentAcceptedAt() != null && staffEntity.getConsentAcceptedVersion() != null && staffEntity.getConsentAcceptedVersion().equals(currentVersion)) {
                return; // Already accepted, ignore silently
            }

            staffEntity.setConsentAcceptedAt(LocalDateTime.now());
            staffEntity.setConsentAcceptedVersion(currentVersion);
        } else {
            var patientEither = patientHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
            if (patientEither.isError()) {
                HttpError error = patientEither.getError();
                throw HttpException.fromError(error);
            }
            PatientEntity patientEntity = patientEither.getValue();

            // Check if already accepted for current version
            if (patientEntity.getConsentAcceptedAt() != null && patientEntity.getConsentAcceptedVersion() != null && patientEntity.getConsentAcceptedVersion().equals(currentVersion)) {
                return; // Already accepted, ignore silently
            }

            patientEntity.setConsentAcceptedAt(LocalDateTime.now());
            patientEntity.setConsentAcceptedVersion(currentVersion);
        }
    }

    private void failAcceptConsent(HttpError error) {
        throw HttpException.fromError(ms.get(MAccountSetup.accept_consent_failed_title), error);
    }
    //#endregion


    //#region Get Consent Acceptance

    /**
     * Retrieves consent acceptance details for a patient.
     */
    public ConsentAcceptance getConsentAcceptanceForPatient(@NotNull Long patientId) {
        PatientEntity patient = patientRepo.findById(patientId).orElseThrow();
        return getConsentAcceptanceForPatient(patient);
    }

    /**
     * Retrieves consent acceptance details for a patient.
     */
    public ConsentAcceptance getConsentAcceptanceForPatient(@NotNull PatientEntity patient) {
        return getConsentAcceptance(patient.getFacilityId(), LegalDocKeys.KEY_PATIENT_CONSENT, patient.getConsentAcceptedVersion());
    }

    /**
     * Retrieves consent acceptance details for a staff member.
     */
    public ConsentAcceptance getConsentAcceptanceForStaff(@NotNull Long staffId) {
        StaffEntity staff = staffRepo.findById(staffId).orElseThrow();
        return getConsentAcceptanceForStaff(staff);
    }

    /**
     * Retrieves consent acceptance details for a staff member.
     */
    public ConsentAcceptance getConsentAcceptanceForStaff(@NotNull StaffEntity staff) {
        return getConsentAcceptance(staff.getFacilityId(), LegalDocKeys.KEY_STAFF_CONSENT, staff.getConsentAcceptedVersion());
    }
    //#endregion


    //#region Private Helpers

    /**
     * Builds a consent acceptance object with current and user-accepted versions.
     */
    private ConsentAcceptance getConsentAcceptance(Long facilityId, String legalDocKey, Integer userAcceptedVersion) {

        Integer currentVersion = webPageRepo.findByFacilityIdAndWebpageSlug(facilityId, legalDocKey).map(WebPageEntity::getPageVersion).orElse(null);

        ConsentAcceptance acceptance = new ConsentAcceptance();
        acceptance.setCurrentDocumentVersion(currentVersion);
        acceptance.setUserAcceptedVersion(userAcceptedVersion);
        return acceptance;
    }

    /**
     * Determines the appropriate legal document key based on user type.
     */
    private String getLegalDocKeyForUserType(UserType userType) {
        if (userType.isStaff()) {
            return LegalDocKeys.KEY_STAFF_CONSENT;
        } else if (userType.isPatient()) {
            return LegalDocKeys.KEY_PATIENT_CONSENT;
        }
        return null;
    }
    //#endregion


    //#region Get Consent Document

    /**
     * Retrieves the consent document for a specific user type.
     */
    public WebPageDetails getConsentDocumentForUserType(@NotNull Long facilityId, @NotNull UserType userType) {
        String legalDocKey = getLegalDocKeyForUserType(userType);
        if (legalDocKey == null) {
            return null;
        }
        WebPageEntity webPage = webPageRepo.findByFacilityIdAndWebpageSlug(facilityId, legalDocKey).orElse(null);
        return webPageDetailHelper.buildWebPageDetailsFromEntity(webPage);
    }
    //#endregion


    //#region Get Current Document Version

    /**
     * Retrieves the current version number of the consent document for a user type.
     */
    public Integer getCurrentDocumentVersionForUserType(@NotNull Long facilityId, @NotNull UserType userType) {
        String legalDocKey = getLegalDocKeyForUserType(userType);
        if (legalDocKey == null) {
            return null;
        }
        return webPageRepo.findByFacilityIdAndWebpageSlug(facilityId, legalDocKey).map(WebPageEntity::getPageVersion).orElse(null);
    }
    //#endregion

}