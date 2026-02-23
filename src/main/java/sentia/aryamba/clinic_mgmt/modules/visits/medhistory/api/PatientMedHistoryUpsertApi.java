package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api;


import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class PatientMedHistoryUpsertApi {


    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void upsertPatientMedicalHistory(@NotNull Long staffId) {

    }


    private void createPatientMedHistory(Long medHistoryMasterId, MedHistoryInputType inputType, String patientId, VisitCategory category, Long visitId, Long pregnancyEpisodeId, List<Long> selectedOptionIds, String textValue, String since, String notes, Boolean isRisk, String planOfManagement, Long staffId) {
        PatientMedHistoryEntity medHistoryEntity = new PatientMedHistoryEntity();
        medHistoryEntity.setPatientMedHistoryId(null);
        medHistoryEntity.setMedHistoryMasterId(medHistoryMasterId);
        medHistoryEntity.setPatientId(patientId);
        medHistoryEntity.setVisitCategory(category);
        medHistoryEntity.setVisitId(visitId);
        medHistoryEntity.setPregnancyEpisodeId(pregnancyEpisodeId);

        if (MedHistoryInputType.FREE_TEXT.equals(inputType)) {
            if (StringUtils.isEmpty(textValue)) {
                throw new IllegalArgumentException("Text value cannot be empty for free text input type");
            }
            medHistoryEntity.setTextValue(textValue);
        } else {
            if (CollectionUtils.isEmpty(selectedOptionIds)) {
                throw new IllegalArgumentException("Selected option ids cannot be empty for non free text input type");
            }
        }

        List<PatientMedHistoryOptionEntity> optionEntities = new ArrayList<>();
        for (Long selectedOptionId : selectedOptionIds) {
            PatientMedHistoryOptionEntity optionEntity = new PatientMedHistoryOptionEntity();
            optionEntity.setPatientMedHistoryOptionId(null);
            optionEntity.setMedHistoryMasterOptionId(selectedOptionId);
            optionEntities.add(optionEntity);
        }

    }


}
