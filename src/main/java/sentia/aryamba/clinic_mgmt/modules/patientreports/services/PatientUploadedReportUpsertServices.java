package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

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
import sentia.aryamba.clinic_mgmt.i18n.MPatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientreports.context.PatientUploadedReportUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;

import java.time.LocalDateTime;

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

    public PatientUploadedReportDetails upsertPatientUploadedReport(CurrentStaff actor, @Valid PatientUploadedReportReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        PatientUploadedReportUpsertContext ctx = new PatientUploadedReportUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getId() != null && req.getId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.REPORT_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.REPORT_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            PatientUploadedReport existingPatientReport = patientUploadedReportHelperService.findActiveByIdInScopeOrThrow(actor, req.getId());
            ctx.setExistingPatientUploadedReport(existingPatientReport);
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
    private ResEither<HttpError, PatientUploadedReport> doUpdatePatientUploadedReport(CurrentStaff actor, PatientUploadedReportReq req, PatientUploadedReportUpsertContext ctx) {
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

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
//            entity.setAvailabilityId(req.getDoctorAvailabilityId()); AUto increment column
            // TODO: Branch Id logic is not clear, so not setting it now
            entity.setBranchId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());
            entity.setPatientId(req.getPatientId());
            entity.setAppointmentId(req.getAppointmentId());
            entity.setVisitId(req.getVisitId());
            entity.setVisitType(req.getVisitType());
        }
        entity.setUpdatedBy(actor.getId());
        entity.setDoctorId(req.getDoctorId());

        // Basic Fields
        entity.setReportType(req.getReportType());
        entity.setReportUrl(req.getReportUrl());
        entity.setReportDoneAt(req.getReportDoneAt());
        entity.setReportDoneFacilityName(req.getReportDoneFacilityName());

        // Contact Details
        entity.setDescription(req.getDescription());
        entity.setDoctorId(req.getDoctorId());
        entity.setReviewedAt(req.getReviewedAt());
        entity.setDoctorComments(req.getDoctorComments());


        return entity;
    }

    public PatientUploadedReportDetails deactivatePatientReport(CurrentStaff staff, Long id, @Valid DeactivateEntityReq req) {
        // Check Permission
        staffAccessService.checkPermission(staff, Permissions.REPORT_DEACTIVATE);
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch the role
        PatientUploadedReport patientUploadedReportEntity = patientUploadedReportHelperService.findByIdInScopeOrThrow(staff, id);

        // Check if status change is needed
        if (!Boolean.TRUE.equals(patientUploadedReportEntity.getIsActive())) {
            return patientUploadedReportDetailService.buildPatientUploadedReport(patientUploadedReportEntity);
        }

        // Clone for Audit (before modification)
        PatientUploadedReport oldEntity = patientUploadedReportEntity.clone();

        // Deactivate the role
        patientUploadedReportEntity.setIsActive(false);
        patientUploadedReportEntity.setInactivatedReason(req.getReason());
        patientUploadedReportEntity.setInactivatedAt(LocalDateTime.now());
        patientUploadedReportEntity.setUpdatedBy(staff.getId());

        // Save
        patientUploadedReportEntity = patientUploadedReportRepository.save(patientUploadedReportEntity);

        // Audit Changes
        auditHelperService.auditUpdates(patientUploadedReportEntity, oldEntity, staff);
        return patientUploadedReportDetailService.buildPatientUploadedReport(patientUploadedReportEntity);
    }
}
