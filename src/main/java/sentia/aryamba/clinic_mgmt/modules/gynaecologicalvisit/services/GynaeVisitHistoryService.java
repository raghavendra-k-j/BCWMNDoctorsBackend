package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.specification.GynaeVisitsSpecification;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.InvestigationHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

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
    private final GynaeVisitHistoryDetailHelper gynaeVisitHistoryDetailHelper;
    private final BranchRepo branchRepo;
    private final DoctorRepo doctorRepo;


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
            var staffEntity = staffRepo.findById(visit.getSeenBy());
            if (staffEntity != null && !staffEntity.isEmpty()) {
                visit.setDoctorName(staffEntity.get().getFullName());

//                throw new DataIntegrityException("Doctor not found for id: " + visit.getSeenBy() + " in visit id: " + visit.getVisitId());
            }
            var docEntity = doctorRepo.findById(visit.getSeenBy());
            if (docEntity != null && !docEntity.isEmpty())
            visit.setDoctorSignature(docEntity.get().getDigitalSignatureUrl());
        }

        if(visit.getBranchId() !=null ) {
            var branchEntity = branchRepo.findById(visit.getBranchId());
            if (branchEntity != null && !branchEntity.isEmpty()) {
                visit.setBranchName(branchEntity.get().getName());

//                throw new DataIntegrityException("Branch not found");
            }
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


    public List<DiagnosisDetails> getPreviousVisitDiagnosisDetails(String patientId, Integer visitId)
     {
        List<DiagnosisEntity> list =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId, visitId);

        if (list.isEmpty()) {
            return List.of();
        }


         return list
                 .stream()
                 .map(DiagnosisMapper::toResponse)
                 .toList();


    }


    public List<DiagnosisDetails> getActiveDiagnosisDetails(String patientId)
    {
        List<DiagnosisEntity> list =
                diagnosisRepository.findActiveDiagnosisByPatientId(patientId );

        if (list.isEmpty()) {
            return List.of();
        }


        return list
                .stream()
                .map(DiagnosisMapper::toResponse)
                .toList();


    }

    public List<DiagnosisDetails> getDiagnosisFlow(String patientId, Integer visitId) {

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId,visitId);

        return diagnoses.stream()
                //.filter(d -> visitId == null || d.getVisitId() <= visitId)
                .map(diagnosis -> {

                    List<DiagnosisFollowupEntity> followups =
                            diagnosisFollowUpReposistory.findByVisitIdAndVisitDiagnosisIdOrderByCreatedAtAsc(
                                   visitId, diagnosis.getVisitDiagnosisId().longValue()
                            );

                    List<DiagnosisFollowUpDetails> followupDtos =
                            followups.stream()
                                   // .filter(f -> visitId == null || f.getVisitId() <= visitId)
                                    .map(f -> DiagnosisFollowUpDetails.builder()
                                            .diagnosisFollowupId(f.getDiagnosisFollowupId())
                                            .patientId(f.getPatientId())
                                            .visitDiagnosisId(f.getVisitDiagnosisId())
                                            .visitId(f.getVisitId())
                                            .initialOrigin(f.getInitialOrigin())
                                            .diagnosisStatus(f.getDiagnosisStatus())
                                            .treatment(f.getTreatment())
                                            .notes(f.getNotes())
                                            //.createdA(f.getCreatedAt())
                                            .build())
                                    .toList();

                    return DiagnosisDetails.builder()
                            .patientId(diagnosis.getPatientId())
                            .diagnosisName(diagnosis.getDiagnosisName())
                            .diagId(diagnosis.getDiagId())
                            .icdCode(diagnosis.getIcdCode())
                            .visitType(diagnosis.getVisitType())
                            .visitId(diagnosis.getVisitId())
                            .notes(diagnosis.getNotes())
                            .visitDiagnosisId(diagnosis.getVisitDiagnosisId())
                            .diagId(diagnosis.getDiagId())
                            .diagnosisName(diagnosis.getDiagnosisName())
                            .icdCode(diagnosis.getIcdCode())
                            .diagnosisInitialStatus(diagnosis.getDiagnosisInitialStatus())
                            .diagnosisTreatment(diagnosis.getDiagnosisTreatment())
                            //.createdAt(diagnosis.getCreatedAt())
                            .diagnosisFinalStatus(diagnosis.getDiagnosisFinalStatus())
                            .diagnosisResolvedDate(diagnosis.getDiagnosisResolvedDate())
                            .diagnosisFinalVisitId(diagnosis.getDiagnosisFinalVisitId())
                            .followUps(followupDtos)
                            .build();
                })
                .toList();
    }


   /* public Page<VisitSummaryResponse> getVisitSummary(String patientId,
            GynaeVisitSearchRequest req) {

        Sort sort = Sort.by(
                Sort.Direction.fromString(req.getSortDirection()),
                req.getSortBy());

        Pageable pageable = PageRequest.of(req.getPage(), req.getSize(), sort);

        Page<Object[]> page =
                visitHeaderRepository.fetchVisitSummary(
                        patientId,
                        req.getFromDate(),
                        req.getToDate(),
                        req.getScan(),
                        req.getTest(),
                        pageable
                );

        Map<Integer, VisitSummaryResponse> map = new LinkedHashMap<>();

        for (Object[] row : page.getContent()) {
            VisitHeaderEntity vh = (VisitHeaderEntity) row[0];
            InvestigationHistoryEntity ih = (InvestigationHistoryEntity) row[1];

            VisitSummaryResponse response = map.computeIfAbsent(
                    vh.getVisitId(),
                    id -> VisitSummaryResponse.builder()
                            .visitId(vh.getVisitId())
                            .visitType(vh.getVisitType())
                            .visitCategory(vh.getVisitCategory())
                            .consultationMode(vh.getConsultationMode())
                            .visitDate(vh.getVisitDate())
                            .followUpDate(vh.getFollowUpDate())
                            .labs(new ArrayList<>())
                            .scans(new ArrayList<>())
                            .build()
            );

            if (ih != null) {
                if (ih.getTest() != null) {
                    response.getLabs().add(ih.getTest());
                }
                if (ih.getScans() != null) {
                    response.getScans().add(ih.getScans());
                }
            }
        }

        return new PageImpl<>(
                new ArrayList<>(map.values()),
                pageable,
                page.getTotalElements()
        );
    }*/


   /* public List<VisitSummaryResponse> getVisitSummary(
            String patientId,
            GynaeVisitSearchRequest req) {

        List<Object[]> rows =
                visitHeaderRepository.fetchVisitSummary(patientId, req.getFromDate(), req.getToDate(), req.getDoctorName());

        Map<Integer, VisitSummaryResponse> map = new LinkedHashMap<>();

        for (Object[] row : rows) {
            VisitHeaderEntity vh = (VisitHeaderEntity) row[0];
            InvestigationHistoryEntity ih = (InvestigationHistoryEntity) row[1];

            VisitSummaryResponse response = map.computeIfAbsent(
                    vh.getVisitId(),
                    id -> VisitSummaryResponse.builder()
                            .visitId(vh.getVisitId())
                            .visitType(vh.getVisitType())
                            .visitCategory(vh.getVisitCategory())
                            .consultationMode(vh.getConsultationMode())
                            .visitDate(vh.getVisitDate())
                            .followUpDate(vh.getFollowUpDate())
                            .labs(new ArrayList<>())
                            .scans(new ArrayList<>())
                            .build()
            );

            if (ih != null) {
                if (ih.getTest() != null) {
                    response.getLabs().add(ih.getTest());
                }
                if (ih.getScans() != null) {
                    response.getScans().add(ih.getScans());
                }
            }
        }

        return new ArrayList<>(map.values());
    }*/


   /* public List<VisitSummaryResponse> getVisitSummary(
            String patientId,
            LocalDate fromDate,
            LocalDate toDate,
            String search
    ) {

        List<Object[]> rows =
                visitHeaderRepository.fetchVisitSummary(patientId, fromDate, toDate, search);

        Map<Integer, VisitSummaryResponse.VisitSummaryResponseBuilder> map =
                new LinkedHashMap<>();

        for (Object[] row : rows) {
            VisitHeaderEntity vh = (VisitHeaderEntity) row[0];
            InvestigationHistoryEntity ih = (InvestigationHistoryEntity) row[1];

            map.computeIfAbsent(vh.getVisitId(), id ->
                    VisitSummaryResponse.builder()
                            .visitId(vh.getVisitId())
                            .visitType(vh.getVisitType())
                            .consultationMode(vh.getConsultationMode())
                            .visitDate(vh.getVisitDate())
                            .followUpDate(vh.getFollowUpDate())
                            .labs(new ArrayList<>())
                            .scans(new ArrayList<>())
            );

            if (ih != null) {
                if (ih.getTest() != null)
                    map.get(vh.getVisitId()).getLabs().add(ih.getTest());

                if (ih.getScans() != null)
                    map.get(vh.getVisitId()).getScans().add(ih.getScans());
            }
        }

        return map.values().stream()
                .map(VisitSummaryResponse.VisitSummaryResponseBuilder::build)
                .toList();
    }*/



    public Page<VisitSummaryResponse> getVisitHistory(
            String patientId,
            GynaeVisitSearchRequest req) {

        Pageable pageable = PageRequest.of(
                req.getPage(),
                req.getSize(),
                Sort.by(
                        Sort.Direction.fromString(req.getSortDirection()),
                        req.getSortBy()
                )
        );

        // STEP 1: Paginate visits
        Page<VisitHeaderEntity> visitPage =
                visitHeaderRepository.findVisits(
                        patientId,
                        req.getFromDate(),
                        req.getToDate(),
                        req.getConsultationMode(),
                        pageable
                );

        if (visitPage.isEmpty()) {
            return Page.empty(pageable);
        }

        // STEP 2: Collect visitIds
        Set<Integer> visitIds = visitPage.getContent()
                .stream()
                .map(VisitHeaderEntity::getVisitId)
                .collect(Collectors.toSet());

        // STEP 3: Fetch investigations
        List<InvestigationHistoryEntity> investigations =
                investigationHistoryRepository.findByVisitIds(
                        visitIds,
                        req.getSearch()
                );

        // STEP 4: Prepare response map
        Map<Integer, VisitSummaryResponse> responseMap = new LinkedHashMap<>();

        for (VisitHeaderEntity vh : visitPage.getContent()) {
            responseMap.put(
                    vh.getVisitId(),
                    VisitSummaryResponse.builder()
                            .visitId(vh.getVisitId())
                            .visitType(vh.getVisitType())
                            .visitCategory(vh.getVisitCategory())
                            .consultationMode(vh.getConsultationMode())
                            .visitDate(vh.getVisitDate())
                            .followUpDate(vh.getFollowUpDate())
                            .labs(new ArrayList<>())
                            .scans(new ArrayList<>())
                            .build()
            );
        }

        // STEP 5: Attach labs & scans
        for (InvestigationHistoryEntity ih : investigations) {
            VisitSummaryResponse res = responseMap.get(ih.getVisitId());
            if (res == null) continue;

            if (ih.getTest() != null) res.getLabs().add(ih.getTest());
            if (ih.getScans() != null) res.getScans().add(ih.getScans());
        }

        return new PageImpl<>(
                new ArrayList<>(responseMap.values()),
                pageable,
                visitPage.getTotalElements()
        );
    }
}
