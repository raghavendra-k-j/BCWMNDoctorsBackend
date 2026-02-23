package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientMedHistoryPersistDto {
    private PatientMedHistoryEntity entity;
    private List<PatientMedHistoryOptionEntity> optionEntities;
}