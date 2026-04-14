package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryDataDetailService {


    private final MedicalHistoryDataRepository medicalHistoryDataRepository;

    public MedicalHistoryDataDetails buildMedicalHistoryData(MedicalHistoryData entity) {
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
        details.setVisitId(entity.getVisitId());
        details.setVisitType(entity.getVisitType());
        details.setPregnancyNumber(entity.getPregnancyNo());
        details.setMedicalHistoryMasterId(entity.getMedicalHistoryMasterId());
        details.setCategory(entity.getCategory());
        details.setName(entity.getName());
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


    public List<MedicalHistoryDataDetails> buildScopedMedicalHistoryDetails(String patientId, Integer visitId, String visitType, String category) {
        if (patientId == null) {
            return null;
        }
        List<MedicalHistoryData> medicalHistoryOpt;
        if (visitId == 0)
            medicalHistoryOpt = medicalHistoryDataRepository.findByPatientIdAndVisitTypeAndCategory(patientId, visitType, category);
        else
            medicalHistoryOpt = medicalHistoryDataRepository.findByPatientIdAndVisitIdAndVisitTypeAndCategory(patientId, visitId, visitType, category);

        return medicalHistoryOpt.stream()
                .map(this::mapToDetails)
                .collect(Collectors.toList());

    }

    private MedicalHistoryDataDetails mapToDetails(MedicalHistoryData req) {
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


    public PrescriptionDetailsDTO buildCurrentMedication(PrescriptionDetailsEntity req) {
        if (req == null) {
            return null;
        }
        PrescriptionDetailsDTO entity = new PrescriptionDetailsDTO();


        entity.setBranchId(req.getBranchId());
        entity.setPatientId(req.getPatientId());
        entity.setVisitId(req.getVisitId());
        entity.setVisitType(req.getVisitType());
        entity.setIsCurrentMedication(req.getIsCurrentMedication());
        entity.setDoctorId(req.getDoctorId());
        entity.setPresscriptionId(req.getPresscriptionId());
        entity.setNoteId(req.getNoteId());
        entity.setMedName(req.getMedName());
        entity.setDose(req.getDose());
        entity.setFrequency(req.getFrequency());
        entity.setDuration(req.getDuration());
        entity.setInstructions(req.getInstructions());
        entity.setUrl(req.getUrl());
        entity.setMeanTime(req.getMeanTime());
        entity.setRouteOfAdministration(req.getRouteOfAdministration());


        return entity;
    }

}
