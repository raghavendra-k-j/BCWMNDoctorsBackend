package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MCurrentPregnancy;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistory;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryDataService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryDataDetailService medicalHistoryDataDetailService;
    private final AppMessageSource ms;
    private final MedicalHistoryDataRepository medicalHistoryDataRepository;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;

    public List<MedicalHistoryDataDetails> getMedicalHistoryDataByVisitId(CurrentStaff staff, String patientId, Integer visitId, String visitType, String category) {
        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patientpregnancy_id_required));
        }

        List<MedicalHistoryDataDetails> MedicalHistoryDetails = medicalHistoryDataDetailService.buildScopedMedicalHistoryDetails(

                patientId, visitId, visitType, category
        );


        if (MedicalHistoryDetails == null) {
            throw HttpException.notFound(
                    ms.get(MMedicalHistory.get_patientmedicalhistory_details_failed_title),
                    ms.get(MMedicalHistory.get_patientmedicalhistory_details_failed_details)
            );
        }


        return MedicalHistoryDetails;
    }

    public List<PrescriptionDetailsDTO> getCurrentMedications(CurrentStaff staff, String patientId, Integer visitId, String visitType) {
        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patientpregnancy_id_required));
        }

        List<PrescriptionDetailsEntity> prescriptionDetailsEntityList;

        if (visitId == 0)
            prescriptionDetailsEntityList = prescriptionDetailsRepository.findByPatientIdAndVisitTypeAndIsCurrentMedicationTrue(patientId, visitType);
        else
            prescriptionDetailsEntityList = prescriptionDetailsRepository.findByPatientIdAndVisitIdAndVisitTypeAndIsCurrentMedicationTrue(patientId, visitId, visitType);


        List<PrescriptionDetailsDTO> prescriptionDetailsDTOList =
                prescriptionDetailsEntityList.stream()
                        .map(PrescriptionDetailsDTO::toDTO)
                        .collect(Collectors.toList());


        if (prescriptionDetailsEntityList == null) {
            throw HttpException.notFound(
                    ms.get(MMedicalHistory.get_patientcurrentmedication_details_failed_title),
                    ms.get(MMedicalHistory.get_patientcurrentmedication_details_failed_details)
            );
        }


        return prescriptionDetailsDTOList;
    }

    @Transactional
    public List<DrugAllergiesResponse> getDrugAllergiesByPatientId(String patientId) {

        {

            /*return medicalHistoryDataRepository.findByPatientIdAndCategory(patientId,"Drug Allergies"
                    .map(entity -> new DrugAllergiesResponse(
                            entity.getDru())).orElse(new DrugAllergiesResponse("")));*/

            return medicalHistoryDataRepository
                    .findByPatientIdAndCategory(patientId, "Drug Allergies")
                    .stream()
                    .map(MedicalHistoryData::getName)
                    .distinct()
                    .map(DrugAllergiesResponse::new)
                    .toList();
        }
    }


    public MedicalHistoryOverviewResponse getOverview(CurrentStaff actor, String patientId, String visitType) {

        staffAccessService.ensureAuthorized(actor);

        List<MedicalHistoryData> history =
                medicalHistoryDataRepository.findSelectedHistoryByPatient(patientId, visitType);

        List<PrescriptionDetailsEntity> meds =
                prescriptionDetailsRepository.findCurrentMedications(patientId, visitType);

        return MedicalHistoryOverviewResponse.builder()
                .pastHistory(build(history, "Past Medical History"))
                .surgicalHistory(build(history, "Surgical History"))
                .familyHistory(build(history, "Family History"))
                .personalHistory(build(history, "Personal History"))
                .drugAllergies(build(history, "Drug Allergies"))
                .currentMedications(buildMedications(meds))
                .build();
    }


/*
    private CategorySummary build(List<MedicalHistoryData> list, String category) {

        List<MedicalHistoryData> filtered =
                list.stream()
                        .filter(m -> category.equals(m.getCategory()))
                        .toList();

        return CategorySummary.builder()
                .count(filtered.size())
                .isRisk(filtered.stream().anyMatch(MedicalHistoryData::getMeddIsRisk))
                .lastUpdated(
                        filtered.stream()
                                .map(MedicalHistoryData::getUpdatedAt)
                                .max(LocalDateTime::compareTo)
                                .orElse(null)
                )
                .items(
                        filtered.stream()
                                .map(MedicalHistoryData::getName)
                                .toList()
                )
                .build();
    }
*/


    private CategorySummary buildMedications(List<PrescriptionDetailsEntity> meds) {

        /*return CategorySummary.builder()
                .count(meds.size())
                .item(
                        meds.stream()
                                .map(PrescriptionDetailsEntity::getMedName)
                                .toList()
                )
                .build();*/

        return CategorySummary.builder()
                .count(meds.size())
                .currentMedication(
                        meds.stream()
                                .map(PrescriptionDetailsDTO::toDTO)
                                .toList()
                )
                .build();

    }

    private CategorySummary build(List<MedicalHistoryData> list, String category) {

        List<MedicalHistoryData> filtered =
                list.stream()
                        .filter(m -> category.equals(m.getCategory()))
                        .toList();

        return CategorySummary.builder()
                .count(filtered.size())
                .isRisk(filtered.stream()
                        .anyMatch(MedicalHistoryData::getMeddIsRisk))
                .lastUpdated(
                        filtered.stream()
                                .map(MedicalHistoryData::getUpdatedAt)
                                .max(LocalDateTime::compareTo)
                                .orElse(null)
                )
                .items(
                        filtered.stream()
                                .map(m -> CategoryItem.builder()
                                        .name(m.getName())
                                        .selectedOption(m.getMeddSelectedOption())
                                        .planOfManagement(m.getMeddPlanOfManagement())
                                        .hasRisk(m.getMeddIsRisk())
                                        .notes(m.getMeddNotes())
                                        .since(m.getMeddSince())
                                        .build())
                                .toList()
                )
                .build();
    }

}
