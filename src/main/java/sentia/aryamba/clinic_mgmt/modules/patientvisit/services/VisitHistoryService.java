package sentia.aryamba.clinic_mgmt.modules.patientvisit.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MVisitHistory;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.InvestigationHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.specs.VisitsSpecification;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VisitHistoryService {

    private final StaffAccessService staffAccessService;
    private final VisitHistoryDetailHelper currentPregnancyHelper;
    private final VisitHistoryRepository visitHistoryRepository;
    private final AppMessageSource ms;
    private final StaffActorService staffActorService;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;
    private final InvestigationHistoryRepository investigationHistoryRepository;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final DoctorRepo doctorRepo;
    private final CurrentPregnancyRepo currentPregnancyRepo;



    public VisitHistoryDetails getVisitHistoryById(CurrentStaff staff, String patientId, Integer visitId) {
        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MVisitHistory.patient_id_required));
        }

        VisitHistoryDetails currentPregnancyDetails = currentPregnancyHelper.buildScopedVisitHistoryDetails(

                patientId,visitId
        );

        if (currentPregnancyDetails == null) {
            throw HttpException.notFound(
                    ms.get(MVisitHistory.get_patient_visithistory_failed_title),
                    ms.get(MVisitHistory.get_patient_visithistory_details_failed_details)
            );
        }

        return currentPregnancyDetails;
    }

    public List<VisitHistoryDetails> getVisitHistoryListById(CurrentStaff staff, String patientId) {
        staffAccessService.ensureAuthorized(staff);
        if (patientId == null) {
            throw HttpException.badRequest(ms.get(MVisitHistory.patient_id_required));
        }

        List<VisitHistoryDetails> pregnancyDetailsList = currentPregnancyHelper.buildScopedVisitHistoryDetails(

                patientId
        );

        if (pregnancyDetailsList == null) {
            throw HttpException.notFound(
                    ms.get(MVisitHistory.get_patient_visithistory_failed_title),
                    ms.get(MVisitHistory.get_patient_visithistory_details_failed_details)
            );
        }

        return pregnancyDetailsList;
    }


    public List<VisitHistoryDetails> buildScopedPregnancyDetails(  String patientId) {
        if (  patientId == null) {
            return null;
        }
        List<VisitHistoryEntity> currentPregOpt =
                visitHistoryRepository.findByPatientId(patientId);
        return currentPregOpt.stream()
                .map(this::mapToPregDetails)
                .collect(Collectors.toList());

    }

    private VisitHistoryDetails mapToPregDetails(VisitHistoryEntity req) {
        VisitHistoryDetails entity = new VisitHistoryDetails();

        entity.setVisitHistoryId(req.getVisitHistoryId());
        entity.setBranchId(req.getBranchId());
        entity.setPatientId(req.getPatientId());
        entity.setVisitId(req.getVisitId());
        entity.setVisitDate(req.getVisitDate());
        entity.setSymptoms(req.getSymptoms());
        entity.setComplaints(req.getComplaints());
        entity.setPlanOfManagement(req.getPlanOfManagement());
        entity.setRisks(req.getRisks());

        entity.setPregnancyId(req.getPregnancyId());
        entity.setDoctorPrivateNotes(req.getDoctorPrivateNotes());
        entity.setAppointmentId(req.getAppointmentId());
        entity.setPatientStatus(req.getVisitPatientStatus());
        entity.setPaymentAmount(req.getPaymentAmount());
        entity.setPaymentStatus(req.getPaymentStatus());
        entity.setFollowUpDate(req.getFollowupDate());

        entity.setFollowUpMode(req.getFollowupMode());
        entity.setFollowUpInstructions(req.getFollowupInstruction());
        entity.setFollowUpUnit(req.getFollowupUnit());
        entity.setFollowUpValue(req.getFollowupValue());

        entity.setDiagnosis(req.getDiagnosis());
        entity.setDoctorId(req.getDoctorId());

        entity.setVisitCategory(req.getVisitCategory());
        entity.setVisitType(req.getVisitType());
        entity.setVisitDate(req.getVisitDate());
        entity.setVisitTime(req.getVisitTime());
        entity.setParentVisitId(req.getParentVisitId());


        entity.setCreatedAt(req.getCreatedAt());
        entity.setUpdatedAt(req.getUpdatedAt());

        Long createdById = req.getCreatedBy();
        Long updatedById = req.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

        Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        entity.setCreator(createdById != null ? actors.get(createdById) : null);
        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);
        return entity;
    }

    public CompleteVisitDetailsDTO getCompleteVisit(String patientId,Integer visitId) {

        String doctorRegistrationNo = "", doctorQualification = "", doctorSignature = "";
        LocalDate lmp = null, scanEdd = null;

        VisitHistoryDTO visitHistoryDTO = new VisitHistoryDTO();
        List<PrescriptionDetailsDTO> prescriptionDetailsDTOS = new ArrayList<>();
        List<InvestigationHistoryDTO> investigationsDetailsDTOS = new ArrayList<>();


        VisitHistoryEntity visit = visitHistoryRepository.findVisitDetails(patientId,visitId);
        if (visit == null)
            throw new RuntimeException("Visit not found");

        var doctorEntity = staffRepo.findById(visit.getDoctorId());
        if (doctorEntity.isEmpty()) {
            throw new DataIntegrityException("Doctor not found for id: " + visit.getDoctorId() + " in visit id: " + visit.getVisitId());
        }

        visit.setDoctorName(doctorEntity.get().getFullName());



        List<PrescriptionDetailsEntity> prescriptions = prescriptionDetailsRepository.findByVisitId(patientId,visitId,visit.getVisitType());
        List<InvestigationHistoryEntity> investigations = investigationHistoryRepository.findByVisitId(patientId,visitId,visit.getVisitType());

        prescriptionDetailsDTOS =
                prescriptions.stream()
                        .map(PrescriptionDetailsDTO::toDTO)
                        .collect(Collectors.toList());

        investigationsDetailsDTOS =
                investigations.stream()
                        .map(InvestigationHistoryDTO::toDTO)
                        .collect(Collectors.toList());

        var patient = patientRepo.findByPatientId(patientId);

        if (visit.getDoctorId() != null) {
            var staffEntity = staffRepo.findById(visit.getDoctorId());
            if (staffEntity != null && !staffEntity.isEmpty()) {
                visit.setDoctorName(staffEntity.get().getFullName());

            }
            var docEntity = doctorRepo.findById(visit.getDoctorId());
            if (docEntity != null && !docEntity.isEmpty()) {

                doctorQualification = docEntity.get().getQualification();
                doctorRegistrationNo = docEntity.get().getRegistrationNo();
                doctorSignature = docEntity.get().getDigitalSignatureUrl();
            }
        }


        Integer currentPreg = currentPregnancyRepo.findPatientCurrentPregId(patientId);
        var curPregnancy = currentPregnancyRepo.findByPatientIdAndPatientPregId(patientId,currentPreg);

        if(curPregnancy != null && !curPregnancy.isEmpty())
        {
            lmp = curPregnancy.get().getLmpDate();
            scanEdd = curPregnancy.get().getScanEDD();
        }




        return new CompleteVisitDetailsDTO(visitHistoryDTO.toDTO(visit),prescriptionDetailsDTOS.stream().toList(),investigationsDetailsDTOS,
                patient.get().getPatientId(),patient.get().getName(),patient.get().getAgeInYears(),patient.get().getPhone(),visit.getDoctorName(),doctorSignature,doctorQualification,doctorRegistrationNo,lmp, scanEdd);
    }

/*
    public List<CompleteVisitDetailsDTO> getCompleteVisitList(Long patientId) {

        List<CompleteVisitDetailsDTO> completeVisitDetailsDTOList = new ArrayList<>();
        List<VisitHistoryEntity> visitList = visitHistoryRepository.findVisitDetails(patientId);
        if (visitList == null)
            throw new RuntimeException("Visit not found");

        List<PrescriptionDetailsEntity> prescriptions = prescriptionDetailsRepository.findByVisitId(patientId);
        List<InvestigationHistoryEntity> investigations = investigationHistoryRepository.findByVisitId(patientId);

        for(VisitHistoryEntity visit : visitList) {
            completeVisitDetailsDTOList.add(new CompleteVisitDetailsDTO(
                    visit.getId(),
                    visit.getVisitDate(),
                    visit.getPatientId(),
                    visit.getDoctorId(),
                    visit.getVisitCategory(),
                    visit.getConsultationMode(),
                    visit.getComplaints(),
                    visit.getSymptoms(),
                    visit.getDiagnosis(),
                    visit.getRisks(),
                    visit.getPlanOfManagement(),
                    visit.getDoctorPrivateNotes(),
                    visit.getPaymentAmount(),
                    visit.getPaymentStatus(),
                    prescriptions,
                    investigations
            ));
        }


       */
/* List<VisitHistoryEntity> visitHistoryEntityList = new ArrayList<>();
        for(VisitHistoryEntity newVisitHistoryEntity : visit) {

            visitHistoryEntityList.add(newVisitHistoryEntity);

        }*//*


       */
/* completeVisitDetailsDTOList.add(visitHistoryEntityList,
                prescriptions,
                investigations
        ));*//*


        return completeVisitDetailsDTOList;
    }
*/

    public List<VisitListItemDTO> getVisitHistorybyPatient(String patientId) {

            return visitHistoryRepository.getVisitList(patientId);


    }


    public Page<VisitHistoryEntity> searchReports(
            String patientId,
            VisitSearchRequest request) {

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

        Specification<VisitHistoryEntity> spec =
                VisitsSpecification.build(patientId, request);

        return visitHistoryRepository.findAll(spec, pageable);
    }



    public PageResponse<VisitListItemDTO> getVisitHistory(CurrentActor actor,
            String patientId, String[] visitType,
                                                          VisitSearchRequest request
    ) {

        checkPermissions(actor);

        Page<VisitHistoryEntity> page =
                searchReports(patientId, request);

        List<Integer> visitIds = page.getContent()
                .stream()
                .map(VisitHistoryEntity::getVisitId)
                .toList();

        Map<Integer, List<InvestigationHistoryEntity>> investigationsByVisit =
                investigationHistoryRepository
                        .findByPatientIdAndVisitTypeInAndVisitIdIn(patientId, visitType, visitIds)
                        .stream()
                        .collect(Collectors.groupingBy(
                                InvestigationHistoryEntity::getVisitId
                        ));


        List<Long> doctorIds = page.getContent()
                .stream()
                .map(VisitHistoryEntity::getDoctorId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        Map<Long, String> doctorNameMap = staffRepo
                .findAllById(doctorIds)
                .stream()
                .collect(Collectors.toMap(
                        StaffEntity::getStaffId,
                        StaffEntity::getFullName
                ));

        List<VisitListItemDTO> items = page.getContent()
                .stream()
                .map(visit -> VisitListItemDTO.toDTO(
                        visit,
                        investigationsByVisit.getOrDefault(
                                visit.getVisitId(),
                                List.of()
                        ),
                        doctorNameMap.get(visit.getDoctorId())
                ))
                .toList();

        return new PageResponse<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
    private void checkPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ANCPNC_VISIT_VIEW);
        }
    }

}
