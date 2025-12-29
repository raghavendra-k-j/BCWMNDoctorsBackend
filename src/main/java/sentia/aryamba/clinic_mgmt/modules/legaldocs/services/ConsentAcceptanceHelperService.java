package sentia.aryamba.clinic_mgmt.modules.legaldocs.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.legaldocs.constants.LegalDocKeys;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.ConsentAcceptance;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageDetails;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageEntity;
import sentia.aryamba.clinic_mgmt.modules.webpage.WebPageRepo;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ConsentAcceptanceHelperService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final WebPageRepo webPageRepo;
    private final WebPageDetailHelper webPageDetailHelper;

    public ConsentAcceptance getConsentAcceptanceForPatient(Long patientId) {
        PatientEntity patientEntity = patientRepo.findById(patientId).orElseThrow();
        ConsentAcceptance consentAcceptance = new ConsentAcceptance();
        WebPageEntity webPageEntity = webPageRepo.findByFacilityIdAndWebpageSlug(patientEntity.getFacilityId(), LegalDocKeys.KEY_PATIENT_CONSENT).orElse(null);
        consentAcceptance.setCurrentDocumentVersion(webPageEntity != null ? webPageEntity.getPageVersion() : null);
        consentAcceptance.setUserAcceptedVersion(patientEntity.getConsentAcceptedVersion());
        return consentAcceptance;
    }

    public ConsentAcceptance getConsentAcceptanceForStaff(Long staffId) {
        StaffEntity staffEntity = staffRepo.findById(staffId).orElseThrow();
        ConsentAcceptance consentAcceptance = new ConsentAcceptance();
        WebPageEntity webPageEntity = webPageRepo.findByFacilityIdAndWebpageSlug(staffEntity.getFacilityId(), LegalDocKeys.KEY_STAFF_CONSENT).orElse(null);
        consentAcceptance.setCurrentDocumentVersion(webPageEntity != null ? webPageEntity.getPageVersion() : null);
        consentAcceptance.setUserAcceptedVersion(staffEntity.getConsentAcceptedVersion());
        return consentAcceptance;
    }

    /**
     * Get the consent document for the currently logged-in actor.
     * Returns the appropriate consent form based on the actor type.
     */
    public WebPageDetails getConsentDocumentForUserType(@NotNull Long facilityId, @NotNull UserType userType) {
        WebPageEntity webPageEntity;
        if (userType.isStaff()) {
            webPageEntity = webPageRepo.findByFacilityIdAndWebpageSlug(facilityId, LegalDocKeys.KEY_STAFF_CONSENT).orElse(null);
            return webPageDetailHelper.buildWebPageDetailsFromEntity(webPageEntity);
        } else if (userType.isPatient()) {
            webPageEntity = webPageRepo.findByFacilityIdAndWebpageSlug(facilityId, LegalDocKeys.KEY_PATIENT_CONSENT).orElse(null);
            return webPageDetailHelper.buildWebPageDetailsFromEntity(webPageEntity);
        }
        return null;
    }

    public Integer getCurrentDocumentVersionForUserType(@NotNull Long facilityId, @NotNull UserType userType) {
        WebPageEntity webPageEntity;
        if (userType.isStaff()) {
            webPageEntity = webPageRepo.findByFacilityIdAndWebpageSlug(facilityId, LegalDocKeys.KEY_STAFF_CONSENT).orElse(null);
            return webPageEntity != null ? webPageEntity.getPageVersion() : null;
        } else if (userType.isPatient()) {
            webPageEntity = webPageRepo.findByFacilityIdAndWebpageSlug(facilityId, LegalDocKeys.KEY_PATIENT_CONSENT).orElse(null);
            return webPageEntity != null ? webPageEntity.getPageVersion() : null;
        }
        return null;
    }

}
