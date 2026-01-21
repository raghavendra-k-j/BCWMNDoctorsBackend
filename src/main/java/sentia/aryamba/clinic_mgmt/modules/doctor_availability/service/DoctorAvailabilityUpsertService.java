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
import sentia.aryamba.clinic_mgmt.i18n.MFacilityHoliday;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.context.FacilityHolidayUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;


@Service
@RequiredArgsConstructor
@Validated
public class DoctorAvailabilityUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final DoctorAvailHelperService patientHelperService;
    private final DocAvailDetailHelper patientDetailHelper;
    private final DoctorAvailabilityRepository patientRepo;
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
        } else {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_AVAILABILITY_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            DoctorAvailability existingPatient = doctorAvailabilityHelperService.findActiveByIdInScopeOrThrow(actor, req.getDoctorAvailabilityId());
            ctx.setExistingDoctorAvailability(existingPatient);
        }

        // Do Update
        ResEither<HttpError, DoctorAvailability> upsertEither = doUpdatePatient(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }



        // Build and Return patient Detail
        DoctorAvailability savedEntity = upsertEither.getValue();
        if(!ctx.isUpdate())
            timeSlotGenerationService.generateDoctorTimeslotsAsync(savedEntity,actor);
        return patientDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, DoctorAvailability> doUpdatePatient(CurrentStaff actor, DoctorAvailabilityUpsertReq req, DoctorUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req);
        if (validationError != null) {
            return ResEither.error(validationError);
        }

        // Build the Patient Entity
        DoctorAvailability oldPatientEntity = ctx.isUpdate() ? ctx.getExistingDoctorAvailability().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        DoctorAvailability patientEntity = buildPatientEntity(req, ctx);

        // Persist Patient Entity
        patientEntity = patientRepo.save(patientEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
        }

        return ResEither.value(patientEntity);
    }


    // Build Patient Entity from Request and Context
    private DoctorAvailability buildPatientEntity(DoctorAvailabilityUpsertReq req, DoctorUpsertContext ctx) {
        DoctorAvailability entity = ctx.isUpdate() ? ctx.getExistingDoctorAvailability() : new DoctorAvailability();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
//            entity.setAvailabilityId(req.getDoctorAvailabilityId()); AUto increment column
            entity.setFacilityId(actor.getFacilityId());
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setBranchId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());
        }
        entity.setUpdatedBy(actor.getId());;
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
        entity.setIsRecurring(req.getIsRecurring());

        return entity;
    }

    private HttpError performUniquenessValidation(DoctorAvailabilityUpsertReq req) {

        boolean exists = patientRepo
                .existsOverlappingDoctorAvailability(req.getDoctorId(), req.getEffectiveFrom(), req.getEffectiveTo());

        if (exists) {
            return HttpError.conflict(ms.get(MDoctorAvailability.doctoravailability_exists_for_selecteddates_details));

        }

        return null;
    }
}
