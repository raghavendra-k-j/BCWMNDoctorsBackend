package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class PatientUploadedReportDetailService {

    private final PatientUploadedReportRepository patientUploadedReportRepository;
    private final StaffActorService staffActorService;

    public PatientUploadedReportDetails buildPatientUploadedReport(PatientUploadedReport entity) {
        if (entity == null) {
            return null;
        }
        PatientUploadedReportDetails details = new PatientUploadedReportDetails();

        // IDs
        details.setPatientUploadedReportId(entity.getPatientUploadedReportId());
        details.setBranchId(entity.getBranchId());

        // Basic Info
        details.setDoctorId(entity.getDoctorId());
        details.setPatientId(entity.getPatientId());
        details.setVisitId(entity.getVisitId());
        details.setVisitType(entity.getVisitType());
        details.setAppointmentId(entity.getAppointmentId());
        details.setReportUrl(entity.getReportUrl());

        details.setReportName(entity.getReportName());
        details.setReportType(entity.getReportType());
        details.setReportDoneAt(entity.getReportDoneAt());
        details.setReportDoneFacilityName(entity.getReportDoneFacilityName());
        details.setDescription(entity.getDescription());


        details.setReviewedAt(entity.getReviewedAt());
        details.setDoctorComments(entity.getDoctorComments());
        details.setDoctorId(entity.getDoctorId());
        details.setDoctorComments(entity.getDoctorComments());

        details.setIsActive(entity.getIsActive());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());
        details.setReportOriginalName(entity.getReportOriginalName());
        details.setReportDoneLocation(entity.getReportDoneLocation());

        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

     /*   Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*/

        return details;
    }


    public PatientUploadedReportDetails buildScopedPatientUploadedDetailsById(String patientId, Integer patientUploadedReportId) {
        if (  patientId == null) {
            return null;
        }
        PatientUploadedReport patientIdAndPatientUploadedReportId =
                patientUploadedReportRepository.findByPatientIdAndPatientUploadedReportId(patientId,patientUploadedReportId);
        return buildPatientUploadedReport(patientIdAndPatientUploadedReportId);

    }
}
