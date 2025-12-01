package sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

@Service
@RequiredArgsConstructor
@Validated
public class DoctorNonWorkingDaysUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final DoctorNonWorkingDaysHelperService doctorNonWorkingDaysHelperService;
    private final DocNonWorkingDaysDetailHelper docNonWorkingDaysDetailHelper;
    private final DoctorNonWorkingDayRepository doctorNonWorkingDayRepository;
    private final TimeSlotGenerationService timeSlotGenerationService;

    public DoctorNonworkingDaysDetails upsertDocNonWorkingDays(CurrentStaff actor, @Valid DoctorNonWorkingDaysUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        DoctorNonWorkingDaysUpsertContext ctx = new DoctorNonWorkingDaysUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getDoctorNonworkingDaysId() != null && req.getDoctorNonworkingDaysId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            DoctorNonWorkingDay existingDoctorNonWorkingday = doctorNonWorkingDaysHelperService.findActiveByIdInScopeOrThrow(actor, req.getDoctorNonworkingDaysId());
            ctx.setExistingDoctorNonWorkingDays(existingDoctorNonWorkingday);
        }

        // Do Update
        ResEither<HttpError, DoctorNonWorkingDay> upsertEither = doUpdateDocNonWorkingDays(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }



        // Build and Return patient Detail
        DoctorNonWorkingDay savedEntity = upsertEither.getValue();
        return docNonWorkingDaysDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, DoctorNonWorkingDay> doUpdateDocNonWorkingDays(CurrentStaff actor, DoctorNonWorkingDaysUpsertReq req, DoctorNonWorkingDaysUpsertContext ctx) {
        // Perform Db Uniqueness Validation
       /* var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }*/

        // Build the Patient Entity
        DoctorNonWorkingDay oldDocNonWorkingDaysEntity = ctx.isUpdate() ? ctx.getExistingDoctorNonWorkingDays().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        DoctorNonWorkingDay doctorNonWorkingDaysEntity = buildDocNonWorkingDayEntity(req, ctx);

        // Persist Patient Entity
        doctorNonWorkingDaysEntity = doctorNonWorkingDayRepository.save(doctorNonWorkingDaysEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(doctorNonWorkingDaysEntity, oldDocNonWorkingDaysEntity, actor);
        }

        timeSlotGenerationService.inactivateDoctorTimeslots(actor,doctorNonWorkingDaysEntity.getDoctorId(),doctorNonWorkingDaysEntity.getLeaveDate(),doctorNonWorkingDaysEntity.getFromDateTime(),doctorNonWorkingDaysEntity.getToDateTime());

        return ResEither.value(doctorNonWorkingDaysEntity);
    }


    // Build Patient Entity from Request and Context
    private DoctorNonWorkingDay buildDocNonWorkingDayEntity(DoctorNonWorkingDaysUpsertReq req, DoctorNonWorkingDaysUpsertContext ctx) {
        DoctorNonWorkingDay entity = ctx.isUpdate() ? ctx.getExistingDoctorNonWorkingDays() : new DoctorNonWorkingDay();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
//            entity.setAvailabilityId(req.getDoctorAvailabilityId()); AUto increment column
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setBranchId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());
        }
        entity.setUpdatedBy(actor.getId());
        entity.setDoctorId(req.getDoctorId());

        // Basic Fields
        entity.setLeaveDate(req.getLeaveDate());
        entity.setFromDateTime(req.getFromTime());
        entity.setToDateTime(req.getToTime());
        entity.setDescription(req.getDescription());


        return entity;
    }
}
