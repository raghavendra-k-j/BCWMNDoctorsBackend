package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity.MedicalHistoryMaster;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.repository.MedicalHistoryMasterRepoistory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryMasterDetailHelper {

    private final MedicalHistoryMasterRepoistory medicalHistoryMasterRepoistory;


    public List<MedicalHistoryMasterDetails> buildScopedNonWorkingDaysDetails(String category) {
        if ( category == null) {
            return null;
        }
        List<MedicalHistoryMaster> currentNonWorkingOpt =
                medicalHistoryMasterRepoistory.findByCategoryAndIsActiveTrueOrderByDisplayOrderAsc(category);

        return currentNonWorkingOpt.stream()
                .map(this::mapToMedicalHistoryMasterDetails)
                .collect(Collectors.toList());

    }

    private MedicalHistoryMasterDetails mapToMedicalHistoryMasterDetails(MedicalHistoryMaster req) {
        MedicalHistoryMasterDetails entity = new MedicalHistoryMasterDetails();

        entity.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
        entity.setCategory(req.getCategory());
        entity.setName(req.getName());
        entity.setInputType(req.getInputType());
        entity.setOptions(req.getOptions());
        entity.setDisplayDefault(req.getDisplayDefault());
        entity.setDisplayOrder(req.getDisplayOrder());
        entity.setIsActive(req.getIsActive());

//        entity.setCreator(createdById != null ? actors.get(createdById) : null);
//        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);
        return entity;
    }


    public MedicalHistoryMasterDetails buildPatientDetailsFromEntity(MedicalHistoryMaster entity) {
        if (entity == null) {
            return null;
        }
        MedicalHistoryMasterDetails details = new MedicalHistoryMasterDetails();

        // IDs
        details.setMedicalHistoryMasterId(entity.getMedicalHistoryMasterId());
        details.setMedicalHistoryMasterId(entity.getMedicalHistoryMasterId());
        details.setCategory(entity.getCategory());
        details.setName(entity.getName());
        details.setInputType(entity.getInputType());
        details.setOptions(entity.getOptions());
        details.setDisplayDefault(entity.getDisplayDefault());
        details.setDisplayOrder(entity.getDisplayOrder());

        return details;
    }
}
