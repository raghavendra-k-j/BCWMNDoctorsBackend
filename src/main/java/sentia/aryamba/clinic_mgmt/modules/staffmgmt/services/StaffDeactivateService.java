package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StaffDeactivateService {

    private final StaffAccessService staffAccessService;
    private final StaffDetailsHelper staffDetailsHelper;
    private final StaffRepo staffRepo;
    private final RoleRepo roleRepo;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final StaffHelperService staffHelperService;


    @Transactional
    public StaffDetails deactivateStaff(@NotNull CurrentStaff actor, @NotNull Long staffId, @Valid DeactivateEntityReq req) {
        // Check Permission
        staffAccessService.checkPermission(actor, Permissions.STAFF_DEACTIVATE);
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch the role
        StaffEntity staffEntity = staffHelperService.findByIdInScopeOrThrow(actor, staffId);

        // Prevent deactivation of super admin staff
        RoleEntity roleEntity = roleRepo.findById(staffEntity.getRoleId()).orElse(null);
        if (roleEntity != null && Boolean.TRUE.equals(roleEntity.getIsSuperAdmin())) {
            throw HttpException.fromError(HttpError.badRequest(
                ms.get(MStaffMgmt.deactivate_staff_super_admin_title),
                ms.get(MStaffMgmt.deactivate_staff_super_admin_detail)));
        }

        // Check if status change is needed
        if (!Boolean.TRUE.equals(staffEntity.getIsActive())) {
            return staffDetailsHelper.buildStaffDetailsFromEntity(staffEntity);
        }

        // Clone for Audit (before modification)
        StaffEntity oldEntity = staffEntity.clone();

        // Deactivate the role
        staffEntity.setIsActive(false);
        staffEntity.setInactivatedReason(req.getReason());
        staffEntity.setInactivatedAt(LocalDateTime.now());
        staffEntity.setUpdatedBy(actor.getActorId());

        // Save
        staffEntity = staffRepo.save(staffEntity);

        // Audit Changes
        auditHelperService.auditUpdates(staffEntity, oldEntity, actor);
        return staffDetailsHelper.buildStaffDetailsFromEntity(staffEntity);
    }
}