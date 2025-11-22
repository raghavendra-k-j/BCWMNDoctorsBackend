package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.commons.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.ChangeStaffPasswordReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class StaffPasswordService {

    private final StaffRepo staffRepo;
    private final PasswordService passwordService;
    private final StaffAccessService staffAccessService;
    private final StaffDetailHelper staffDetailHelper;
    private final StaffHelperService staffHelperService;
    private final AppMessageSource ms;

    @Transactional
    public StaffDetails changeStaffPassword(@NotNull CurrentStaff actor, @NotNull Long staffId, @NotNull @Valid ChangeStaffPasswordReq req) {

        // If updating someone else's password, ensure permission
        if (!Objects.equals(actor.getId(), staffId)) {
            staffAccessService.checkPermission(actor, Permissions.STAFF_EDIT);
        }

        // Fetch staff in-scope
        StaffEntity staff = staffHelperService.findByIdInScopeOrThrow(actor, staffId);

        // For self-password change, require current password and verify it
        if (Objects.equals(actor.getId(), staffId)) {
            if (StringUtils.isBlank(req.getCurrentPassword())) {
                throw HttpException.badRequest(ms.get(MError.field_required, "currentPassword"));
            }
            boolean matches = passwordService.matches(req.getCurrentPassword(), staff.getPasswordHash());
            if (!matches) {
                throw HttpException.unauthorized(ms.get(MError.field_invalid, "currentPassword"));
            }
        }

        // Set new password hash
        staff.setPasswordHash(passwordService.encode(req.getNewPassword()));
        staff = staffRepo.saveAndFlush(staff);

        // return staff details
        return staffDetailHelper.buildStaffDetailsFromId(staff.getStaffId());
    }

}
