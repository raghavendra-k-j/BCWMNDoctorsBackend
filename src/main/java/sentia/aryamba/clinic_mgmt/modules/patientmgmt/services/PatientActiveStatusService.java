package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PatientActiveStatusService {

    private final StaffAccessService staffAccessService;
    private final PatientDetailHelper patientDetailHelper;
    private final PatientRepo patientRepo;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;

    @Transactional
    public PatientDetails deactivatePatient(CurrentStaff actor, Long patientId, String reason) {
        // TODO: Check permissions
        staffAccessService.ensureAuthorized(actor);

        // Basic Validation
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "patientId"));
        }
        if (StringUtils.isBlank(reason)) {
            throw HttpException.badRequest(ms.get(MError.field_required, "inactivatedReason"));
        }

        // Find the Patient
        PatientEntity patientEntity = patientRepo
                .findByFacilityIdAndBranchIdAndPatientId(
                        actor.getFacilityId(),
                        actor.getBranchId(),
                        patientId
                )
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MPatientMgmt.patient_not_found_title),
                        ms.get(MPatientMgmt.patient_not_found_details)
                ));

        // If already inactive, return the details directly
        if (Boolean.FALSE.equals(patientEntity.getIsActive())) {
            return patientDetailHelper.buildPatientDetailsFromId(patientEntity.getPatientId());
        }

        // Clone for Audit
        PatientEntity oldEntity = patientEntity.clone();

        // Deactivate the Patient
        LocalDateTime now = LocalDateTime.now();
        patientEntity.setIsActive(false);
        patientEntity.setInactivatedAt(now);
        patientEntity.setInactivatedReason(StringUtils.trimToNull(reason));
        patientEntity.setUpdatedBy(actor.getId());

        // TODO: Consider cascading deactivation of related entities (appointments, etc.)

        patientEntity = patientRepo.save(patientEntity);

        auditHelperService.auditUpdates(patientEntity, oldEntity, actor);

        return patientDetailHelper.buildPatientDetailsFromId(patientEntity.getPatientId());
    }
}
