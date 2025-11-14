package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffDetailHelper;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StaffActiveStatusService {

    private final StaffAccessService staffAccessService;
    private final StaffDetailHelper staffDetailHelper;
    private final StaffRepo staffRepo;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;

    @Transactional
    public StaffDetails deactivateStaff(CurrentStaff actor, Long staffId, String reason) {
        // TODO: Permission check
        staffAccessService.ensureAuthorized(actor);

        // Basic validation
        if (staffId == null) {
            throw HttpException.badRequest(ms.get(MError.field_required, "staffId"));
        }
        if (StringUtils.isBlank(reason)) {
            throw HttpException.badRequest(ms.get(MError.field_required, "reason"));
        }

        // Find the staff (ensure repository exposes findByFacilityIdAndBranchIdAndStaffId)
        StaffEntity staffEntity = staffRepo
                .findByFacilityIdAndBranchIdAndStaffId(
                        actor.getFacilityId(),
                        actor.getBranchId(),
                        staffId
                )
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MStaffMgmt.staff_not_found_title),
                        ms.get(MStaffMgmt.staff_not_found_details)
                ));

        // If already inactive, return current details
        if (Boolean.FALSE.equals(staffEntity.getIsActive())) {
            return staffDetailHelper.buildStaffDetailsFromId(staffEntity.getStaffId());
        }

        // Clone for audit
        StaffEntity oldEntity = staffEntity.clone();

        // Deactivate staff
        LocalDateTime now = LocalDateTime.now();
        staffEntity.setIsActive(false);
        staffEntity.setInactivatedAt(now);
        staffEntity.setInactivatedReason(StringUtils.trimToNull(reason));
        staffEntity.setUpdatedBy(actor.getId());
        staffEntity.setUpdatedAt(now);

        // Persist
        staffEntity = staffRepo.save(staffEntity);

        // TODO: Cascade deactivation to related entities if needed

        // Audit changes
        auditHelperService.auditUpdates(staffEntity, oldEntity, actor);

        // Return details
        return staffDetailHelper.buildStaffDetailsFromId(staffEntity.getStaffId());
    }
}