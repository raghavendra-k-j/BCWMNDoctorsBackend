package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertData;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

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
        return staffDetailHelper.buildStaffDetailsFromId(staff.getStaffId());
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
}
