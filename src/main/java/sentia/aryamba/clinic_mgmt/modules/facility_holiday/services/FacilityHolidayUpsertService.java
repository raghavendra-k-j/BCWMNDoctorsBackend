package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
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
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.context.FacilityHolidayUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class FacilityHolidayUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final FacilityHolidayHelperService facilityHolidayHelperService;
    private final FacilityHolidayDetailHelper facilityHolidayDetailHelper;
    private final FacilityHolidayRepository facilityHolidayRepository;
    private final TimeSlotGenerationService timeSlotGenerationService;



    public FacilityHolidayDetails upsertFacilityHoliday(CurrentStaff actor, @Valid FacilityHolidayUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        FacilityHolidayUpsertContext ctx = new FacilityHolidayUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getHolidayId() != null && req.getHolidayId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.PATIENT_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            FacilityHoliday existingPatient = facilityHolidayHelperService.findActiveByIdInScopeOrThrow(actor, req.getHolidayId());
            ctx.setExistingFacilityHoliday(existingPatient);
        }

        // Do Update
        ResEither<HttpError, FacilityHoliday> upsertEither = doUpdatePatient(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }



        // Build and Return patient Detail
        FacilityHoliday savedEntity = upsertEither.getValue();

        return facilityHolidayDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, FacilityHoliday> doUpdatePatient(CurrentStaff actor, FacilityHolidayUpsertReq req, FacilityHolidayUpsertContext ctx) {
        // Perform Db Uniqueness Validation
       /* var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }*/

        // Build the Patient Entity
        FacilityHoliday oldPatientEntity = ctx.isUpdate() ? ctx.getExistingFacilityHoliday().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        FacilityHoliday patientEntity = buildPatientEntity(req, ctx);

        // Persist Patient Entity
        patientEntity = facilityHolidayRepository.save(patientEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
        }

        return ResEither.value(patientEntity);
    }

    // Build Patient Entity from Request and Context
    private FacilityHoliday buildPatientEntity(FacilityHolidayUpsertReq req, FacilityHolidayUpsertContext ctx) {
        FacilityHoliday entity = ctx.isUpdate() ? ctx.getExistingFacilityHoliday() : new FacilityHoliday();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
//            entity.setAvailabilityId(req.getDoctorAvailabilityId()); AUto increment column
            entity.setFacilityId(actor.getFacilityId());
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setBranchId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());
        }
        entity.setUpdatedBy(actor.getId());
        entity.setHolidayDate(req.getHolidayDate());

        // Basic Fields
        entity.setDescription(req.getDescription());
        entity.setRecurrenceType(req.getRecurrenceType());

        return entity;
    }

    public FacilityHolidayDetails cancelHoliday(CurrentStaff actor, Long holidayId, @NotBlank String reason) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.PATIENT_DEACTIVATE);

        // Sanitize reason
        reason = StringUtils.trimToNull(reason);

        // Fetch Patient
        var patientEntity = facilityHolidayHelperService.findByIdInScopeOrThrow(actor, holidayId);

        // If already inactive, silently return patient details
        if (Boolean.FALSE.equals(patientEntity.getIsActive())) {
            return facilityHolidayDetailHelper.buildPatientDetailsFromId(patientEntity.getHolidayId());
        }

        // Clone old entity for audit
        FacilityHoliday oldEntity = patientEntity.clone();

        // Deactivate
        LocalDateTime now = LocalDateTime.now();
        patientEntity.setIsActive(false);
        patientEntity.setInactivatedAt(now);
        patientEntity.setInactivatedReason(reason);
        patientEntity.setUpdatedBy(actor.getId());

        // Persist Patient
        patientEntity = facilityHolidayRepository.save(patientEntity);

        // TODO: Cascade deactivation to related entities if needed

        // Audit Changes
        auditHelperService.auditUpdates(patientEntity, oldEntity, actor);

//        timeSlotGenerationService.inactivateDoctorTimeslots(actor,doctorNonWorkingDaysEntity.getDoctorId(),doctorNonWorkingDaysEntity.getLeaveDate(),doctorNonWorkingDaysEntity.getFromDateTime(),doctorNonWorkingDaysEntity.getToDateTime()); TODO


        // Build and Return Patient Details
        return facilityHolidayDetailHelper.buildPatientDetailsFromId(patientEntity.getHolidayId());
    }
}
