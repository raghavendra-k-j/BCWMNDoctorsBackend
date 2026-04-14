package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.InvestigationHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.math.BigDecimal;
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
    private final BranchRepo branchRepo;
    private final DoctorRepo doctorRepo;
    private final PatientRepo patientRepo;
    private final StaffAccessService staffAccessService;



    public CompleteGynaecologyVisitDetails getCompleteVisit(String patientId, Integer visitId) {

        String doctorRegistrationNo ="", doctorQualification = "";
        VisitHeaderEntity visit = visitHeaderRepository.findGynaeVisitDetails(patientId,visitId);
        if (visit == null)
            throw new RuntimeException("Visit not found");

        if(visit.getSeenBy() !=null ) {
            var staffEntity = staffRepo.findById(visit.getSeenBy());
            if (staffEntity != null && !staffEntity.isEmpty()) {
                visit.setDoctorName(staffEntity.get().getFullName());

            }
            var docEntity = doctorRepo.findById(visit.getSeenBy());
            if (docEntity != null && !docEntity.isEmpty()) {
                visit.setDoctorSignature(docEntity.get().getDigitalSignatureUrl());
                doctorQualification = docEntity.get().getQualification();
                doctorRegistrationNo = docEntity.get().getRegistrationNo();
            }
        }

        if(visit.getBranchId() !=null ) {
            var branchEntity = branchRepo.findById(visit.getBranchId());
            if (branchEntity != null && !branchEntity.isEmpty()) {
                visit.setBranchName(branchEntity.get().getName());

            }
        }



        List<PrescriptionDetailsEntity> prescriptions = prescriptionDetailsRepository.findByVisitId(patientId,visitId,visit.getVisitType());
        prescriptions.addAll(prescriptionDetailsRepository.findByPatientIdAndVisitIdAndVisitTypeAndIsCurrentMedicationTrueAndIsActiveTrue(patientId,visitId,visit.getVisitType()));
        List<InvestigationHistoryEntity> investigations = investigationHistoryRepository.findByVisitId(patientId,visitId,visit.getVisitType());
        
        // List<MedicalHistoryData> medicalHistoryDataList = medicalHistoryDataRepository.findMedHistoryByPatientIdAndVisitType(patientId,visit.getVisitType());
        // medicalHistoryDataList.addAll(medicalHistoryDataRepository.findPersonalHistoryByPatientIdAndVisitIdAndVisitType(patientId,visit.getVisitType(),visitId));

        List<DiagnosisEntity> diagnosisEntityList = diagnosisRepository.findByVisitId(patientId,visitId);
        List<DiagnosisFollowupEntity> diagnosisFollowupEntityList = diagnosisFollowUpReposistory.findByVisitId(patientId,visitId);
        ExaminationEntity examinationEntity = examinationRepository.findByVisitId(patientId,visitId);
        GynaecologyEntity gynaecologyEntity = gynaecologyRepository.findByVisitId(patientId,visitId);

        Optional<PatientEntity> patientEntity = patientRepo.findByPatientId(patientId);




        return new CompleteGynaecologyVisitDetails(VisitHeaderDetails.toDetails(visit),diagnosisEntityList,diagnosisFollowupEntityList, ExaminationDetails.toDetails(examinationEntity),GynaecologyDetails.toDetails(gynaecologyEntity),null,prescriptions,
                investigations);
               // ,patientEntity.get().getPatientId(),patientEntity.get().getName(),patientEntity.get().getAge(),patientEntity.get().getPhone(),patientEntity.get().getDob(),doctorQualification,doctorRegistrationNo);
    }


   /* public List<DiagnosisDetails> getPreviousVisitDiagnosisDetails(String patientId, Integer visitId)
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
*/

    public List<DiagnosisDetails> getActiveDiagnosisDetails(String patientId, Integer visitId)
    {
        List<DiagnosisEntity> list =
                diagnosisRepository.findActiveDiagnosisByPatientId(patientId, visitId );

        if (list.isEmpty()) {
            return List.of();
        }


        return list
                .stream()
                .map(DiagnosisMapper::toResponse)
                .toList();


    }

/*
    public List<DiagnosisDetails> getDiagnosisFlow(String patientId, Integer visitId) {

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId,visitId);

        return diagnoses.stream()
                //.filter(d -> visitId == null || d.getVisitId() <= visitId)
                .map(diagnosis -> {

                    List<DiagnosisFollowupEntity> followups =
                            diagnosisFollowUpReposistory.findByVisitDiagnosisIdOrderByCreatedAtAsc(
                                    diagnosis.getVisitDiagnosisId().longValue()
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
*/


    public Page<VisitSummaryResponse> getVisitHistory(
            CurrentActor actor, String patientId,
            GynaeVisitSearchRequest req, String  visitType) {

        checkPermissions(actor);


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
                        req.getSearch(),visitType,patientId
                );

        List<GynaecologyEntity> gynaecologyEntities = gynaecologyRepository.findGynaecologyByVisitIds(patientId,visitIds,req.getSearch());

        // STEP 4: Prepare response map
        Map<Integer, VisitSummaryResponse> responseMap = new LinkedHashMap<>();

        for (VisitHeaderEntity vh : visitPage.getContent()) {
           Optional<StaffEntity> staffEntity =  staffRepo.findById(vh.getSeenBy());
            responseMap.put(
                    vh.getVisitId(),
                    VisitSummaryResponse.builder()
                            .visitId(vh.getVisitId())
                            .visitType(vh.getVisitType())
                            .visitCategory(vh.getVisitCategory())
                            .consultationMode(vh.getConsultationMode())
                            .visitDate(vh.getVisitDate())
                            .followUpDate(vh.getFollowUpDate())
                            .seenBy(staffEntity != null && !staffEntity.isEmpty() ? staffEntity.get().getFullName() : "" )
                            .labs(new ArrayList<>())
                            .scans(new ArrayList<>())
                            .presentComplaints("")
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

        // STEP 6: Attach present complaints
        for (GynaecologyEntity g : gynaecologyEntities) {
            VisitSummaryResponse res = responseMap.get(g.getVisitId());
            if (res == null) continue;

            if (g.getPresentComplaints() != null) res.setPresentComplaints(g.getPresentComplaints());
        }

        if (req.getSearch() != null && !req.getSearch().isEmpty()) {
            responseMap.values().removeIf(res ->
                    res.getLabs().isEmpty() &&
                            res.getScans().isEmpty() &&
                            res.getPresentComplaints().isEmpty()
            );
        }

        return new PageImpl<>(
                new ArrayList<>(responseMap.values()),
                pageable,
                visitPage.getTotalElements()
        );
    }

    public PrePopulateResponse getMenarcheAndHeight(
            String patientId,
            Integer visitId
    ) {

        /*Integer menarche = gynaecologyRepository
                .findTopByPatientIdOrderByCreatedByDesc(patientId)
                .map(GynaecologyEntity::getMenarche)
                .orElse(null);*/

      Optional<GynaecologyEntity> gynaecologyEntity =   gynaecologyRepository
                .findTopByPatientIdAndMenarcheIsNotNullOrderByCreatedByAsc(patientId);

        BigDecimal height = examinationRepository
                .findTopByPatientIdAndExamHeightIsNotNullOrderByCreatedByAsc(patientId)
                .map(ExaminationEntity::getExamHeight)
                .orElse(null);

        return PrePopulateResponse.builder()
                .patientId(patientId)
                .visitId(visitId)
                .menarche(gynaecologyEntity.map(GynaecologyEntity::getMenarche).orElse(null))
                .menopauseYear(gynaecologyEntity.map(GynaecologyEntity::getMenopauseAttainedYear).orElse(null))
                .height(height)
                .build();
    }

    public VisitSummaryForPrint getVisitSummaryForPrint(String patientId, Integer visitId) {

        String doctorRegistrationNo = "", doctorQualification = "", doctorSignature = "";
        String scans ="", labs = "";
        VisitHeaderEntity visit = visitHeaderRepository.findGynaeVisitDetails(patientId, visitId);
        if (visit == null)
            throw new RuntimeException("Visit not found");

        if (visit.getSeenBy() != null) {
            var staffEntity = staffRepo.findById(visit.getSeenBy());
            if (staffEntity != null && !staffEntity.isEmpty()) {
                visit.setDoctorName(staffEntity.get().getFullName());

            }
            var docEntity = doctorRepo.findById(visit.getSeenBy());
            if (docEntity != null && !docEntity.isEmpty()) {
                visit.setDoctorSignature(docEntity.get().getDigitalSignatureUrl());
                doctorQualification = docEntity.get().getQualification();
                doctorRegistrationNo = docEntity.get().getRegistrationNo();
                doctorSignature = docEntity.get().getDigitalSignatureUrl();
            }
        }

       /* if(visit.getBranchId() !=null ) {
            var branchEntity = branchRepo.findById(visit.getBranchId());
            if (branchEntity != null && !branchEntity.isEmpty()) {
                visit.setBranchName(branchEntity.get().getName());

            }
        }*/


        List<PrescriptionDetailsEntity> prescriptions = prescriptionDetailsRepository.findByVisitId(patientId, visitId,visit.getVisitType());
        List<InvestigationHistoryEntity> investigations = investigationHistoryRepository.findByVisitId(patientId, visitId,visit.getVisitType());
       /* List<MedicalHistoryData> medicalHistoryDataList = medicalHistoryDataRepository.findByVisitId(patientId,visitId);
        List<DiagnosisEntity> diagnosisEntityList = diagnosisRepository.findByVisitId(patientId,visitId);
        List<DiagnosisFollowupEntity> diagnosisFollowupEntityList = diagnosisFollowUpReposistory.findByVisitId(patientId,visitId);
        ExaminationEntity examinationEntity = examinationRepository.findByVisitId(patientId,visitId);
*/

        GynaecologyEntity gynaecologyEntity = gynaecologyRepository.findByVisitId(patientId, visitId);

        List<DiagnosisEntity> diagnosisEntityList =
                diagnosisRepository.findDiagnosisByPatientIdAndVisitId(patientId, visitId);

        Optional<PatientEntity> patientEntity = patientRepo.findByPatientId(patientId);

        if(investigations !=null && investigations.size() > 0 )
        {
            labs = investigations.get(0).getTest();
            scans = investigations.get(0).getScans();
        }


        return new VisitSummaryForPrint(visit.getVisitDate(),visit.getVisitTime(),visit.getConsultationMode(),gynaecologyEntity.getPresentComplaints(),
                scans,labs,visit.getAdvice(),visit.getFollowUpDate(),visit.getFollowUpMode(),
                visit.getFollowUpInstruction(),visit.getFollowUpUnit(),visit.getFollowUpValue(),patientId,patientEntity.get().getName(),patientEntity.get().getAgeInYears(),patientEntity.get().getPhone(),
                visit.getDoctorName(),doctorSignature,doctorQualification,doctorRegistrationNo,diagnosisEntityList,prescriptions);
    }


    public List<DiagnosisFollowUpDetails> getDiagnosisWithFollowups(CurrentActor actor, String patientId, Integer visitId) {

        checkPermissions(actor);
        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId, visitId);

        return diagnoses.stream()
                .map(diagnosis -> {

                    List<DiagnosisFollowupEntity> followups =
                            diagnosisFollowUpReposistory
                                    .findByVisitDiagnosisIdAndVisitIdLessThanOrderByCreatedAtAsc(
                                            diagnosis.getVisitDiagnosisId().longValue(),visitId
                                    );

                    List<DiagnosisFollowUpChildDetails> childList = followups.stream()
                            .map(f ->
                                    DiagnosisFollowUpChildDetails.builder()
                                            .finalVisitId(f.getVisitId())
                                            .origin(f.getInitialOrigin())
                                            .diagnosisName(diagnosis.getDiagnosisName())
//                                            .identifiedDate(diagnosis.getIdentifiedDate())
                                            .visitDiagnosisId(f.getVisitDiagnosisId())
                                            .diagnosisStatus(f.getDiagnosisStatus())
                                            .treatment(f.getTreatment())
                                            .notes(f.getNotes())
                                            .followUpVisitDate(f.getCreatedAt())
                                            .build()
                            )
                            .toList();

                    return DiagnosisFollowUpDetails.builder()
                            .diagnosisFollowupId(
                                    followups.isEmpty() ? null : followups.get(0).getDiagnosisFollowupId()
                            )
                            .patientId(diagnosis.getPatientId())
                            .diagnosisName(diagnosis.getDiagnosisName())
//                            .identifiedDate(diagnosis.getIdentifiedDate())
                            .visitDiagnosisId(diagnosis.getVisitDiagnosisId())
                            .visitId(diagnosis.getVisitId())
                            .visitDate(diagnosis.getCreatedAt())
                            .initialOrigin(diagnosis.getDiagnosisInitialStatus())
                            .finalStatus(childList != null && childList.size() >0 ? childList.get(childList.size()-1).getDiagnosisStatus() : "Active")
                            .status("Active")
                            .notes(diagnosis.getNotes())
                            .treatment(diagnosis.getDiagnosisTreatment())
                            .followUpChildDetails(childList)   // <-- list of children
                            .build();

                })
                .toList();
    }


/*
    public List<DiagnosisFollowUpDetails> getDiagnosisWithLatestFollowup(String patientId, Integer visitId) {

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId, visitId);

        return diagnoses.stream()
                .flatMap(diagnosis -> {

                    Optional<DiagnosisFollowupEntity> latestFollowup =
                            diagnosisFollowUpReposistory
                                    .findByVisitDiagnosisIdOrderByCreatedAtDesc(
                                            diagnosis.getVisitDiagnosisId().longValue()
                                    );

                  */
/*  if (latestFollowup.isEmpty()) {
                        return Stream.empty();
                    }*//*


                    DiagnosisFollowUpChildDetails child = null;
                    DiagnosisFollowupEntity f = new DiagnosisFollowupEntity();

                    if (!latestFollowup.isEmpty()) {
                         f = latestFollowup.get();

                         child =
                                DiagnosisFollowUpChildDetails.builder()
                                        .finalVisitId(f.getVisitId())
                                        .origin(f.getInitialOrigin())
                                        .diagnosisName(diagnosis.getDiagnosisName())
                                        .visitDiagnosisId(f.getVisitDiagnosisId())
                                        .diagnosisStatus(f.getDiagnosisStatus())
                                        .treatment(f.getTreatment())
                                        .notes(f.getNotes())
                                        .followUpVisitDate(f.getCreatedAt().toLocalDate())
                                        .build();
                    }

                    DiagnosisFollowUpDetails details =
                            DiagnosisFollowUpDetails.builder()
                                    .diagnosisFollowupId(f.getDiagnosisFollowupId())
                                    .patientId(diagnosis.getPatientId())
                                    .diagnosisName(diagnosis.getDiagnosisName())
                                    .visitDiagnosisId(diagnosis.getVisitDiagnosisId())
                                    .visitId(diagnosis.getVisitId())
                                    .visitDate(diagnosis.getCreatedAt().toLocalDate())
                                    .initialOrigin(diagnosis.getDiagnosisInitialStatus())
                                    .followUpChildDetails(child)
                                    .build();

                    return Stream.of(details);

                })
                .toList();
    }
*/



/*
    public List<DiagnosisDetails> getDiagnosisFlowNew(String patientId, Integer visitId) {

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId,visitId);

        return diagnoses.stream()
                //.filter(d -> visitId == null || d.getVisitId() <= visitId)
                .map(diagnosis -> {

                    List<DiagnosisFollowupEntity> followups =
                            diagnosisFollowUpReposistory.findTopByVisitDiagnosisIdOrderByCreatedAtDesc(
                                     diagnosis.getVisitDiagnosisId().longValue()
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


                    Map<Long, DiagnosisFollowUpDetails> followupDtosMap =
                            followups.stream()
                                    .map(f -> DiagnosisFollowUpDetails.builder()
                                            .diagnosisFollowupId(f.getDiagnosisFollowupId())
                                            .patientId(f.getPatientId())
                                            .visitDiagnosisId(f.getVisitDiagnosisId())
                                            .visitId(f.getVisitId())
                                            .initialOrigin(f.getInitialOrigin())
                                            .diagnosisStatus(f.getDiagnosisStatus())
                                            .treatment(f.getTreatment())
                                            .notes(f.getNotes())
                                            .build())
                                    .collect(Collectors.toMap(
                                            DiagnosisFollowUpDetails::getVisitDiagnosisId,
                                            Function.identity(),
                                            (existing, replacement) -> replacement   // if duplicate key
                                    ));


                    String status = ""; String origin = ""; String treatement = "";String notes="";

                    origin = diagnosis.getDiagnosisInitialStatus();
                    treatement = diagnosis.getDiagnosisTreatment();
                    notes = diagnosis.getNotes();


                    if(followupDtosMap != null && followupDtosMap.size()>0)
                    {
                        status = followupDtosMap.get(diagnosis.getVisitDiagnosisId()).getDiagnosisStatus();
                    }


                    return DiagnosisDetails.builder()
                            .patientId(diagnosis.getPatientId())
                            .diagnosisName(diagnosis.getDiagnosisName())
                            .diagId(diagnosis.getDiagId())
                            .icdCode(diagnosis.getIcdCode())
                           // .visitType(diagnosis.getVisitType())
                            .visitId(diagnosis.getVisitId())
                            .diagnosisTreatment(treatement)

                            .notes(notes)
                            .visitDiagnosisId(diagnosis.getVisitDiagnosisId())
                            .diagnosisInitialStatus(origin)
                            .diagnosisFinalStatus(status)
                            //.createdAt(diagnosis.getCreatedAt())
//                            .diagnosisFinalStatus(diagnosis.getDiagnosisFinalStatus())
//                            .diagnosisResolvedDate(diagnosis.getDiagnosisResolvedDate())
//                            .diagnosisFinalVisitId(diagnosis.getDiagnosisFinalVisitId())
//                            .followUps(followupDtos)
                            .build();
                })
                .toList();
    }
*/


/*
    public List<DiagnosisDetails> getPreviousDiagnosisNew(String patientId, Integer visitId) {

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId,visitId);

        return diagnoses.stream()
                //.filter(d -> visitId == null || d.getVisitId() <= visitId)
                .map(diagnosis -> {

                    List<DiagnosisFollowupEntity> followups =
                            diagnosisFollowUpReposistory.findTopByVisitDiagnosisIdOrderByCreatedAtDesc(
                                    diagnosis.getVisitDiagnosisId().longValue()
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


                    Map<Long, DiagnosisFollowUpDetails> followupDtosMap =
                            followups.stream()
                                    .map(f -> DiagnosisFollowUpDetails.builder()
                                            .diagnosisFollowupId(f.getDiagnosisFollowupId())
                                            .patientId(f.getPatientId())
                                            .visitDiagnosisId(f.getVisitDiagnosisId())
                                            .visitId(f.getVisitId())
                                            .initialOrigin(f.getInitialOrigin())
                                            .diagnosisStatus(f.getDiagnosisStatus())
                                            .treatment(f.getTreatment())
                                            .notes(f.getNotes())
                                            .build())
                                    .collect(Collectors.toMap(
                                            DiagnosisFollowUpDetails::getVisitDiagnosisId,
                                            Function.identity(),
                                            (existing, replacement) -> replacement   // if duplicate key
                                    ));


                    String status = ""; String origin = ""; String treatement = "";String notes="";




                    if(followupDtosMap != null && followupDtosMap.size()>0)
                    {
                        status = followupDtosMap.get(diagnosis.getVisitDiagnosisId()).getDiagnosisStatus();
                        origin =  followupDtosMap.get(diagnosis.getVisitDiagnosisId()).getInitialOrigin();
                        treatement = followupDtosMap.get(diagnosis.getVisitDiagnosisId()).getTreatment();
                        notes = followupDtosMap.get(diagnosis.getVisitDiagnosisId()).getNotes();
                    }else {
                        origin = diagnosis.getDiagnosisInitialStatus();
                        treatement = diagnosis.getDiagnosisTreatment();
                        notes = diagnosis.getNotes();
                    }


                    return DiagnosisDetails.builder()
                            .patientId(diagnosis.getPatientId())
                            .diagnosisName(diagnosis.getDiagnosisName())
                            .diagId(diagnosis.getDiagId())
                            .icdCode(diagnosis.getIcdCode())
                            // .visitType(diagnosis.getVisitType())
                            .visitId(diagnosis.getVisitId())
                            .diagnosisTreatment(treatement)

                            .notes(notes)
                            .visitDiagnosisId(diagnosis.getVisitDiagnosisId())
                            .diagnosisInitialStatus(origin)
                            .diagnosisFinalStatus(status)
                            //.createdAt(diagnosis.getCreatedAt())
//                            .diagnosisFinalStatus(diagnosis.getDiagnosisFinalStatus())
//                            .diagnosisResolvedDate(diagnosis.getDiagnosisResolvedDate())
//                            .diagnosisFinalVisitId(diagnosis.getDiagnosisFinalVisitId())
//                            .followUps(followupDtos)
                            .build();
                })
                .toList();
    }
*/


  /*  public List<DiagnosisFollowUpDetails> getDiagnosisWithLatestFollowup(String patientId, Integer visitId) {

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findLatestPreviousDiagnosis(patientId, visitId);

        return diagnoses.stream()
                .map(diagnosis -> {

                    Optional<DiagnosisFollowupEntity> latestFollowup =
                            diagnosisFollowUpReposistory
                                    .findTopByVisitDiagnosisIdOrderByCreatedAtDesc(
                                            diagnosis.getVisitDiagnosisId().longValue()
                                    );

                    List<DiagnosisFollowUpDetails> followUps = new ArrayList<>();


                    latestFollowup.ifPresent(f -> {

                        DiagnosisFollowUpChildDetails child =
                                DiagnosisFollowUpChildDetails.builder()
                                        .finalVisitId(f.getVisitId())
                                        .origin(f.getInitialOrigin())
                                        .diagnosisName(diagnosis.getDiagnosisName())
                                        .visitDiagnosisId(f.getVisitDiagnosisId())
                                        .diagnosisStatus(f.getDiagnosisStatus())
                                        .treatment(f.getTreatment())
                                        .notes(f.getNotes())
                                        .build();


                        followUps.add(
                                DiagnosisFollowUpDetails.builder()
                                        .diagnosisFollowupId(f.getDiagnosisFollowupId())
                                        .patientId(f.getPatientId())
                                        .diagnosisName(diagnosis.getDiagnosisName())
                                        .visitDiagnosisId(f.getVisitDiagnosisId())
                                        .visitId(diagnosis.getVisitId())
                                        //.finalVisitId(f.getVisitId())
                                        .initialOrigin(diagnosis.getDiagnosisInitialStatus())
                                        .followUpChildDetails(child)
                                        //.diagnosisStatus(f.getDiagnosisStatus())
                                        //.treatment(f.getTreatment())
                                        // .notes(f.getNotes())
                                        .build()
                        );
                    });


                    return followUps;

                   *//* return DiagnosisFollowUpDetails.builder()
                            .patientId(diagnosis.getPatientId())
                            .diagnosisName(diagnosis.getDiagnosisName())
//                            .diag(diagnosis.getDiagId())
//                            .icdCode(diagnosis.getIcdCode())
                            .visitId(diagnosis.getVisitId())
                            .visitDiagnosisId(diagnosis.getVisitDiagnosisId())
                            .initialOrigin(diagnosis.getDiagnosisInitialStatus())
//                            .tre(diagnosis.getDiagnosisTreatment())
//                            .notes(diagnosis.getNotes())
                            .followUps(followUps)   // contains only latest
                            .build();
                })
                .toList();*//*
    }*/


    private void checkPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.GYNAE_VISIT_VIEW);
        }
    }

    public List<DiagnosisFollowUpChildDetails> getActiveDiagnosisFollowUpDetails(CurrentActor actor,String patientId, Integer visitId)
    {
        checkPermissions(actor);

        List<DiagnosisFollowupEntity> list =
                diagnosisFollowUpReposistory.findByVisitId(patientId, visitId);

        if (list.isEmpty()) {
            return List.of();
        }

        return list.stream()
                .map(DiagnosisFollowUpChildDetails::fromEntity)
                .toList();


    }



}


