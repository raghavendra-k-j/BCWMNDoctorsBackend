package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MCurrentPregnancy;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.DoctorAvailHelperService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.CompleteMedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.DrugAllergiesResponse;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryResponse;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalHistoryDataService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryDataHelperService medicalHistoryDataHelperService;
    private  final  MedicalHistoryDataDetailService medicalHistoryDataDetailService;
    private final AppMessageSource ms;
    private final MedicalHistoryDataRepository medicalHistoryDataRepository;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;

    public CompleteMedicalHistoryDataDetails getMedicalHistoryDataByVisitId(CurrentStaff staff, String patientId, Integer visitId, String visitType) {
        CompleteMedicalHistoryDataDetails completeMedicalHistoryDataDetails = new CompleteMedicalHistoryDataDetails();
        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MCurrentPregnancy.patientpregnancy_id_required));
        }

        List<MedicalHistoryDataDetails> doctorAvailabilityDetails = medicalHistoryDataDetailService.buildScopedDoctorAvailabilityDetails(

                patientId,visitId,visitType
        );

       List<PrescriptionDetailsEntity> prescriptionDetailsEntityList =  prescriptionDetailsRepository.findByPatientIdAndVisitIdAndVisitTypeAndIsCurrentMedicationTrue(patientId,visitId,visitType);


        List<PrescriptionDetailsDTO> prescriptionDetailsDTOList =
                prescriptionDetailsEntityList.stream()
                        .map(PrescriptionDetailsDTO::toDTO)
                        .collect(Collectors.toList());



        if (doctorAvailabilityDetails == null) {
            throw HttpException.notFound(
                    ms.get(MDoctorAvailability.get_doctor_availability_failed_title),
                    ms.get(MDoctorAvailability.get_doctor_availability_failed_details)
            );
        }

        completeMedicalHistoryDataDetails.setMedicalHistoryDataDetailsList(doctorAvailabilityDetails);
        completeMedicalHistoryDataDetails.setPrescriptionDetailsDTOList(prescriptionDetailsDTOList);


        return completeMedicalHistoryDataDetails;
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
}
