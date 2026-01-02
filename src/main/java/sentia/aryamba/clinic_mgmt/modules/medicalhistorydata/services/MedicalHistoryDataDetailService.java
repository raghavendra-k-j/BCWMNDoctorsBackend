package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MedicalHistoryDataDetailService {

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
}
