package sentia.aryamba.clinic_mgmt.modules.patientoverview.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.RiskDTO;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientStatusEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientoverview.models.ObstetricHistoryDTO;
import sentia.aryamba.clinic_mgmt.modules.patientoverview.models.PatientMedHistoryRiskDTO;
import sentia.aryamba.clinic_mgmt.modules.patientoverview.models.PatientOverViewDTO;
import sentia.aryamba.clinic_mgmt.modules.patientstatus.repo.PatientStatusRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.util.*;

@Service
@AllArgsConstructor
public class PatientOverViewService {

    private final PatientRepo patientRepo;
    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final ObstetricHistoryRepo obstetricHistoryRepo;
    private final VisitHistoryRepository visitHistoryRepository;
    private final PatientStatusRepo patientStatusRepo;
    private final StaffAccessService staffActorService;

    public ResponseEntity<?>  getRiskSummary(CurrentStaff actor, String patientId) throws JsonProcessingException {

        staffActorService.checkPermission(actor, Permissions.PATIENT_OVERVIEW_VIEW);


        RhFactor rhFactor = null;
        Integer ageANC = 0;
        Integer ageGynae = 0;
        List<ObstetricHistoryDTO> obstetricHistoryDTOList = new ArrayList<>();

        PatientEntity patient = patientRepo
                .findById(patientId)
                .orElseThrow();

        if(patient.getAgeInYears() > 35)
        ageANC = patient.getAgeInYears();

        if(patient.getAgeInYears() > 65)
            ageGynae = patient.getAgeInYears();

        if (patient.getBloodRhFactor() != null && patient.getBloodRhFactor().equals("RH-")) {
            rhFactor = patient.getBloodRhFactor();
        }

        Map<String, List<PatientMedHistoryRiskDTO>> mapPatientMedHis = new HashMap<>();
        PatientStatusEntity patientStatusEntity = patientStatusRepo.findTopByPatientId(patientId);
        if (patientStatusEntity != null) {




            List<PatientMedHistoryRiskDTO> medHistory =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.GYNAE, MedHistoryCategory.PAST_MEDICAL_HISTORY);
            mapPatientMedHis.put("Gynae-Past-Medical-History", medHistory);

            List<PatientMedHistoryRiskDTO> surgicalHistory =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.GYNAE, MedHistoryCategory.SURGICAL_HISTORY);
            mapPatientMedHis.put("Gynae-Surgical-History", surgicalHistory);

            List<PatientMedHistoryRiskDTO> familyHistory =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.GYNAE, MedHistoryCategory.FAMILY_HISTORY);
            mapPatientMedHis.put("Gynae-Family-History", familyHistory);

            List<PatientMedHistoryRiskDTO> medHistoryPersonalHis =
                    patientMedHistoryRepo.findPeronalHistoryByPatientIdAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.GYNAE, MedHistoryCategory.PERSONAL_HISTORY);
            mapPatientMedHis.put("Gynae-Peronal-history", medHistoryPersonalHis);

            List<PatientMedHistoryRiskDTO> drugAllergies =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.GYNAE, MedHistoryCategory.DRUG_ALLERGIES);
            mapPatientMedHis.put("Gynae-Drug-Allergies", drugAllergies);

            List<ObstetricHistoryEntity> obstetric =
                    obstetricHistoryRepo.findByPatientId(patientId);


            if (obstetric != null) {


                for (ObstetricHistoryEntity obstetricHistoryEntity : obstetric) {

                    if (obstetricHistoryEntity.getRisks() != null) {

                        List<RiskDTO> risksJson = obstetricHistoryEntity.getRisks();

                        for (RiskDTO c : risksJson) {

                            if (c.getIsRisk()) {
                                ObstetricHistoryDTO obstetricHistoryDTO = new ObstetricHistoryDTO();
                                obstetricHistoryDTO.setRisk(c.getComplication());
                                obstetricHistoryDTO.setHasRisk(c.getIsRisk());
                                obstetricHistoryDTO.setPlanOfManagement(c.getPlanOfmanagement());
                                obstetricHistoryDTOList.add(obstetricHistoryDTO);
                            }
                        }
                    }
                }
            }


            List<PatientMedHistoryRiskDTO> medHistoryANC =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.OBSTETRICS, MedHistoryCategory.PAST_MEDICAL_HISTORY);
            mapPatientMedHis.put("ANC-Past-Medical-History", medHistoryANC);

            List<PatientMedHistoryRiskDTO> ancSurgicalHistory =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.OBSTETRICS, MedHistoryCategory.SURGICAL_HISTORY);
            mapPatientMedHis.put("ANC-Surgical-History", ancSurgicalHistory);


            List<PatientMedHistoryRiskDTO> medHistoryANCPersonalHis =
                    patientMedHistoryRepo.findPeronalHistoryByPatientIdAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.OBSTETRICS, MedHistoryCategory.PERSONAL_HISTORY);
            mapPatientMedHis.put("ANC-Personal-history", medHistoryANCPersonalHis);

            List<PatientMedHistoryRiskDTO> medHistoryANCFamHis =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.OBSTETRICS, MedHistoryCategory.FAMILY_HISTORY);
            mapPatientMedHis.put("ANC-Family-history", medHistoryANCFamHis);

            List<PatientMedHistoryRiskDTO> ancDrugAllergies =
                    patientMedHistoryRepo.findRiskByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(patientId, VisitCategory.OBSTETRICS, MedHistoryCategory.DRUG_ALLERGIES);
            mapPatientMedHis.put("ANC-Drug-Allergies", ancDrugAllergies);

            List<VisitListItemDTO> visits =
                    visitHistoryRepository.getVisitList(patientId);


            return ResponseEntity.ok(PatientOverViewDTO.builder().patientId(patientId)
                    .ageAnc(ageANC)
                    .ageGynae(ageGynae)
                    .rhFactor(rhFactor)
                    .obstetricHistory(obstetricHistoryDTOList)
                    .medHisMap(mapPatientMedHis)
                    .visitHistory(visits).build());
        } else {

            if(ageANC !=0 && ageGynae !=0 && rhFactor!=null)
            return ResponseEntity.ok(PatientOverViewDTO.builder().patientId(patientId).ageGynae(ageGynae)
                    .ageAnc(ageANC).rhFactor(rhFactor).build());
            else
                return ResponseEntity.ok(Collections.emptyList());
//                return   PatientOverViewDTO();

//                return  PatientOverViewDTO.builder().patientId(patientId).build();

        }
        }
    }

