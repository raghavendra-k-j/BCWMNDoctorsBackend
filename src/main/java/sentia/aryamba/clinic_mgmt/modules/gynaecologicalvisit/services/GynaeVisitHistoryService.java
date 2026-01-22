package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.CompleteGynaecologyVisitDetails;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.GynaeVisitSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.specification.GynaeVisitsSpecification;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.CompleteVisitDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.InvestigationHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.specs.VisitsSpecification;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GynaeVisitHistoryService {

    private final VisitHeaderRepository visitHeaderRepository;
    private final StaffRepo staffRepo;
    private final MedicalHistoryDataRepository medicalHistoryDataRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final DiagnosisFollowUpReposistory diagnosisFollowUpReposistory;
    private final ExaminationRepository examinationRepository;
    private final InvestigationHistoryRepository investigationHistoryRepository;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;
    private final GynaecologyRepository gynaecologyRepository;


    public Page<VisitHeaderEntity> searchReports(
            String patientId,
            GynaeVisitSearchRequest request
    ) {

        Sort sort = Sort.by(
                request.getSortDirection().equalsIgnoreCase("ASC")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC,
                request.getSortBy()
        );

        Pageable pageable = PageRequest.of(
                request.getPage(),
                request.getSize(),
                sort
        );

        Specification<VisitHeaderEntity> spec =
                GynaeVisitsSpecification.build(patientId, request);

        return visitHeaderRepository.findAll(spec, pageable);
    }

    public CompleteGynaecologyVisitDetails getCompleteVisit(String patientId, Integer visitId) {

        VisitHeaderEntity visit = visitHeaderRepository.findGynaeVisitDetails(patientId,visitId);
        if (visit == null)
            throw new RuntimeException("Visit not found");

        if(visit.getSeenBy() !=null ) {
            var doctorEntity = staffRepo.findById(visit.getSeenBy());
            if (doctorEntity.isEmpty()) {
                throw new DataInConsistentException("Doctor not found for id: " + visit.getSeenBy() + " in visit id: " + visit.getVisitId());
            }
            visit.setDoctorName(doctorEntity.get().getFullName());
        }



        List<PrescriptionDetailsEntity> prescriptions = prescriptionDetailsRepository.findByVisitId(patientId,visitId);
        List<InvestigationHistoryEntity> investigations = investigationHistoryRepository.findByVisitId(patientId,visitId);
        List<MedicalHistoryData> medicalHistoryDataList = medicalHistoryDataRepository.findByVisitId(patientId,visitId);
        List<DiagnosisEntity> diagnosisEntityList = diagnosisRepository.findByVisitId(patientId,visitId);
        List<DiagnosisFollowupEntity> diagnosisFollowupEntityList = diagnosisFollowUpReposistory.findByVisitId(patientId,visitId);
        ExaminationEntity examinationEntity = examinationRepository.findByVisitId(patientId,visitId);
        GynaecologyEntity gynaecologyEntity = gynaecologyRepository.findByVisitId(patientId,visitId);




        return new CompleteGynaecologyVisitDetails(visit,diagnosisEntityList,diagnosisFollowupEntityList,examinationEntity,gynaecologyEntity,medicalHistoryDataList,prescriptions,investigations);
    }
}
