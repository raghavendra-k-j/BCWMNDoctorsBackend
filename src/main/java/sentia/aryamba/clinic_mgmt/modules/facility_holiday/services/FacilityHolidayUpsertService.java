package sentia.aryamba.clinic_mgmt.modules.facility_holiday.services;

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
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.i18n.MFacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.context.FacilityHolidayUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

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
    private final FacilityHolidayReplaceHelper facilityHolidayReplaceHelper;



    public List<FacilityHolidayDetails> upsertFacilityHoliday(CurrentStaff actor, @Valid FacilityHolidayUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        List<FacilityHolidayDetails> doctorNonworkingDaysDetailsList = new ArrayList<>();


        // Prepare Context
        FacilityHolidayUpsertContext ctx = new FacilityHolidayUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getTransId() != null && req.getTransId() != 0);// transid id used instead of holiday id bcz if i use holiday id then only one row gets updated

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.FACILITY_HOLIDAY_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.FACILITY_HOLIDAY_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            List<FacilityHoliday> existingPatient = facilityHolidayHelperService.findActiveByIdInScopeOrThrow(actor, req.getFacilityId(),req.getTransId());
            ctx.setExistingFacilityHolidayList(existingPatient);

            existingPatient.forEach(h -> h.setHolidayDate(h.getHolidayDate()));

            Map<LocalDate, FacilityHoliday> existingHolidayMap =
                    existingPatient.stream()
                            .collect(Collectors.toMap(
                                    FacilityHoliday::getExistingHolidayDate,
                                    h -> h));
            ctx.setExistingHolidayMap(existingHolidayMap);
        }

        List<LocalDate> leaveDateList = DateFns.getDatesBetween(req.getFromDate(),req.getToDate());

        // 🔥 NEW: replace date range (only for update)
        if (ctx.isUpdate()) {
            facilityHolidayReplaceHelper.replaceDateRange(
                    actor,
                    req.getFacilityId(),
                    req.getTransId(),
                    leaveDateList
            );
        }

        FacilityHoliday savedEntity = null;
        if(!ctx.isUpdate())
        {
        Long batchId = generateBatchId(actor.getFacilityId(),actor.getBranchId());
        req.setTransId(batchId);
        }
        for(LocalDate date : leaveDateList) {
            // Do Update
            req.setHolidayDate(date);
            /*if (ctx.isUpdate()) {
                FacilityHoliday existingHoliday = facilityHolidayHelperService.findActiveByIdInScopeOrThrow(actor, req.getFacilityId(),req.getTransId(),date);
//                ctx.setExistingHolidayByDate(date,existingPatient);
                ctx.setExistingFacilityHoliday(existingHoliday);
            }*/
            ResEither<HttpError, FacilityHoliday> upsertEither = doUpdateFacilityHoliday(actor, req, ctx);
            if (upsertEither.isError()) {
                String title = ctx.isUpdate() ? ms.get(MFacilityHoliday.create_facility_holiday_failed_title) : ms.get(MFacilityHoliday.update_facility_holiday_failed_title);
                throw HttpException.fromError(title, upsertEither.getError());
            }
            savedEntity = upsertEither.getValue();
            doctorNonworkingDaysDetailsList.add(facilityHolidayDetailHelper.buildFacilityHolidayEntity(savedEntity));
        }

        // Do Update
//        ResEither<HttpError, FacilityHoliday> upsertEither = doUpdatePatient(actor, req, ctx);
       /* if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }



        // Build and Return patient Detail
        FacilityHoliday savedEntity = upsertEither.getValue();*/

        return doctorNonworkingDaysDetailsList;
    }

    @Transactional
    private ResEither<HttpError, FacilityHoliday> doUpdateFacilityHoliday(CurrentStaff actor, FacilityHolidayUpsertReq req, FacilityHolidayUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        boolean isCreateForDate = !ctx.isUpdate() ;

        boolean isUpdate = ctx.isUpdate();

//        if(isCreateForDate || isUpdate) {
            var validationError = performUniquenessValidation(req);
            if (validationError != null) {
                return ResEither.error(validationError);
            }
//        }

        FacilityHoliday oldEntity = null;

        if (ctx.isUpdate()) {
            FacilityHoliday existing =
                    ctx.getExistingHolidayMap().get(req.getExistingHolidayDate());
            ctx.setExistingFacilityHoliday(existing);

            if (ctx.getExistingFacilityHoliday() != null) {

                boolean changed = hasChanges(
                        ctx.getExistingFacilityHoliday(),
                        req
                );

                if (!changed) {
                    return ResEither.error(
                            HttpError.badRequest("No changes made")
                    );
                }
            }


           /* if (existing == null) {
                return ResEither.error(
                        HttpError.notFound("Holiday not found for date " + req.getHolidayDate())
                );
            }
*/
            if (existing != null)
            oldEntity = existing.clone();
        }

        // Build the Patient Entity
//        FacilityHoliday oldPatientEntity = ctx.isUpdate() ? ctx.getExistingFacilityHoliday().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        FacilityHoliday entity = buildHolidayEntity(req, ctx);

        // Persist holiday Entity
        entity = facilityHolidayRepository.save(entity);

        // Audit Changes
        if (oldEntity != null) {
            auditHelperService.auditUpdates(entity, oldEntity, actor);
        }

        return ResEither.value(entity);
    }

    private HttpError performUniquenessValidation(FacilityHolidayUpsertReq req) {

        boolean exists = facilityHolidayRepository
                .existsOverlappingHoliday(req.getFacilityId(), req.getHolidayDate(),req.getTransId());

        if (exists) {
            return HttpError.conflict(ms.get(MFacilityHoliday.faciityholiday_exists_for_selecteddates_details));

        }

        return null;
    }

    // Build holiday Entity from Request and Context
    private FacilityHoliday buildHolidayEntity(FacilityHolidayUpsertReq req, FacilityHolidayUpsertContext ctx) {
        FacilityHoliday entity = ctx.isUpdate() ? ctx.getExistingFacilityHoliday() : new FacilityHoliday();

        CurrentStaff actor = ctx.getActor();
        if(entity == null)
            entity = new FacilityHoliday();

        if (!ctx.isUpdate() || ctx.getExistingFacilityHoliday() == null ) {
//            entity.setAvailabilityId(req.getDoctorAvailabilityId()); AUto increment column
            entity.setFacilityId(actor.getFacilityId());
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setBranchId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());
            entity.setTransId(req.getTransId());
        }
        entity.setUpdatedBy(actor.getId());;
        entity.setHolidayDate(req.getHolidayDate());

        // Basic Fields
        entity.setDescription(req.getDescription());
        entity.setRecurrenceType(req.getRecurrenceType());
        entity.setReason(req.getReason());
        entity.setFromTime(req.getFromTime());
        entity.setToTime(req.getToTime());

        return entity;
    }

    public List<FacilityHolidayDetails> cancelHoliDay(CurrentStaff actor,Long facilityId, Long transId) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.FACILITY_HOLIDAY_DELETE);
        List<FacilityHolidayDetails> doctorNonWorkingDayListUpdated = new ArrayList<>();

        // Sanitize reason
//        reason = StringUtils.trimToNull(reason);

        // Fetch Facility holiday
//        List<FacilityHoliday> doctorNonWorkingDayList = facilityHolidayHelperService.findByIdInScopeOrThrow(actor, facilityId,transId);
        List<FacilityHoliday> facilityHolidayList = facilityHolidayRepository.findByFacilityIdAndTransIdAndIsActiveTrue(facilityId,transId);
        for(FacilityHoliday doctorNonWorkingDay : facilityHolidayList) {
            var entity = doctorNonWorkingDay;

            // If already inactive, silently return Facility holiday details
            if (Boolean.FALSE.equals(entity.getIsActive())) {
                continue;
//                return docNonWorkingDaysDetailHelper.buildPatientDetailsFromId(patientEntity.getDoctorId(), patientEntity.getBatchId(),patientEntity.getLeaveId());
            }

            // Clone old entity for audit
            FacilityHoliday oldEntity = entity.clone();

            // Deactivate
            LocalDateTime now = LocalDateTime.now();
            entity.setIsActive(false);
            entity.setInactivatedAt(now);
//            patientEntity.setInactivatedReason(reason);
            entity.setUpdatedBy(actor.getId());;

            // Persist holiday
            entity = facilityHolidayRepository.save(entity);

            // TODO: Cascade deactivation to related entities if needed

            // Audit Changes
            auditHelperService.auditUpdates(entity, oldEntity, actor);

//        timeSlotGenerationService.inactivateDoctorTimeslots(actor,doctorNonWorkingDaysEntity.getDoctorId(),doctorNonWorkingDaysEntity.getLeaveDate(),doctorNonWorkingDaysEntity.getFromDateTime(),doctorNonWorkingDaysEntity.getToDateTime()); TODO


            // Build and Return holiday Details
            doctorNonWorkingDayListUpdated.add(facilityHolidayDetailHelper.buildFacilityHolidayDetailsFromId(entity.getHolidayId()));
        }

        return doctorNonWorkingDayListUpdated;

    }


/*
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
*/

    private Long generateBatchId(Long facilityId,Long branchId) {
        Long maxPregNo = facilityHolidayRepository.findMaxTransId(facilityId,branchId);

        return maxPregNo+1;
    }

    private boolean hasChanges(
            FacilityHoliday existing,
            FacilityHolidayUpsertReq req
    ) {
        return !Objects.equals(existing.getHolidayDate(), req.getHolidayDate())
//                || !Objects.equals(existing.getFromDate(), req.getFromDate())
//                || !Objects.equals(existing.getToDate(), req.getToDate())
                || !Objects.equals(existing.getFromTime(), req.getFromTime())
                || !Objects.equals(existing.getToTime(), req.getToTime())
                || !Objects.equals(existing.getReason(), req.getReason())
                || !Objects.equals(existing.getDescription(), req.getDescription());
    }

}
