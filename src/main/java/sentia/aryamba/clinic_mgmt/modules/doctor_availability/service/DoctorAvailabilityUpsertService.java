package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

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
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
@Validated
public class DoctorAvailabilityUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final DocAvailDetailHelper docAvaiDetailHelper;
    private final DoctorAvailabilityRepository doctorAvailabilityRepository;
    private final TimeSlotGenerationService timeSlotGenerationService;
    private final DoctorAvailabilityHelperService doctorAvailabilityHelperService;

    public DoctorAvailabilityDetails upsertDocAvailability(CurrentStaff actor, @Valid DoctorAvailabilityUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        DoctorUpsertContext ctx = new DoctorUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getDoctorAvailabilityId() != null && req.getDoctorAvailabilityId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_AVAILABILITY_EDIT);
            //TODO: Removed this permission. Since editing availability functionality is not there in UI.
        } else {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_AVAILABILITY_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            DoctorAvailability doctorAvailability = doctorAvailabilityHelperService.findActiveByIdInScopeOrThrow(actor, req.getDoctorAvailabilityId());
            ctx.setExistingDoctorAvailability(doctorAvailability);
        }

        // Do Update
        ResEither<HttpError, DoctorAvailability> upsertEither = doUpdateAvailability(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MDoctorAvailability.update_doctor_availability_failed_title) : ms.get(MDoctorAvailability.create_doctor_availability_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }


        // Build and Return availability Detail
        DoctorAvailability savedEntity = upsertEither.getValue();
        if (!ctx.isUpdate())
            timeSlotGenerationService.generateDoctorTimeslotsAsync(actor);
        else {

            if(timeSlotGenerationService.checkIsSlotsAvailableForAvailabilityId(savedEntity.getAvailabilityId()))
                timeSlotGenerationService.deleteSlotsByAvailability(savedEntity.getAvailabilityId());

            timeSlotGenerationService.updateTimeSlotMetaData(savedEntity.getAvailabilityId());

            timeSlotGenerationService.generateDoctorTimeslotsAsync(actor);

        }
        return docAvaiDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, DoctorAvailability> doUpdateAvailability(CurrentStaff actor, DoctorAvailabilityUpsertReq req, DoctorUpsertContext ctx) {
        // Perform Db Uniqueness Validation
//        if (!ctx.isUpdate()) {
            var validationError = performUniquenessValidation(req);
            if (validationError != null) {
                return ResEither.error(validationError);
            }
//        }

        // Build the Patient Entity
        DoctorAvailability oldEntity = ctx.isUpdate() ? ctx.getExistingDoctorAvailability().clone() : null;


        DoctorAvailability availabilityEntity = buildAvailabilityEntity(req, ctx);

        // Persist Patient Entity
        availabilityEntity = doctorAvailabilityRepository.save(availabilityEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(availabilityEntity, oldEntity, actor);
        }

        return ResEither.value(availabilityEntity);
    }


    // Build Patient Entity from Request and Context
    private DoctorAvailability buildAvailabilityEntity(DoctorAvailabilityUpsertReq req, DoctorUpsertContext ctx) {
        DoctorAvailability entity = ctx.isUpdate() ? ctx.getExistingDoctorAvailability() : new DoctorAvailability();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
            entity.setFacilityId(actor.getFacilityId());
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setBranchId(2000L); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());
        }
        entity.setUpdatedBy(actor.getId());
        entity.setDoctorId(req.getDoctorId());

        // Basic Fields
        entity.setConsultationType(req.getConsultationType());
        entity.setDayOfWeek(req.getDayOfWeek());
        entity.setStartTime(req.getStartTime());
        entity.setEndTime(req.getEndTime());

        // Contact Details
        entity.setSlotDuration(req.getSlotDuration());
        entity.setBreakSlots(req.getBreakSlots());
        entity.setBufferTime(req.getBufferTime());
        entity.setEffectiveFrom(req.getEffectiveFrom());
        entity.setEffectiveTo(req.getEffectiveTo());

        // Address Details
        entity.setGenerateSlotsOnFacHoliday(req.getGenerateSlotsOnFacHoliday());

        return entity;
    }

    private HttpError performUniquenessValidation(DoctorAvailabilityUpsertReq req) {

        LocalDateTime startDateTime = req.getEffectiveFrom().atTime(req.getStartTime());
        LocalDateTime endDateTime = req.getEffectiveTo().atTime(req.getEndTime());

        List<DoctorAvailability> existingAvailability = doctorAvailabilityRepository
                .findOverlappingAvailabilities(req.getDoctorId(),startDateTime , endDateTime,  req.getDoctorAvailabilityId());

        if (existingAvailability != null && existingAvailability.size() > 0) {
            boolean dayConflict = existingAvailability.stream().anyMatch(existing ->
                    existing.getDayOfWeek()
                            .stream()
                            .anyMatch(req.getDayOfWeek()::contains));

            if (dayConflict) {
                return HttpError.conflict("Availability exists for the selected dates!");
            }
        }

        return null;
    }


    public DoctorAvailabilityDetails deleteDoctorAvailability(CurrentStaff actor, Long doctorId, Long availabilityId) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.DOCTOR_AVAILABILITY_DELETE);
        DoctorAvailabilityDetails doctorAvailabilityDetails = new DoctorAvailabilityDetails();


        // Fetch Availability
        DoctorAvailability doctorAvailabilityEntity = doctorAvailabilityRepository.findByDoctorIdAndAvailabilityIdAndIsActiveTrue(doctorId, availabilityId);

        if (doctorAvailabilityEntity == null) {
            throw new RuntimeException("Doctor availability not found");
        }


        if (Boolean.TRUE.equals(doctorAvailabilityEntity.getIsActive())) {


            // Clone old entity for audit
            DoctorAvailability oldEntity = doctorAvailabilityEntity.clone();

            // Deactivate
            LocalDateTime now = LocalDateTime.now();
            doctorAvailabilityEntity.setIsActive(false);
            doctorAvailabilityEntity.setInactivatedAt(now);
            doctorAvailabilityEntity.setUpdatedBy(actor.getId());

            // Persist Patient
            doctorAvailabilityEntity = doctorAvailabilityRepository.save(doctorAvailabilityEntity);

            // TODO: Cascade deactivation to related entities if needed

            // Audit Changes
            auditHelperService.auditUpdates(doctorAvailabilityEntity, oldEntity, actor);

            if(timeSlotGenerationService.checkIsSlotsAvailableForAvailabilityId(doctorAvailabilityEntity.getAvailabilityId()))
                timeSlotGenerationService.deleteSlotsByAvailability(doctorAvailabilityEntity.getAvailabilityId());

            // Build and Return Patient Details
            doctorAvailabilityDetails = docAvaiDetailHelper.buildDoctorNonWorkingDaysFromId(doctorAvailabilityEntity.getDoctorId(), doctorAvailabilityEntity.getAvailabilityId());

        }

        return doctorAvailabilityDetails;

    }
}
