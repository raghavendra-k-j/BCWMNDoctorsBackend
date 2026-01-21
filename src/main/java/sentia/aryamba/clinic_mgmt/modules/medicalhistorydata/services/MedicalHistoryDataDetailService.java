package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryDataDetailService {


    private final MedicalHistoryDataRepository medicalHistoryDataRepository;

    public MedicalHistoryDataDetails buildPatientUploadedReport(MedicalHistoryData entity) {
        if (entity == null) {
            return null;
        }
        MedicalHistoryDataDetails details = new MedicalHistoryDataDetails();

        // IDs
        details.setMedicalHistoryDataId(entity.getMedicalHistoryDataId());
        details.setBranchId(entity.getBranchId());

        // Basic Info
        details.setFacilityId(entity.getFacilityId());
        details.setPatientId(entity.getPatientId());
        details.setMeddSelectedOption(entity.getMeddSelectedOption());
        details.setMeddSince(entity.getMeddSince());
        details.setMeddNotes(entity.getMeddNotes());
        details.setMeddPlanOfManagement(entity.getMeddPlanOfManagement());

        details.setMeddIsRisk(entity.getMeddIsRisk());
        details.setMeddComments(entity.getMeddComments());


       /* Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*/

        return details;
    }


    public List<MedicalHistoryDataDetails> buildScopedDoctorAvailabilityDetails(String patientId,Integer visitId, String visitType ) {
        if (  patientId == null) {
            return null;
        }
        List<MedicalHistoryData> doctorAvailabilityOpt =
                medicalHistoryDataRepository.findByPatientIdAndVisitIdAndVisitType(patientId, visitId,visitType);
        return doctorAvailabilityOpt.stream()
                .map(this::mapToDoctorAvailabilityDetails)
                .collect(Collectors.toList());

    }

    private MedicalHistoryDataDetails mapToDoctorAvailabilityDetails(MedicalHistoryData req) {
        MedicalHistoryDataDetails entity = new MedicalHistoryDataDetails();

        entity.setMedicalHistoryDataId(req.getMedicalHistoryDataId());
        entity.setBranchId(req.getBranchId());
        entity.setFacilityId(req.getFacilityId());
        entity.setPatientId(req.getPatientId());
        entity.setVisitId(req.getVisitId());
        entity.setVisitType(req.getVisitType());
        entity.setPregnancyNumber(req.getPregnancyNo());
        entity.setCategory(req.getCategory());
        entity.setName(req.getName());

        entity.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
        entity.setMeddSelectedOption(req.getMeddSelectedOption());
        entity.setMeddSince(req.getMeddSince());
        entity.setMeddPlanOfManagement(req.getMeddPlanOfManagement());
        entity.setMeddNotes(req.getMeddNotes());
        entity.setMeddIsRisk(req.getMeddIsRisk());
        entity.setMeddComments(req.getMeddComments());


       /* entity.setCreatedAt(req.getCreatedAt());
        entity.setUpdatedAt(req.getUpdatedAt());*/

        Long createdById = req.getCreatedBy();
        Long updatedById = req.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

       /* Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        entity.setCreator(createdById != null ? actors.get(createdById) : null);
        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);*/
        return entity;
    }

}
