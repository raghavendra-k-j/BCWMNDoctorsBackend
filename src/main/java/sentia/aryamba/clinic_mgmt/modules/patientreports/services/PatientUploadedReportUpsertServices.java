package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MPatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.patientreports.context.PatientUploadedReportUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.DeactivateEntityRequestPatientReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Validated
public class PatientUploadedReportUpsertServices {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final PatientUploadedReportHelperService patientUploadedReportHelperService;
    private final PatientUploadedReportDetailService patientUploadedReportDetailService;
    private final PatientUploadedReportRepository patientUploadedReportRepository;
    private final BranchRepo branchRepo;
    private final ApptRepo apptRepo;


    public List<PatientUploadedReportDetails> upsertPatientUploadedReport(
            CurrentActor actor,
            @Valid List<PatientUploadedReportReq> reqList) {

        // Trim Strings
        reqList.forEach(StringTrimmer::trimAllStringsToNull);

        // Prepare Context
        PatientUploadedReportUpsertContext ctx = new PatientUploadedReportUpsertContext();
        ctx.setActor(actor);

        boolean isUpdate = reqList.stream().anyMatch(r -> r.getPatientUploadedReportId() != null && r.getPatientUploadedReportId() != 0);
        ctx.setUpdate(isUpdate);

        // Permission Check
        //TODO: Add access control
//        staffAccessService.checkPermission(
//                actor,
//                isUpdate ? Permissions.REPORT_EDIT : Permissions.REPORT_CREATE
//        );

        // Fetch old records if updating
        Map<Long, PatientUploadedReport> oldEntities = new HashMap<>();
        if (isUpdate) {
            for (PatientUploadedReportReq req : reqList) {
                if (req.getPatientUploadedReportId() != null) {
                    PatientUploadedReport old = patientUploadedReportHelperService
                            .findActiveByIdInScopeOrThrow(req.getPatientUploadedReportId());
                    oldEntities.put(req.getPatientUploadedReportId(), old);
                }
            }
            ctx.setExistingPatientUploadedReports(oldEntities);
        }

        // Upsert
        ResEither<HttpError, List<PatientUploadedReport>> result =
                doUpdatePatientUploadedReports(actor, reqList, ctx);

        if (result.isError()) {
            throw HttpException.fromError("Failed to save reports", result.getError());
        }

        List<PatientUploadedReport> saved = result.getValue();

        // Build response list
        return saved.stream()
                .map(patientUploadedReportDetailService::buildPatientUploadedReport)
                .toList();
    }


    public PatientUploadedReportDetails upsertPatientUploadedReport(CurrentActor actor, @Valid PatientUploadedReportReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        PatientUploadedReportUpsertContext ctx = new PatientUploadedReportUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getPatientUploadedReportId() != null && req.getPatientUploadedReportId() != 0);

        /*// Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(patient, Permissions.REPORT_EDIT);
        } else {
            staffAccessService.checkPermission(patient, Permissions.REPORT_CREATE);
        }
*/
        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            PatientUploadedReport existingPatientReport = patientUploadedReportHelperService.findActiveByIdInScopeOrThrow(actor, req.getPatientUploadedReportId());
            ctx.setExistingPatientUploadedReport(existingPatientReport);
            ctx.setActor(actor);
        }

        // Do Update
        ResEither<HttpError, PatientUploadedReport> upsertEither = doUpdatePatientUploadedReport(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientUploadedReport.update_patient_uploaded_report_failed_title) : ms.get(MPatientUploadedReport.create_patient_uploaded_report_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }



        // Build and Return patient Detail
        PatientUploadedReport savedEntity = upsertEither.getValue();

        return patientUploadedReportDetailService.buildPatientUploadedReport(savedEntity);
    }


    @Transactional
    private ResEither<HttpError, PatientUploadedReport> doUpdatePatientUploadedReport(CurrentActor actor, PatientUploadedReportReq req, PatientUploadedReportUpsertContext ctx) {
        // Perform Db Uniqueness Validation
       /* var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }*/

        // Build the Patient Entity
        PatientUploadedReport oldPatientEntity = ctx.isUpdate() ? ctx.getExistingPatientUploadedReport().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        PatientUploadedReport patientEntity = buildPatientUploadedReport(req, ctx);

        // Persist Patient Entity
        patientEntity = patientUploadedReportRepository.save(patientEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
        }

        return ResEither.value(patientEntity);
    }


    // Build Patient Entity from Request and Context
    private PatientUploadedReport buildPatientUploadedReport(PatientUploadedReportReq req, PatientUploadedReportUpsertContext ctx) {
        PatientUploadedReport entity = ctx.isUpdate() ? ctx.getExistingPatientUploadedReport() : new PatientUploadedReport();

        CurrentActor actor = ctx.getActor();
        if (!ctx.isUpdate()) {
//            entity.setAvailabilityId(req.getDoctorAvailabilityId()); AUto increment column
            // TODO: Branch Id logic is not clear, so not setting it now
//            entity.setBranchId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            if(actor.getType().isPatient())
                entity.setCreatedBy(actor.getActorId());
            else
            entity.setCreatedBy(actor.getId().toString());
            entity.setPatientId(req.getPatientId());
            entity.setAppointmentId(req.getAppointmentId());
            entity.setVisitId(req.getVisitId());
            entity.setVisitType(req.getVisitType());
        }
        if(actor.getType().isPatient())
            entity.setUpdatedBy(actor.getActorId());
        else
        entity.setUpdatedBy(actor.getId().toString());

        entity.setDoctorId(req.getDoctorId());

        // Basic Fields
        entity.setReportName(req.getReportName());
        entity.setReportType(req.getReportType());
        entity.setReportUrl(req.getReportUrl());
        entity.setReportDoneAt(req.getReportDoneAt());
        entity.setReportDoneFacilityName(req.getReportDoneFacilityName());
        entity.setReportDoneLocation(req.getReportDoneLocation());

        // Contact Details
        entity.setDescription(req.getDescription());
        entity.setDoctorId(req.getDoctorId());
        entity.setReviewedAt(req.getReviewedAt());
        entity.setDoctorComments(req.getDoctorComments());
        entity.setReportOriginalName(req.getReportOriginalName());


        return entity;
    }

    public PatientUploadedReportDetails deactivatePatientReport(CurrentActor actor, Long id, @Valid DeactivateEntityRequestPatientReport req) {
        // Check Permission
//        staffAccessService.checkPermission(staff, Permissions.REPORT_DEACTIVATE);
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch the role
        PatientUploadedReport patientUploadedReportEntity = patientUploadedReportHelperService.findByIdInScopeOrThrow(actor, id);

        // Check if status change is needed
        if (!Boolean.TRUE.equals(patientUploadedReportEntity.getIsActive())) {
            return patientUploadedReportDetailService.buildPatientUploadedReport(patientUploadedReportEntity);
        }

        // Clone for Audit (before modification)
        PatientUploadedReport oldEntity = patientUploadedReportEntity.clone();

        // Deactivate the role
        patientUploadedReportEntity.setIsActive(false);
        if(req != null)
        patientUploadedReportEntity.setInactivatedReason(req.getReason());
        patientUploadedReportEntity.setInactivatedAt(LocalDateTime.now());
        if(actor.getType().isPatient())
            patientUploadedReportEntity.setUpdatedBy(actor.getActorId());
        else
        patientUploadedReportEntity.setUpdatedBy(actor.getId().toString());;

        // Save
        patientUploadedReportEntity = patientUploadedReportRepository.save(patientUploadedReportEntity);

        // Audit Changes
        auditHelperService.auditUpdates(patientUploadedReportEntity, oldEntity, actor);

        List<PatientUploadedReport> reports = patientUploadedReportRepository.findByAppointmentIdAndIsActiveTrueOrderByCreatedAtAsc(patientUploadedReportEntity.getAppointmentId());
        if(reports == null || (reports != null && reports.size()<=0))
            updateAppointment(actor,patientUploadedReportEntity.getAppointmentId(), false);

        return patientUploadedReportDetailService.buildPatientUploadedReport(patientUploadedReportEntity);
    }


    @Transactional
    private ResEither<HttpError, List<PatientUploadedReport>> doUpdatePatientUploadedReports(
            CurrentActor actor,
            List<PatientUploadedReportReq> reqList,
            PatientUploadedReportUpsertContext ctx) {

        // Snapshot old entities for audit
        Map<Long, PatientUploadedReport> oldEntities = ctx.isUpdate()
                ? ctx.getExistingPatientUploadedReports()
                : Collections.emptyMap();

        // Build new entities
        List<PatientUploadedReport> newEntities = buildPatientUploadedReports(reqList, ctx);

        // Persist all
        List<PatientUploadedReport> savedEntities = patientUploadedReportRepository.saveAll(newEntities);

        // Audit each updated record
        if (ctx.isUpdate()) {
            for (PatientUploadedReport saved : savedEntities) {
                PatientUploadedReport old = oldEntities.get(saved.getPatientUploadedReportId());
                if (old != null) {
                    auditHelperService.auditUpdates(saved, old, actor);
                }
            }
        }

        if(!ctx.isUpdate())
        updateAppointment(actor,savedEntities.get(0).getAppointmentId(), true);


        return ResEither.value(savedEntities);
    }




    private List<PatientUploadedReport> buildPatientUploadedReports(
            List<PatientUploadedReportReq> reqList,
            PatientUploadedReportUpsertContext ctx) {

        CurrentActor actor = ctx.getActor();

        //TODO: Use proper branch fetching logic
        BranchEntity branchEntity = branchRepo.findFirstByFacilityId(actor.getFacilityId());

        List<PatientUploadedReport> entities = new ArrayList<>();

        for (PatientUploadedReportReq req : reqList) {

            PatientUploadedReport entity;

            // Update
            if (ctx.isUpdate() && req.getPatientUploadedReportId() != null) {
                entity = ctx.getExistingPatientUploadedReports().get(req.getPatientUploadedReportId());
            } else {
                entity = new PatientUploadedReport();
                //TODO: Branch Id logic is not clear, so not setting it now
                entity.setBranchId(branchEntity.getBranchId());
                if(actor.getType().isPatient())
                    entity.setCreatedBy(actor.getActorId());
                else
                entity.setCreatedBy(actor.getId().toString());
                entity.setPatientId(req.getPatientId());
                entity.setAppointmentId(req.getAppointmentId());
                entity.setVisitId(req.getVisitId());
                entity.setVisitType(req.getVisitType());
            }

            // Common fields
            if(actor.getType().isPatient())
                entity.setUpdatedBy(actor.getActorId());
            else
            entity.setUpdatedBy(actor.getId().toString());;
            entity.setDoctorId(req.getDoctorId());

            entity.setReportName(req.getReportName());
            entity.setReportType(req.getReportType());
            entity.setReportUrl(req.getReportUrl());
            entity.setReportDoneAt(req.getReportDoneAt());
            entity.setReportDoneFacilityName(req.getReportDoneFacilityName());

            entity.setDescription(req.getDescription());
            entity.setReviewedAt(req.getReviewedAt());
            entity.setDoctorComments(req.getDoctorComments());
            entity.setReportDoneLocation(req.getReportDoneLocation());
            entity.setReportOriginalName(req.getReportOriginalName());

            entities.add(entity);
        }

        return entities;
    }

    private void updateAppointment(CurrentActor actor, Long apptId, Boolean isUploaded) {

        ApptEntity oldEntity;
        ApptEntity aptmnt = apptRepo
                .findById(apptId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        // Clone for audit BEFORE changes

        oldEntity = aptmnt.clone();

        // 3. Apply update
        aptmnt.setIsMedicalRecordsUploaded(isUploaded);
        aptmnt.setUpdatedByUserType(actor.getType());
        aptmnt.setUpdatedBy(actor.getActorId());
        aptmnt.setUpdatedAt(LocalDateTime.now());

        // 4. Save
        ApptEntity saved = apptRepo.save(aptmnt);

        // 5. Audit changes
        auditHelperService.auditUpdates(saved, oldEntity, actor);
    }

}
