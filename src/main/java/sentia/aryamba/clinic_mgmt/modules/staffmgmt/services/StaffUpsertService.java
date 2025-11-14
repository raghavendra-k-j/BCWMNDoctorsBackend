package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.models.UpdateActivatableReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertData;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StaffUpsertService {

    private final StaffAccessService staffAccessService;
    private final StaffDetailHelper staffDetailHelper;
    private final AppMessageSource ms;
    private final StaffUpsertHelper staffUpsertHelper;
    private final StaffRepo staffRepo;
    private final AuditHelperService auditHelperService;

    @Transactional
    public StaffDetails createStaff(CurrentStaff actor, StaffUpsertReq req) {
        return upsertStaff(actor, req, false, ms.get(MStaffMgmt.create_staff_failed_title));
    }

    @Transactional
    public StaffDetails updateStaff(CurrentStaff actor, StaffUpsertReq req) {
        return upsertStaff(actor, req, true, ms.get(MStaffMgmt.update_staff_failed_title));
    }

    private StaffDetails upsertStaff(CurrentStaff actor, StaffUpsertReq req, boolean isEdit, String errorTitle) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();

        // Perform Upsert
        ResEither<HttpError, StaffEntity> upsertEither = doUpsert(actor, req, isEdit);
        if (upsertEither.isError()) {
            throw HttpException.fromError(errorTitle, upsertEither.getError());
        }

        // Build Staff Detail and Return
        StaffEntity staff = upsertEither.getValue();
        return staffDetailHelper.buildStaffDetailsFromId(staff.getId());
    }

    private ResEither<HttpError, StaffEntity> doUpsert(CurrentStaff actor, StaffUpsertReq req, boolean isEdit) {
        var upsertData = new StaffUpsertData();
        upsertData.setEdit(isEdit);
        upsertData.setReq(req);
        upsertData.setActor(actor);
        HttpError validationError = staffUpsertHelper.validateAndPrepareUpsertData(upsertData);
        if (validationError != null) {
            return ResEither.error(validationError);
        }
        staffUpsertHelper.prepareEntitiesAndPersistData(upsertData);
        return ResEither.value(upsertData.getStaffEntity());
    }

    @Transactional
    public StaffDetails updateActiveStatus(CurrentStaff actor, UpdateActivatableReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));
        if (req.getIsActive() == null) throw HttpException.badRequest(ms.get(MError.field_required, "isActive"));

        // Fetch Staff
        StaffEntity staffEntity = staffRepo.findByFacilityIdAndBranchIdAndId(
                        actor.getFacilityId(),
                        actor.getBranchId(),
                        req.getId())
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MStaffMgmt.staff_not_found_title),
                        ms.get(MStaffMgmt.staff_not_found_details)
                ));

        // Clone for Audit
        StaffEntity oldEntity = staffEntity.clone();

        // Check if status change is needed
        if (staffEntity.getIsActive() != null && staffEntity.getIsActive().equals(req.getIsActive())) {
            // No change needed, return current state
            return staffDetailHelper.buildStaffDetailsFromId(staffEntity.getId());
        }

        // Update status
        LocalDateTime now = LocalDateTime.now();
        staffEntity.setIsActive(req.getIsActive());

        if (Boolean.TRUE.equals(req.getIsActive())) {
            // Activating the staff
            staffEntity.setActivatedAt(now);
            staffEntity.setInactivatedAt(null);
            staffEntity.setInactivatedReason(null);
        } else {
            // Deactivating the staff
            staffEntity.setInactivatedAt(now);
            staffEntity.setInactivatedReason(StringUtils.trimToNull(req.getInactivatedReason()));
            // Keep activatedAt as is
        }

//        staffEntity.setUpdater(actor.getId(), actor.getUsername());

        staffEntity.setUpdater(actor.getId());


        // Save
        staffEntity = staffRepo.save(staffEntity);

        // Audit Changes
        auditHelperService.auditUpdates(staffEntity, oldEntity, actor);

        // Return Staff Details
        return staffDetailHelper.buildStaffDetailsFromId(staffEntity.getId());
    }

}
