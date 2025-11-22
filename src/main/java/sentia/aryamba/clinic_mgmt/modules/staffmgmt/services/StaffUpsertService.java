package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.CreateDoctorFeeReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.DoctorFeeService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorFeeRepo;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertData;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffUpsertReq;

@Service
@RequiredArgsConstructor
@Slf4j
public class StaffUpsertService {

    private final StaffAccessService staffAccessService;
    private final StaffDetailHelper staffDetailHelper;
    private final AppMessageSource ms;
    private final StaffUpsertHelper staffUpsertHelper;
    private final DoctorRepo doctorRepo;
    private final DoctorFeeRepo doctorFeeRepo;
    private final DoctorFeeService doctorFeeService;

    @Transactional
    public StaffDetails createStaff(CurrentStaff actor, StaffUpsertReq req) {
        StaffEntity staff = upsertStaff(actor, req, false, ms.get(MStaffMgmt.create_staff_failed_title));

        // If this staff has a doctor record, create default regular fee
        var optionalDoctor = doctorRepo.findByStaffId(staff.getStaffId());
        if (optionalDoctor.isPresent()) {
            CreateDoctorFeeReq feeReq = new CreateDoctorFeeReq();
            feeReq.setDoctorId(staff.getStaffId());
            feeReq.setFeeType("Regular Online Consultation Fee");
            feeReq.setAmount(java.math.BigDecimal.valueOf(500));
            feeReq.setDisplayOrder(0);
            feeReq.setIsDefault(Boolean.TRUE);
            feeReq.setIsCustom(Boolean.FALSE);
            // We call the doctor fee service; it will create the fee and validate
            try {
                doctorFeeService.createDoctorFee(actor, staff.getStaffId(), feeReq);
            } catch (Exception e) {
                // Log a warning and continue - fee creation isn't critical to staff creation
                log.warn("Failed to create default doctor fee for staffId={}: {}", staff.getStaffId(), e.getMessage());
            }
        }

        return staffDetailHelper.buildStaffDetailsFromId(staff.getStaffId());
    }

    @Transactional
    public StaffDetails updateStaff(CurrentStaff actor, StaffUpsertReq req) {
        StaffEntity staff = upsertStaff(actor, req, true, ms.get(MStaffMgmt.update_staff_failed_title));

        // If this staff has a doctor record and default fee missing, create default regular fee
        var optionalDoctor = doctorRepo.findByStaffId(staff.getStaffId());
        if (optionalDoctor.isPresent()) {
            var defaultFee = doctorFeeRepo.findByDoctorIdAndIsDefaultTrueAndIsActiveTrue(staff.getStaffId());
            if (defaultFee.isEmpty()) {
                CreateDoctorFeeReq feeReq = new CreateDoctorFeeReq();
                feeReq.setDoctorId(staff.getStaffId());
                feeReq.setFeeType("Regular Online Consultation Fee");
                feeReq.setAmount(java.math.BigDecimal.valueOf(500));
                feeReq.setDisplayOrder(0);
                feeReq.setIsDefault(Boolean.TRUE);
                feeReq.setIsCustom(Boolean.FALSE);
                try {
                    doctorFeeService.createDoctorFee(actor, staff.getStaffId(), feeReq);
                } catch (Exception e) {
                    log.warn("Failed to create default doctor fee for updated staffId={}: {}", staff.getStaffId(), e.getMessage());
                }
            }
        }

        return staffDetailHelper.buildStaffDetailsFromId(staff.getStaffId());
    }

    private StaffEntity upsertStaff(CurrentStaff actor, StaffUpsertReq req, boolean isEdit, String errorTitle) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();

        // Perform Upsert
        ResEither<HttpError, StaffEntity> upsertEither = doUpsert(actor, req, isEdit);
        if (upsertEither.isError()) {
            throw HttpException.fromError(errorTitle, upsertEither.getError());
        }

        // Return persisted staff entity
        return upsertEither.getValue();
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
