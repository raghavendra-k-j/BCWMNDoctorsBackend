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
import sentia.aryamba.clinic_mgmt.i18n.MFacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.utils.DateFns;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.context.FacilityHolidayUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.repository.FacilityHolidayRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
public class FacilityHolidayUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final FacilityHolidayDetailHelper facilityHolidayDetailHelper;
    private final FacilityHolidayRepository facilityHolidayRepository;
    private final TimeSlotGenerationService timeSlotGenerationService;



    public List<FacilityHolidayDetails> upsertFacilityHoliday(CurrentStaff actor, @Valid FacilityHolidayUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        boolean isUpdate = req.getTransId() != null && req.getTransId() > 0;
        boolean isDateRangeUpdate =
                req.getFromDate() != null && req.getToDate() != null;

        FacilityHolidayUpsertContext ctx = new FacilityHolidayUpsertContext();

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.FACILITY_HOLIDAY_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.FACILITY_HOLIDAY_CREATE);
        }

        if (isUpdate && !isDateRangeUpdate) {
            return updateMetadataOnly(actor, req);
        }

        if (!isUpdate) {
            req.setTransId(generateBatchId(req.getFacilityId()));
        }

        List<LocalDate> newDates =
                DateFns.getDatesBetween(req.getFromDate(), req.getToDate());

        // Existing active dates (only for update)
        List<FacilityHoliday> existing =
                isUpdate
                        ? facilityHolidayRepository
                        .findByFacilityIdAndTransIdAndIsActiveTrue(
                                req.getFacilityId(), req.getTransId())
                        : List.of();

        Set<LocalDate> existingDates =
                existing.stream()
                        .map(FacilityHoliday::getHolidayDate)
                        .collect(Collectors.toSet());

        // =====================================================
        // 2A️⃣ INACTIVATE REMOVED DATES (UPDATE ONLY)
        // =====================================================
        if (isUpdate) {
            existing.stream()
                    .filter(d -> !newDates.contains(d.getHolidayDate()))
                    .forEach(d -> {
                        d.setIsActive(false);
                        d.setUpdatedBy(actor.getId());
                        facilityHolidayRepository.save(d);
                    });
        }

        // =====================================================
        // 2B️⃣ INSERT / UPDATE DATES
        // =====================================================
        List<FacilityHolidayDetails> response = new ArrayList<>();

        for (LocalDate date : newDates) {

            // Duplicate check (skip same-batch existing dates)
            if (!existingDates.contains(date)) {
                /*boolean duplicate =
                        facilityHolidayRepository
                                .existsByFacilityIdAndHolidayDateAndIsActiveTrue(
                                        req.getFacilityId(), date);
*/
                boolean duplicate = facilityHolidayRepository
                        .existsOverlappingHoliday(req.getFacilityId(), req.getHolidayDate(),req.getHolidayId(),req.getFromTime(),req.getToTime());


                if (duplicate) {
                    throw HttpException.notFound(
                            ms.get(MFacilityHoliday
                                    .faciityholiday_exists_for_selecteddates_details)
                    );
                }
            }

            FacilityHoliday entity =
                    existing.stream()
                            .filter(e -> e.getHolidayDate().equals(date))
                            .findFirst()
                            .orElseGet(FacilityHoliday::new);

            FacilityHoliday oldEntity =
                    entity.getHolidayDate() != null ? entity.clone() : null;

            buildEntity(entity, req, actor, date);

            entity = facilityHolidayRepository.save(entity);

            if (oldEntity != null) {
                auditHelperService.auditUpdates(entity, oldEntity, actor);
            }

            response.add(
                    facilityHolidayDetailHelper
                            .buildFacilityHolidayEntity(entity)
            );

            timeSlotGenerationService.inactivateTimeslotsAtFacilityLevel(actor, entity.getHolidayDate(),entity.getFromTime(),entity.getToTime(),entity.getFacilityId());


        }

        return response;
        }


   /* @Transactional
    private ResEither<HttpError, FacilityHoliday> doUpdateFacilityHoliday(CurrentStaff actor, FacilityHolidayUpsertReq req, FacilityHolidayUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        boolean isCreateForDate = !ctx.isUpdate() ;

        boolean isUpdate = ctx.isUpdate();

            var validationError = performUniquenessValidation(req);
            if (validationError != null) {
                return ResEither.error(validationError);
            }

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


            if (existing != null)
            oldEntity = existing.clone();
        }


        FacilityHoliday entity = buildHolidayEntity(req, ctx);

        // Persist holiday Entity
        entity = facilityHolidayRepository.save(entity);

        // Audit Changes
        if (oldEntity != null) {
            auditHelperService.auditUpdates(entity, oldEntity, actor);
        }

        return ResEither.value(entity);
    }
*/
    private HttpError performUniquenessValidation(FacilityHolidayUpsertReq req) {

        boolean exists = facilityHolidayRepository
                .existsOverlappingHoliday(req.getFacilityId(), req.getHolidayDate(),req.getHolidayId(),req.getFromTime(),req.getToTime());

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


        // Fetch Facility holiday
        List<FacilityHoliday> facilityHolidayList = facilityHolidayRepository.findByFacilityIdAndTransIdAndIsActiveTrue(facilityId,transId);
        for(FacilityHoliday doctorNonWorkingDay : facilityHolidayList) {
            var entity = doctorNonWorkingDay;

            // If already inactive, silently return Facility holiday details
            if (Boolean.FALSE.equals(entity.getIsActive())) {
                throw HttpException.notFound(
                        ms.get(MFacilityHoliday
                                .facilityholiday_already_deleted)
                );
            }

            if(entity.getHolidayDate().isBefore(LocalDate.now()))
            {
                throw HttpException.notFound(
                        ms.get(MFacilityHoliday
                                .facilityholiday_can_not_be_deleted));
            }

            // Clone old entity for audit
            FacilityHoliday oldEntity = entity.clone();

            // Deactivate
            LocalDateTime now = LocalDateTime.now();
            entity.setIsActive(false);
            entity.setInactivatedAt(now);
            entity.setUpdatedBy(actor.getId());;

            // Persist holiday
            entity = facilityHolidayRepository.save(entity);

            // TODO: Cascade deactivation to related entities if needed

            // Audit Changes
            auditHelperService.auditUpdates(entity, oldEntity, actor);



            // Build and Return holiday Details
            doctorNonWorkingDayListUpdated.add(facilityHolidayDetailHelper.buildFacilityHolidayDetailsFromId(entity.getHolidayId()));

            timeSlotGenerationService.reActivateTimeslotsAtFacilityLevel(actor,doctorNonWorkingDay.getFromTime(),doctorNonWorkingDay.getToTime(),doctorNonWorkingDay.getHolidayDate(),doctorNonWorkingDay.getFacilityId());

        }

        return doctorNonWorkingDayListUpdated;

    }


    private Long generateBatchId(Long facilityId) {
        Long maxPregNo = facilityHolidayRepository.findMaxTransId(facilityId);

        return maxPregNo+1;
    }

    private boolean hasChanges(
            FacilityHoliday existing,
            FacilityHolidayUpsertReq req
    ) {
        return !Objects.equals(existing.getHolidayDate(), req.getHolidayDate())
                || !Objects.equals(existing.getFromTime(), req.getFromTime())
                || !Objects.equals(existing.getToTime(), req.getToTime())
                || !Objects.equals(existing.getReason(), req.getReason())
                || !Objects.equals(existing.getDescription(), req.getDescription());
    }

    // =====================================================
    // METADATA ONLY UPDATE
    // =====================================================
    private List<FacilityHolidayDetails> updateMetadataOnly(
            CurrentStaff actor,
            FacilityHolidayUpsertReq req) {

        List<FacilityHoliday> existing =
                facilityHolidayRepository
                        .findByFacilityIdAndTransIdAndIsActiveTrue(
                                req.getFacilityId(), req.getTransId());

        if (existing.isEmpty()) {
            throw HttpException.notFound("Facility Unavailability not found");
        }

        List<FacilityHolidayDetails> response = new ArrayList<>();

        for (FacilityHoliday entity : existing) {

            FacilityHoliday old = entity.clone();

            entity.setReason(req.getReason());
            entity.setDescription(req.getDescription());
            entity.setUpdatedBy(actor.getId());

            entity = facilityHolidayRepository.save(entity);

            auditHelperService.auditUpdates(entity, old, actor);

            response.add(
                    facilityHolidayDetailHelper
                            .buildFacilityHolidayEntity(entity)
            );
        }
        return response;
    }

    // =====================================================
    // HELPERS
    // =====================================================

    private void buildEntity(
            FacilityHoliday entity,
            FacilityHolidayUpsertReq req,
            CurrentStaff actor,
            LocalDate date
    ) {
        if (entity.getHolidayDate() == null) {
            entity.setFacilityId(req.getFacilityId());
            entity.setTransId(req.getTransId());
            entity.setBranchId(req.getBranchId());
            entity.setCreatedBy(actor.getId());
            entity.setIsActive(true);
        }

        entity.setHolidayDate(date);
        entity.setFromTime(req.getFromTime());
        entity.setToTime(req.getToTime());
        entity.setReason(req.getReason());
        entity.setDescription(req.getDescription());
        entity.setUpdatedBy(actor.getId());
    }

}
