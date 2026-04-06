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
import sentia.aryamba.clinic_mgmt.i18n.MDoctorNonWorkingDays;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.repository.DoctorNonWorkingDayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Validated
public class DoctorNonWorkingDaysUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final DoctorNonWorkingDayRepository doctorNonWorkingDayRepository;
    private final TimeSlotGenerationService timeSlotGenerationService;
    private final DocNonWorkingDaysDetailHelper docNonWorkingDaysDetailHelper;

    // =====================================================
    // PUBLIC API
    // =====================================================

    @Transactional
    public List<DoctorNonworkingDaysDetails> upsertDocNonWorkingDays(
            CurrentStaff actor,
            @Valid DoctorNonWorkingDaysUpsertReq req
    ) {

        StringTrimmer.trimAllStringsToNull(req);

        boolean isUpdate = req.getBatchId() != null && req.getBatchId() > 0;
        boolean isDateRangeUpdate =
                req.getLeaveFromDate() != null && req.getLeaveToDate() != null;

        // ---------------- Permission ----------------
        if (isUpdate) {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_UNAVAILABILITY_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_UNAVAILABILITY_CREATE);
        }

        // =====================================================
        // 1️⃣ UPDATE – METADATA ONLY (NO DATE CHANGE)
        // =====================================================
        if (isUpdate && !isDateRangeUpdate) {
            return updateMetadataOnly(actor, req);
        }

        // =====================================================
        // 2️⃣ CREATE or DATE-RANGE UPDATE
        // =====================================================
        if (!isUpdate) {
            req.setBatchId(generateBatchId(req.getDoctorId()));
        }

        List<LocalDate> newDates =
                DateFns.getDatesBetween(req.getLeaveFromDate(), req.getLeaveToDate());

        // Existing active dates (only for update)
        List<DoctorNonWorkingDay> existing =
                isUpdate
                        ? doctorNonWorkingDayRepository
                        .findByDoctorIdAndBatchIdAndIsActiveTrue(
                                req.getDoctorId(), req.getBatchId())
                        : List.of();

        Set<LocalDate> existingDates =
                existing.stream()
                        .map(DoctorNonWorkingDay::getLeaveDate)
                        .collect(Collectors.toSet());

        // =====================================================
        // 2A️⃣ INACTIVATE REMOVED DATES (UPDATE ONLY)
        // =====================================================
        if (isUpdate) {
            existing.stream()
                    .filter(d -> !newDates.contains(d.getLeaveDate()))
                    .forEach(d -> {
                        d.setIsActive(false);
                        d.setUpdatedBy(actor.getId());
                        doctorNonWorkingDayRepository.save(d);
                    });
        }

        // =====================================================
        // 2B️⃣ INSERT / UPDATE DATES
        // =====================================================
        List<DoctorNonworkingDaysDetails> response = new ArrayList<>();

        for (LocalDate date : newDates) {

            // Duplicate check (skip same-batch existing dates)
            if (!existingDates.contains(date)) {
                boolean duplicate =
                        doctorNonWorkingDayRepository
                                .existsOverlappingDoctorHoliday(
                                        req.getDoctorId(), date,req.getDoctorNonworkingDaysId(),req.getFromTime(),req.getToTime());


                if (duplicate) {
                    throw HttpException.notFound(
                            ms.get(MDoctorNonWorkingDays
                                    .doctorunavailability_exists_for_selecteddates_details)
                    );
                }
            }

            DoctorNonWorkingDay entity =
                    existing.stream()
                            .filter(e -> e.getLeaveDate().equals(date))
                            .findFirst()
                            .orElseGet(DoctorNonWorkingDay::new);

            DoctorNonWorkingDay oldEntity =
                    entity.getLeaveDate() != null ? entity.clone() : null;

            buildEntity(entity, req, actor, date);

            entity = doctorNonWorkingDayRepository.save(entity);

            if (oldEntity != null) {
                auditHelperService.auditUpdates(entity, oldEntity, actor);
            }

            response.add(
                    docNonWorkingDaysDetailHelper
                            .buildNonWorkingDetailsFromEntity(entity)
            );

            timeSlotGenerationService.inactivateTimeslots(actor, entity.getLeaveDate(),entity.getFromDateTime(),entity.getToDateTime(),entity.getDoctorId());
        }

        return response;
    }

    // =====================================================
    // METADATA ONLY UPDATE
    // =====================================================
    private List<DoctorNonworkingDaysDetails> updateMetadataOnly(
            CurrentStaff actor,
            DoctorNonWorkingDaysUpsertReq req
    ) {

        List<DoctorNonWorkingDay> existing =
                doctorNonWorkingDayRepository
                        .findByDoctorIdAndBatchIdAndIsActiveTrue(
                                req.getDoctorId(), req.getBatchId());

        if (existing.isEmpty()) {
            throw HttpException.notFound("Non-working days not found");
        }

        List<DoctorNonworkingDaysDetails> response = new ArrayList<>();

        for (DoctorNonWorkingDay entity : existing) {

            DoctorNonWorkingDay old = entity.clone();

            entity.setReason(req.getReason());
            entity.setDescription(req.getDescription());
            entity.setUpdatedBy(actor.getId());

            entity = doctorNonWorkingDayRepository.save(entity);

            auditHelperService.auditUpdates(entity, old, actor);

            response.add(
                    docNonWorkingDaysDetailHelper
                            .buildNonWorkingDetailsFromEntity(entity)
            );
        }
        return response;
    }

    // =====================================================
    // HELPERS
    // =====================================================

    private void buildEntity(
            DoctorNonWorkingDay entity,
            DoctorNonWorkingDaysUpsertReq req,
            CurrentStaff actor,
            LocalDate date
    ) {
        if (entity.getLeaveId() == null) {
            entity.setDoctorId(req.getDoctorId());
            entity.setBatchId(req.getBatchId());
            entity.setBranchId(2000L);
            entity.setCreatedBy(actor.getId());
            entity.setIsActive(true);
        }

        entity.setLeaveDate(date);
        entity.setFromDateTime(req.getFromTime());
        entity.setToDateTime(req.getToTime());
        entity.setReason(req.getReason());
        entity.setDescription(req.getDescription());
        entity.setUpdatedBy(actor.getId());
    }

    private void inactivateTimeslots(CurrentStaff actor, DoctorNonWorkingDay entity) {
        if (!timeSlotGenerationService.isTimeSlotsAvailable(entity.getLeaveDate())) {
            return;
        }

        LocalDateTime from = entity.getFromDateTime() != null
                ? entity.getLeaveDate().atTime(entity.getFromDateTime())
                : null;

        LocalDateTime to = entity.getToDateTime() != null
                ? entity.getLeaveDate().atTime(entity.getToDateTime())
                : null;

        timeSlotGenerationService.inactivateDoctorTimeslots(
                actor,
                entity.getDoctorId(),
                entity.getLeaveDate(),
                from,
                to
        );
    }

    private Long generateBatchId(Long doctorId) {
        Long max = doctorNonWorkingDayRepository.findMaxBatchId(doctorId);
        return max == null ? 1 : max + 1;
    }
}


/*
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
    private final DoctorNonWorkingDayReplaceHelper doctorNonWorkingDayReplaceHelper;

    public List<DoctorNonworkingDaysDetails> upsertDocNonWorkingDays(CurrentStaff actor, @Valid DoctorNonWorkingDaysUpsertReq req) {
        List<DoctorNonworkingDaysDetails> doctorNonworkingDaysDetailsList = new ArrayList<>();
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        DoctorNonWorkingDaysUpsertContext ctx = new DoctorNonWorkingDaysUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getBatchId() != null && req.getBatchId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_NONWORKING_DAYS_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_NONWORKING_DAYS_CREATE);
        }

        */
/*//*
/ Fetch Active Doctor non-working day for Update
        if (ctx.isUpdate()) {
            List<DoctorNonWorkingDay> existingDoctorNonWorkingday = doctorNonWorkingDaysHelperService.findActiveByIdInScopeOrThrow(actor, req.getBatchId(),req.getDoctorId());
            ctx.setExistingDoctorNonWorkingDays(existingDoctorNonWorkingday.get(0));
        }
*//*


        if (ctx.isUpdate()) {
            List<DoctorNonWorkingDay> existingDays =
                    doctorNonWorkingDayRepository
                            .findByDoctorIdAndBatchIdAndIsActiveTrue(
                                    req.getDoctorId(),
                                    req.getBatchId()
                            );

            ctx.setExistingDays(existingDays);
        }

        Set<LocalDate> existingDates =
                ctx.isUpdate()
                        ? ctx.getExistingDays()
                        .stream()
                        .map(DoctorNonWorkingDay::getLeaveDate)
                        .collect(Collectors.toSet())
                        : Set.of();

        List<LocalDate> leaveDateList = DateFns.getDatesBetween(req.getLeaveFromDate(), req.getLeaveToDate());

        // 🔥 NEW: replace date range (only for update)
        if (ctx.isUpdate()) {
            doctorNonWorkingDayReplaceHelper.replaceDateRange(
                    actor,
                    req.getDoctorId(),
                    req.getBatchId(),
                    leaveDateList
            );
        }


        DoctorNonWorkingDay savedEntity = null;
        if (!ctx.isUpdate()){
            Long batchId = generateBatchId(req.getDoctorId());
        req.setBatchId(batchId);
    }
        for(LocalDate date : leaveDateList) {
            // Do Update
            req.setLeaveDate(date);
            if (ctx.isUpdate()) {
                DoctorNonWorkingDay existingHoliday = doctorNonWorkingDaysHelperService.findActiveByIdInScopeOrThrow(actor, req.getBatchId(),req.getDoctorId(),date);
//                ctx.setExistingHolidayByDate(date,existingPatient);
                ctx.setExistingDoctorNonWorkingDays(existingHoliday);
            }
            ResEither<HttpError, DoctorNonWorkingDay> upsertEither = doUpdateDocNonWorkingDays(actor, req, ctx);
            if (upsertEither.isError()) {
                String title = ctx.isUpdate() ? ms.get(MDoctorNonWorkingDays.create_doctor_failed_title) : ms.get(MDoctorNonWorkingDays.create_doctor_failed_title);
                throw HttpException.fromError(title, upsertEither.getError());
            }
            savedEntity = upsertEither.getValue();
            doctorNonworkingDaysDetailsList.add(docNonWorkingDaysDetailHelper.buildNonWorkingDetailsFromEntity(savedEntity));
        }

        for(LocalDate date : leaveDateList) {
            if (timeSlotGenerationService.isTimeSlotsAvailable(date)) {
                LocalDateTime fromTime = null, toTime = null;

                if(savedEntity.getFromDateTime() != null)
                fromTime = date.atTime(savedEntity.getFromDateTime());

                if(savedEntity.getToDateTime() != null)
                toTime = date.atTime(savedEntity.getToDateTime());

                timeSlotGenerationService.inactivateDoctorTimeslots(actor, savedEntity.getDoctorId(), date, fromTime, toTime);
            }
        }


        // Build and Return patient Detail
//        DoctorNonWorkingDay savedEntity = upsertEither.getValue();
        return doctorNonworkingDaysDetailsList;
    }

    @Transactional
    private ResEither<HttpError, DoctorNonWorkingDay> doUpdateDocNonWorkingDays(CurrentStaff actor, DoctorNonWorkingDaysUpsertReq req, DoctorNonWorkingDaysUpsertContext ctx) {

//        boolean isCreateForDate =
//                !ctx.isUpdate() || ctx.getExistingDoctorNonWorkingDays() == null;

        boolean isCreate = !ctx.isUpdate();

        boolean isDateChanged = ctx.isUpdate()
                && ctx.getExistingDoctorNonWorkingDays() != null
                && !ctx.getExistingDoctorNonWorkingDays()
                .getLeaveDate()
                .equals(req.getLeaveDate());

        // Perform Db Uniqueness Validation
        if(isCreate || isDateChanged) {
            var validationError = performUniquenessValidation(req, ctx);
            if (validationError != null) {
                return ResEither.error(validationError);
            }
        }

        DoctorNonWorkingDay oldEntity = null;

        if (ctx.isUpdate()) {
            DoctorNonWorkingDay existing =
                    ctx.getExistingDoctorNonWorkingDays();

           */
/* if (existing == null) {
                return ResEither.error(
                        HttpError.notFound("Holiday not found for date " + req.getHolidayDate())
                );
            }
*//*

            if (existing != null)
                oldEntity = existing.clone();
        }

        // Build the Patient Entity
//        DoctorNonWorkingDay oldDocNonWorkingDaysEntity = ctx.isUpdate() ? ctx.getExistingDoctorNonWorkingDays().clone() : null;

*/
/*//*
/       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*//*


        DoctorNonWorkingDay doctorNonWorkingDaysEntity = buildDocNonWorkingDayEntity(req, ctx);

        // Persist Patient Entity
        doctorNonWorkingDaysEntity = doctorNonWorkingDayRepository.save(doctorNonWorkingDaysEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(doctorNonWorkingDaysEntity, oldEntity, actor);
        }


        return ResEither.value(doctorNonWorkingDaysEntity);
    }


    // Build doctor non working day Entity from Request and Context
    private DoctorNonWorkingDay buildDocNonWorkingDayEntity(DoctorNonWorkingDaysUpsertReq req, DoctorNonWorkingDaysUpsertContext ctx) {
        DoctorNonWorkingDay entity = ctx.isUpdate() ? ctx.getExistingDoctorNonWorkingDays() : new DoctorNonWorkingDay();

        CurrentStaff actor = ctx.getActor();

        if(entity == null)
            entity = new DoctorNonWorkingDay();

        if (!ctx.isUpdate() || ctx.getExistingDoctorNonWorkingDays() == null) {
//            entity.setAvailabilityId(req.getDoctorAvailabilityId()); AUto increment column
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setBranchId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());

            entity.setBatchId(req.getBatchId());
        }
        entity.setUpdatedBy(actor.getId());;
        entity.setDoctorId(req.getDoctorId());

        // Basic Fields
        entity.setLeaveDate(req.getLeaveDate());
        entity.setFromDateTime(req.getFromTime());
        entity.setToDateTime(req.getToTime());
        entity.setDescription(req.getDescription());
        entity.setReason(req.getReason());


        return entity;
    }

    private Long generateBatchId(Long doctorId) {
        Long maxPregNo = doctorNonWorkingDayRepository.findMaxBatchId(doctorId);

        return maxPregNo+1;
    }

    private HttpError performUniquenessValidation(DoctorNonWorkingDaysUpsertReq req, DoctorNonWorkingDaysUpsertContext ctx) {

//        if (!ctx.isUpdate()) {
            boolean exists = doctorNonWorkingDayRepository
                    .existsOverlappingDoctorNonWorkingDays(req.getDoctorId(), req.getLeaveDate());

            if (exists) {
                return HttpError.conflict(ms.get(MDoctorNonWorkingDays.doctorunavailability_exists_for_selecteddates_details));

            }
//        }

        return null;
    }
}
*/
