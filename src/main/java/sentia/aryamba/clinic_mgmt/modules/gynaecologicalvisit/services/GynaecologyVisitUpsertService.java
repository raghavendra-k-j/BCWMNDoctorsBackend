package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MVisitHistory;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.context.GynaecologyVisitUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.InvestigationReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.InvestigationHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GynaecologyVisitUpsertService {

    private final StaffAccessService staffAccessService;
    private final GynaeVisitHelperService visitHistoryHelperService;

    private final VisitHeaderRepository visitHistoryRepo;
    private final ExaminationRepository examinationRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final DiagnosisFollowUpReposistory diagnosisFollowUpReposistory;
    private final GynaecologyRepository gynaecologyRepository;
    private final MedicalHistoryDataRepository medicalHistoryDataRepository;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;
    private final InvestigationHistoryRepository investigationHistoryRepository;

    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final CurrentPregnancyRepo currentPregnancyRepo;


    @Transactional
    public CompleteGynaecologyVisitDetails upsertGynaeVisit(CurrentStaff actor, GynaecologyVisitUpsertReq req) {

        StringTrimmer.trimAllStringsToNull(req);

        // Context
        GynaecologyVisitUpsertContext ctx = new GynaecologyVisitUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getVisitHeaderReq().getVisitHeaderId() != null && req.getVisitHeaderReq().getVisitHeaderId() != 0);//TODO - what else can be used

        // Permissions
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.GYNAE_VISIT_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.GYNAE_VISIT_CREATE);
        }

        // If updating, fetch existing visit
        if (ctx.isUpdate()) {
            VisitHeaderEntity existing = visitHistoryHelperService.findActiveByIdInScopeOrThrow(
                    actor, req.getVisitHeaderReq().getVisitHeaderId());
            ctx.setExistingVisitHeader(existing);


            List<MedicalHistoryData> existingMedicalList =
                    medicalHistoryDataRepository.findByPatientIdAndVisitIdAndVisitType(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId(), req.getVisitHeaderReq().getVisitType());
            Map<Integer, MedicalHistoryData> existingMap = existingMedicalList.stream()
                    .collect(Collectors.toMap(
                            MedicalHistoryData::getMedicalHistoryDataId,
                            Function.identity()));
            ctx.setExistingMedicalHistoryMap(existingMap);

            List<DiagnosisEntity> existingDiagnosisList =
                    diagnosisRepository.findByPatientIdAndVisitIdAndVisitType(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId(), req.getVisitHeaderReq().getVisitType());
            Map<Long, DiagnosisEntity> existingDiagnosisMap = existingDiagnosisList.stream()
                    .collect(Collectors.toMap(
                            DiagnosisEntity::getVisitDiagnosisId,
                            Function.identity()));
            ctx.setExistingDiagnosisMap(existingDiagnosisMap);

            List<PrescriptionDetailsEntity> existingPrescriptionList =
                    prescriptionDetailsRepository.findByPatientIdAndVisitIdAndVisitType(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId(), req.getVisitHeaderReq().getVisitType());
            Map<Integer, PrescriptionDetailsEntity> existingPrescriptionMap = existingPrescriptionList.stream()
                    .collect(Collectors.toMap(
                            PrescriptionDetailsEntity::getPresscriptionId,
                            Function.identity()));
            ctx.setExistingPrescriptionList(existingPrescriptionMap);


            List<InvestigationHistoryEntity> existingInvestigationList =
                    investigationHistoryRepository.findByPatientIdAndVisitIdAndVisitType(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId(), req.getVisitHeaderReq().getVisitType());
            Map<Integer, InvestigationHistoryEntity> existingInvestigationMap = existingInvestigationList.stream()
                    .collect(Collectors.toMap(
                            InvestigationHistoryEntity::getInvestigationId,
                            Function.identity()));
            ctx.setExistingInvestigationList(existingInvestigationMap);


            ExaminationEntity existingExamination =
                    examinationRepository.findByPatientIdAndVisitId(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId());
            ctx.setExaminationEntity(existingExamination);

            GynaecologyEntity existingGynae =
                    gynaecologyRepository.findByPatientIdAndVisitId(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId());
            ctx.setGynaecologyEntity(existingGynae);

        }

        // Save entities
        ResEither<HttpError, CompleteGynaecologyVisitDetails> result = doUpsert(actor, req, ctx);

        if (result.isError()) {
            String title = ctx.isUpdate() ? ms.get(MVisitHistory.update_patient_failed_title) : ms.get(MVisitHistory.create_patient_failed_title);
            throw HttpException.fromError(title, result.getError());
        }

        CompleteGynaecologyVisitDetails savedVisit = result.getValue();
        return savedVisit;
//        return detailHelper.buildVisitDetailsFromEntity(savedVisit);
    }

    private ResEither<HttpError, CompleteGynaecologyVisitDetails> doUpsert(
            CurrentStaff actor,
            GynaecologyVisitUpsertReq req,
            GynaecologyVisitUpsertContext ctx) {

        ExaminationEntity examination = null;
        VisitHeaderEntity visit = null;
        GynaecologyEntity gynecology = null;

        List<DiagnosisFollowupEntity> diagnosisFollowUpEntityList = new ArrayList<>();

        // Perform Db Uniqueness Validation
        if (!ctx.isUpdate()) {
            var validationError = performUniquenessValidation(req, ctx);
            if (validationError != null) {
                return ResEither.error(validationError);
            }
        }


        // Clone old
        ExaminationEntity oldExaminationEntity = null;
        GynaecologyEntity oldgynaecologyEntity = null;
        VisitHeaderEntity oldVisitEntity = ctx.isUpdate() ? ctx.getExistingVisitHeader().clone() : null;
        if (ctx.getExaminationEntity() != null)
            oldExaminationEntity = ctx.isUpdate() ? ctx.getExaminationEntity().clone() : null;
        if (ctx.getGynaecologyEntity() != null)
            oldgynaecologyEntity = ctx.isUpdate() ? ctx.getGynaecologyEntity().clone() : null;


        // Build visit
        if (req.getVisitHeaderReq() != null) {
            visit = buildVisitHeaderEntity(req.getVisitHeaderReq(), ctx);
            visit = visitHistoryRepo.save(visit);
        }

        // Save prescriptions
        List<MedicalHistoryData> medicalHistoryDataList = buildMedicalHistoryEntities(req.getMedicalHistoryDataList(), visit, ctx);

        // Save investigations
        List<DiagnosisEntity> diagnosisEntityList = buildDiagnosisEntities(req.getDiagnosisReqList(), visit, ctx);

        diagnosisFollowUpEntityList = buildDiagnosisFollowUpEntities(req.getDiagnosisFollowUpReqList(), visit, ctx);

        if (req.getExaminationReq() != null) {
            examination = buildExaminationEntity(req.getExaminationReq(), ctx, visit.getVisitType());
            examination = examinationRepository.save(examination);
        }

        if (req.getGynaecologyReq() != null) {
            gynecology = buildGynaecologyEntity(req.getGynaecologyReq(), ctx);
            gynecology = gynaecologyRepository.save(gynecology);
        }

        // Save prescriptions
        List<PrescriptionDetailsEntity> presList = buildPrescriptionEntities(req.getPrescriptionReqList(), visit, ctx);

        // Save investigations
        List<InvestigationHistoryEntity> invList = buildInvestigationEntities(req.getInvestigationReqList(), visit, ctx);


        /// After preparing the AuditTrail , Saving the data in DB.
        /// Because fetching the old record from the DB after saving to prepare AuditTrail will result the same data as new
        if (medicalHistoryDataList != null)
            medicalHistoryDataList = medicalHistoryDataRepository.saveAll(medicalHistoryDataList);
        if (diagnosisEntityList != null)
            diagnosisEntityList = diagnosisRepository.saveAll(diagnosisEntityList);
        if (presList != null)
            presList = prescriptionDetailsRepository.saveAll(presList);

        if (invList != null)
            invList = investigationHistoryRepository.saveAll(invList);

        if (diagnosisFollowUpEntityList != null) {
            diagnosisFollowUpReposistory.saveAll(diagnosisFollowUpEntityList);

         List<DiagnosisEntity>  updatedDiagnosisEntityList = applyDiagnosisFinalStatusFromFollowUps (
                    diagnosisFollowUpEntityList,
                    visit,
                    actor);

         if(updatedDiagnosisEntityList !=null && updatedDiagnosisEntityList.size() >0)
            diagnosisRepository.saveAll(updatedDiagnosisEntityList);
        }


        // Audit
        if (ctx.isUpdate()) {
            if (visit != null && oldVisitEntity != null)
                auditHelperService.auditUpdates(visit, oldVisitEntity, actor);

            if (oldgynaecologyEntity != null && gynecology != null)
                auditHelperService.auditUpdates(gynecology, oldgynaecologyEntity, actor);

            if (oldExaminationEntity != null && examination != null)
                auditHelperService.auditUpdates(examination, oldExaminationEntity, actor);


            for (MedicalHistoryData medicalHistoryData : medicalHistoryDataList) {
                MedicalHistoryData old = ctx.getExistingMedicalHistoryMap().get(medicalHistoryData.getMedicalHistoryDataId());

//                MedicalHistoryData oldMedicalHistoryDataEntity = medicalHistoryDataRepository.findByMedicalHistoryDataId(medicalHistoryData.getMedicalHistoryDataId());
                if(old != null)
                auditHelperService.auditUpdates(medicalHistoryData, old, actor);
            }


            for (DiagnosisFollowupEntity diagnosisFollowupEntity : diagnosisFollowUpEntityList) {
//                DiagnosisFollowupEntity oldDiagnosisFollowUpEntity = diagnosisFollowUpReposistory.findByDiagnosisFollowupId(diagnosisFollowupEntity.getDiagnosisFollowupId());
                if (ctx.getExistingDiagmosisFollwoUpList() != null) {
                    DiagnosisFollowupEntity old = ctx.getExistingDiagmosisFollwoUpList().get(diagnosisFollowupEntity.getDiagnosisFollowupId());
                    if(old != null)
                    auditHelperService.auditUpdates(diagnosisFollowupEntity, old, actor);
                }
            }


            if (diagnosisEntityList != null && diagnosisEntityList.size() > 0) {
                for (DiagnosisEntity diagnosisEntity : diagnosisEntityList) {
                    DiagnosisEntity old = ctx.getExistingDiagnosisMap().get(diagnosisEntity.getVisitDiagnosisId());
//                    DiagnosisEntity oldDiagnosisDetailsEntity = diagnosisRepository.findByVisitDiagnosisId(diagnosisEntity.getVisitDiagnosisId());
                    if(old != null)
                    auditHelperService.auditUpdates(diagnosisEntity, old, actor);
                }
            } /*else {
                // 🔥 User cleared all
                if (invList.isEmpty()) {
                    invRepo.clearInvestigationFields(
                            visit.getVisitId()
                    );
                }
            }*/


            for (PrescriptionDetailsEntity prescriptionDetailsEntity : presList) {
//                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = prescriptionDetailsRepository.findByPresscriptionId(prescriptionDetailsEntity.getPresscriptionId());
                PrescriptionDetailsEntity old = ctx.getExistingPrescriptionList().get(prescriptionDetailsEntity.getPresscriptionId());

                //                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = ctx.isUpdate() ? ctx.getPrescriptionDetailsEntity().clone() : null;
                if(old != null)
                auditHelperService.auditUpdates(prescriptionDetailsEntity, old, actor);
            }

            if (invList != null && invList.size() > 0) {
                for (InvestigationHistoryEntity investigationDetailsEntity : invList) {
//                    InvestigationHistoryEntity oldPrescriptionDetailsEntity = investigationHistoryRepository.findByInvestigationId(investigationDetailsEntity.getInvestigationId());
//                InvestigationHistoryEntity oldPrescriptionDetailsEntity = ctx.isUpdate() ? ctx.getInvestigationHistoryEntity().clone() : null;
                    InvestigationHistoryEntity old = ctx.getExistingInvestigationList().get(investigationDetailsEntity.getInvestigationId());
                    if(old != null)
                    auditHelperService.auditUpdates(investigationDetailsEntity, old, actor);
                }
            } else {
                // 🔥 User cleared all
                if (invList.isEmpty()) {
                    investigationHistoryRepository.clearInvestigationFields(
                            visit.getVisitId()
                    );
                }
            }


        }
       /* /// After preparing the AuditTrail , Saving the data in DB.
        /// Because fetching the old record from the DB after saving to prepare AuditTrail will result the same data as new
        medicalHistoryDataRepository.saveAll(medicalHistoryDataList);
        diagnosisRepository.saveAll(diagnosisEntityList);
        prescriptionDetailsRepository.saveAll(presList);
        investigationHistoryRepository.saveAll(invList);
        if(ctx.isUpdate())
        diagnosisFollowUpReposistory.saveAll(diagnosisFollowUpEntityList);*/

        CompleteGynaecologyVisitDetails completeVisitDetailsDTO = new CompleteGynaecologyVisitDetails();
        completeVisitDetailsDTO.setVisitHeaderEntity(visit);
        completeVisitDetailsDTO.setGynaecologyEntity(gynecology);
        completeVisitDetailsDTO.setMedicalHistoryDataList(medicalHistoryDataList);
        completeVisitDetailsDTO.setExaminationEntity(examination);
        completeVisitDetailsDTO.setDiagnosisEntityList(diagnosisEntityList);

       // if (ctx.isUpdate())
            completeVisitDetailsDTO.setDiagnosisFollowupEntityList(diagnosisFollowUpEntityList);

        completeVisitDetailsDTO.setInvestigationHistoryEntity(invList);
        completeVisitDetailsDTO.setPrescriptionDetailsEntities(presList);

        return ResEither.value(completeVisitDetailsDTO);
    }

    private List<DiagnosisEntity> buildDiagnosisEntities(
            List<DiagnosisReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Long, DiagnosisEntity> existingMap =
                ctx.getExistingDiagnosisMap();

        return list.stream().map(req -> {

//            DiagnosisEntity diagnosisEntity = new DiagnosisEntity();

            DiagnosisEntity diagnosisEntity;

            if (ctx.isUpdate() && existingMap != null) {
                diagnosisEntity = existingMap.get(req.getVisitDiagnosisId());
            } else {
                diagnosisEntity = null;
            }


            if (diagnosisEntity == null) {

                diagnosisEntity = new DiagnosisEntity();

                diagnosisEntity.setVisitId(visit.getVisitId());
                diagnosisEntity.setVisitType(visit.getVisitType());
                diagnosisEntity.setPatientId(req.getPatientId());
                diagnosisEntity.setDiagId(req.getDiagId());
                diagnosisEntity.setDiagnosisName(req.getDiagnosisName());
                diagnosisEntity.setIcdCode(req.getIcdCode());
                diagnosisEntity.setDiagnosisInitialStatus(req.getDiagnosisInitialStatus());
                diagnosisEntity.setCreatedBy(actor.getId());
                diagnosisEntity.setDiagnosisTreatment(req.getDiagnosisTreatment());
                diagnosisEntity.setNotes(req.getNotes());
            }
            /*if (req.getDiagnosisFinalStatus().equalsIgnoreCase("Resolved") || req.getDiagnosisFinalStatus().equalsIgnoreCase("Ruled-Out")) {
                diagnosisEntity.setDiagnosisFinalVisitId(req.getDiagnosisFinalVisitId());
                diagnosisEntity.setDiagnosisFinalStatus(req.getDiagnosisFinalStatus());
                diagnosisEntity.setDiagnosisResolvedDate(req.getDiagnosisResolvedDate());
            }*/
            diagnosisEntity.setUpdatedBy(actor.getId());


            return diagnosisEntity;
        }).toList();
    }


    private List<MedicalHistoryData> buildMedicalHistoryEntities(
            List<MedicalHistoryDataCreateReq> list,
            VisitHeaderEntity visit,
            GynaecologyVisitUpsertContext ctx) {

        if (list == null || list.isEmpty()) {
            return List.of();
        }

        CurrentStaff actor = ctx.getActor();
        Map<Integer, MedicalHistoryData> existingMap =
                ctx.getExistingMedicalHistoryMap();

        return list.stream().map(req -> {

            MedicalHistoryData p;

            if (ctx.isUpdate() && existingMap != null) {
                p = existingMap.get(req.getMedicalHistoryMasterId());
            } else {
                p = null;
            }

            if (p == null) {
                // NEW ROW
                p = new MedicalHistoryData();

                p.setPatientId(visit.getPatientId());
                p.setVisitId(visit.getVisitId());
                p.setVisitType(visit.getVisitType());
                p.setFacilityId(visit.getFacilityId());
                p.setPregnancyNo(getPregnacyNumber(visit.getPatientId()));
                p.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
                p.setName(req.getName());
                p.setCategory(req.getCategory());
                p.setCreatedBy(actor.getId());
            }

            // UPDATE (common fields)
            p.setMeddSelectedOption(req.getMeddSelectedOption());
            p.setMeddSince(req.getMeddSince());
            p.setMeddNotes(req.getMeddNotes());
            p.setMeddIsRisk(req.getMeddIsRisk());
            p.setMeddPlanOfManagement(req.getMeddPlanOfManagement());
            p.setMeddComments(req.getMeddComments());
            p.setUpdatedBy(actor.getId());
            ;

            return p;
        }).toList();
    }


    private List<MedicalHistoryData> buildMedicalHistoryEntitiesOld(
            List<MedicalHistoryDataCreateReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        return list.stream().map(req -> {
//            MedicalHistoryData p = new MedicalHistoryData();

            MedicalHistoryData p = ctx.isUpdate()
                    ? ctx.getMedicalHistoryData()
                    : new MedicalHistoryData();

            CurrentStaff actor = ctx.getActor();

            if (!ctx.isUpdate()) {
                p.setPatientId(req.getPatientId());
                p.setVisitId(req.getVisitId());
                p.setVisitType(req.getVisitType());
                Integer pregNo = getPregnacyNumber(req.getPatientId());
                p.setPregnancyNo(pregNo);
                p.setFacilityId(req.getFacilityId());
                p.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
                p.setName(req.getName());
                p.setCategory(req.getCategory());
                p.setCreatedBy(actor.getId());
            }


            p.setMeddSelectedOption(req.getMeddSelectedOption());
            p.setMeddSince(req.getMeddSince());
            p.setMeddNotes(req.getMeddNotes());
            p.setMeddIsRisk(req.getMeddIsRisk());
            p.setMeddPlanOfManagement(req.getMeddPlanOfManagement());
            p.setMeddComments(req.getMeddComments());

            p.setUpdatedBy(actor.getId());
            ;
            return p;
        }).toList();
    }


    private VisitHeaderEntity buildVisitHeaderEntity(VisitHeaderReq req, GynaecologyVisitUpsertContext ctx) {

        VisitHeaderEntity entity = ctx.isUpdate()
                ? ctx.getExistingVisitHeader()
                : new VisitHeaderEntity();

        CurrentStaff actor = ctx.getActor();

        if (!ctx.isUpdate()) {
            entity.setBranchId(actor.getBranchId());
            entity.setFacilityId(actor.getFacilityId());
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setParentVisitId(req.getParentVisitId());
            entity.setAppointmentId(req.getAppointmentId());
            entity.setVisitDate(LocalDate.now());
            entity.setVisitTime(req.getVisitTime());
            entity.setConsultationMode(req.getConsultationMode());
            entity.setPatientId(req.getPatientId());
            entity.setVisitCategory(req.getVisitCategory());
            entity.setVisitType(req.getVisitType());

            entity.setSeenBy(req.getSeenBy());
        }


        entity.setFollowUpDate(req.getFollowUpDate());
        entity.setDoctorPrivateNotes(req.getDoctorPrivateNotes());
        entity.setFollowUpMode(req.getFollowUpMode());
        entity.setFollowUpInstruction(req.getFollowUpInstructions());
        entity.setAdvice(req.getAdvice());
        entity.setDoctorPrivateNotes(req.getDoctorPrivateNotes());
        entity.setFollowUpMode(req.getFollowUpMode());
        entity.setFollowUpInstruction(req.getFollowUpInstructions());


        return entity;
    }


    private Integer getPregnacyNumber(@NotNull String patientId) {
        Integer pregnancyNo = currentPregnancyRepo.findPatientCurrentPregId(patientId);

        return pregnancyNo;

    }

    @Transactional
    public Integer generateVisitId(CurrentActor actor, @NotNull String patientId) {
        // TODO: Add logic to generate visit ID based on your requirements
        Integer visitNo = visitHistoryRepo.lockAndGetMaxVisitId(patientId);

        if (visitNo == null)
            return 1;
        return visitNo + 1;
    }


    private String getPatientStatus(@NotNull String patientId, Long pregNo) {

        if (pregNo > 0) {

        }
        return "";
    }


    private HttpError performUniquenessValidation(GynaecologyVisitUpsertReq req, GynaecologyVisitUpsertContext ctx) {
        // Check for uniqueness
        if (!ctx.isUpdate()) {
            boolean existsByPatientIdAndVisitId = false;

            existsByPatientIdAndVisitId = visitHistoryRepo.existsByPatientIdAndVisitId(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId());
            if (existsByPatientIdAndVisitId)
                return HttpError.conflict(ms.get(MVisitHistory.upsert_visitid_conflict_details));
        }

        return null;
    }


    private ExaminationEntity buildExaminationEntity(ExaminationReq req, GynaecologyVisitUpsertContext ctx, String visitType) {

        ExaminationEntity entity = ctx.isUpdate()
                ? ctx.getExaminationEntity()
                : new ExaminationEntity();

        if (entity == null)
            entity = new ExaminationEntity();

        CurrentStaff actor = ctx.getActor();

        if (ctx.getExaminationEntity() == null) {
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setPatientId(req.getPatientId());
            entity.setVisitType(visitType);
        }
        entity.setPallor(req.getPallor());
        entity.setExamWeight(req.getWeight());
        entity.setExamHeight(req.getHeight());
        entity.setBreats(req.getBreasts());
        entity.setExamBmi(req.getBmi());
        entity.setExamBpDiastolic(req.getBpDiastolic());
        entity.setExamBpSystolic(req.getBpSystolic());
        entity.setExamPulse(req.getPulse());
        entity.setThyroid(req.getTyroid());
        entity.setCvs(req.getCvs());
        entity.setRespiratorySystem(req.getRespiratorySystem());
        entity.setPerAbdomen(req.getPerAbdomen());

        entity.setVaginaVulva(req.getVaginaVulva());
        entity.setCervix(req.getCervix());
        entity.setUterus(req.getUterus());
        entity.setAdnexa(req.getAdnexa());


        return entity;
    }

    private GynaecologyEntity buildGynaecologyEntity(GynaecologyReq req, GynaecologyVisitUpsertContext ctx) {

        GynaecologyEntity entity = ctx.isUpdate()
                ? ctx.getGynaecologyEntity()
                : new GynaecologyEntity();

        if (entity == null)
            entity = new GynaecologyEntity();

        CurrentStaff actor = ctx.getActor();

        if (ctx.getGynaecologyEntity() == null) {
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setPatientId(req.getPatientId());

        }

        entity.setPresentComplaints(req.getPresentComplaints());
        entity.setMenarche(req.getMenarche());
        entity.setMicturition(req.getMicturition());
        entity.setMicturitionComments(req.getMicturitionComments());
        entity.setMenstrualStatus(req.getMenstrualStatus());
        entity.setMenopauseAttainedYear(req.getMenopauseAttainedYear());
        entity.setInterMenstrualSpotting(req.getInterMenstrualSpotting());
        entity.setMenstrualPattern(req.getMenstrualPattern());
        entity.setCervicalScreeningDone(req.getCervicalScreeningDone());

        entity.setCervicalScreeningDate(req.getCervicalScreeningDate());
        entity.setCervicalScreeningResult(req.getCervicalScreeningResult());
        entity.setCervicalScreeningType(req.getCervicalScreeningType());
        entity.setLmp(req.getLmp());
        entity.setContraception(req.getContraception());
        entity.setFlow(req.getFlow());
        entity.setCycleLength(req.getCycleLength());

        entity.setBleedingDuration(req.getBleedingDuration());
        entity.setPainDuration(req.getPainDuration());
        entity.setPainWithPeriods(req.getPainWithPeriods());
        entity.setLmp(req.getLmp());
        entity.setInterMenstrualSpotting(req.getInterMenstrualSpotting());
        entity.setPostcoitalBleeding(req.getPostcoitalBleeding());
        entity.setBowels(req.getBowels());

        entity.setBowelsComments(req.getBowelsComments());
        entity.setWeightChangeComments(req.getWeightChangeComments());
        entity.setWeightChanges(req.getWeightChanges());
        entity.setPara(req.getPara());


        return entity;
    }


    private List<DiagnosisFollowupEntity> buildDiagnosisFollowUpEntities(
            List<DiagnosisFollowUpReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Integer, DiagnosisFollowupEntity> existingMap =
                ctx.getExistingDiagmosisFollwoUpList();

        return list.stream().map(req -> {

//            DiagnosisFollowupEntity diagnosisFollowupEntity = new DiagnosisFollowupEntity();

            DiagnosisFollowupEntity diagnosisFollowupEntity;
            if (ctx.isUpdate() && existingMap != null) {
                diagnosisFollowupEntity = existingMap.get(req.getDiagnosisFollowupId());
            } else {
                diagnosisFollowupEntity = null;
            }

            if (diagnosisFollowupEntity == null) {

                diagnosisFollowupEntity = new DiagnosisFollowupEntity();
                diagnosisFollowupEntity.setVisitDiagnosisId(req.getVisitDiagnosisId());
                diagnosisFollowupEntity.setVisitId(visit.getVisitId());
                diagnosisFollowupEntity.setPatientId(req.getPatientId());
                diagnosisFollowupEntity.setCreatedBy(actor.getId());

            }
            diagnosisFollowupEntity.setDiagnosisStatus(req.getDiagnosisStatus());
            diagnosisFollowupEntity.setInitialOrigin(req.getInitialOrigin());
            diagnosisFollowupEntity.setDiagnosisStatus(req.getDiagnosisStatus());
            diagnosisFollowupEntity.setTreatment(req.getTreatment());
            diagnosisFollowupEntity.setNotes(req.getNotes());
            diagnosisFollowupEntity.setUpdatedBy(actor.getId());
            ;

            return diagnosisFollowupEntity;
        }).toList();
    }


    private List<PrescriptionDetailsEntity> buildPrescriptionEntities(
            List<PrescriptionReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {
        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Integer, PrescriptionDetailsEntity> existingMap =
                ctx.getExistingPrescriptionList();

        return list.stream().map(req -> {

//            PrescriptionDetailsEntity p = new PrescriptionDetailsEntity();


            PrescriptionDetailsEntity p;

            if (ctx.isUpdate() && existingMap != null) {
                p = existingMap.get(req.getId());
            } else {
                p = null;
            }

            if (p == null) {
                p = new PrescriptionDetailsEntity();
                p.setVisitId(visit.getVisitId());
                p.setVisitType(visit.getVisitType());
                p.setPatientId(visit.getPatientId());
                p.setBranchId(visit.getBranchId());
                p.setCreatedBy(actor.getId());
            }

            p.setDoctorId(visit.getSeenBy());
            p.setMedName(req.getMedName());
            p.setIsCurrentMedication(req.getIsCurrentMedication());
            p.setDose(req.getDose());
            p.setFrequency(req.getFrequency());
            p.setDuration(req.getDuration());
            p.setInstructions(req.getInstructions());
            p.setMeanTime(req.getMealTime());
            p.setUrl(req.getUrl());
            p.setUpdatedBy(actor.getId());
            ;
            /// To update the Existing Records, I should be saved to the Entity from the Request.
            /// If ID is not found its considered as new Record
           /* if (req.getId()!=null) {
                p.setPresscriptionId(req.getId());
            }*/
            return p;
        }).toList();
    }

    private List<InvestigationHistoryEntity> buildInvestigationEntities(
            List<InvestigationReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        CurrentStaff actor = ctx.getActor();
        Map<Integer, InvestigationHistoryEntity> existingMap =
                ctx.getExistingInvestigationList();

        return list.stream().map(req -> {

//            InvestigationHistoryEntity inv = new InvestigationHistoryEntity();

            InvestigationHistoryEntity inv;

            if (ctx.isUpdate() && existingMap != null) {
                inv = existingMap.get(req.getId());
            } else {
                inv = null;
            }

            if (inv == null) {
                inv = new InvestigationHistoryEntity();
                inv.setVisitId(visit.getVisitId());
                inv.setPatientId(visit.getPatientId());
                inv.setBranchId(visit.getBranchId());
                inv.setCreatedBy(actor.getId());
            }

            inv.setDoctorId(visit.getSeenBy());
            inv.setTest(req.getTest());
            inv.setScans(req.getScans());
            inv.setPrescribedAt(req.getPrescribedAt());
            inv.setDoctorPresUrl(req.getDoctorPresUrl());
            inv.setUpdatedBy(actor.getId());
            ;
            ///  To update the Existing Records, I should be saved to the Entity from the Request.
            /// If ID is not found its considered as new Record
            /*if (req.getId()!=null) {
                inv.setInvestigationId(req.getId());
            }*/
            return inv;
        }).toList();
    }


    private List<DiagnosisEntity> applyDiagnosisFinalStatusFromFollowUps(
            List<DiagnosisFollowupEntity> followUps,
            VisitHeaderEntity visit, CurrentActor actor) {

        if (followUps == null || followUps.isEmpty()) return null;

        /*Set<Long> visitDiagnosisIds = followUps.stream()
                .filter(f -> "Resolved".equalsIgnoreCase(f.getDiagnosisStatus())  || "Ruled-Out".equalsIgnoreCase(f.getDiagnosisStatus()))
                .map(DiagnosisFollowupEntity::getVisitDiagnosisId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());*/

        Map<Long, String> finalStatusByDiagnosisId =
                followUps.stream()
                        .filter(f ->
                                "Resolved".equalsIgnoreCase(f.getDiagnosisStatus()) ||
                                        "Ruled-Out".equalsIgnoreCase(f.getDiagnosisStatus())
                        )
                        .filter(f -> f.getVisitDiagnosisId() != null)
                        .collect(Collectors.toMap(
                                DiagnosisFollowupEntity::getVisitDiagnosisId,
                                DiagnosisFollowupEntity::getDiagnosisStatus,
                                (existing, replacement) -> existing // handle duplicates
                        ));

        if (finalStatusByDiagnosisId.isEmpty()) return null;

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findByPatientIdAndVisitDiagnosisIdIn(visit.getPatientId(),finalStatusByDiagnosisId.keySet());

        if (diagnoses.isEmpty()) return null;

        for (DiagnosisEntity diagnosis : diagnoses) {

            // Prevent accidental revert
            if ("Resolved".equalsIgnoreCase(diagnosis.getDiagnosisFinalStatus()) || "Ruled-Out".equalsIgnoreCase(diagnosis.getDiagnosisFinalStatus())){
                continue;
            }

            String finalStatus =
                    finalStatusByDiagnosisId.get(diagnosis.getVisitDiagnosisId());

            if (finalStatus == null) continue;

            diagnosis.setDiagnosisFinalStatus(finalStatus);
            diagnosis.setDiagnosisResolvedDate(LocalDate.now());
            diagnosis.setDiagnosisFinalVisitId(visit.getVisitId());
            diagnosis.setUpdatedBy(actor.getId());
        }

//        Map<Integer, DiagnosisEntity> diagnosisMap = req.getDiagnosisReqList();
//        if (diagnosisMap == null || diagnosisMap.isEmpty()) return;

       /* for (DiagnosisFollowupEntity followUp : followUps) {

            if (!"Resolved".equalsIgnoreCase(followUp.getDiagnosisStatus())) {
                continue;
            }

            DiagnosisEntity diagnosis =
                    diagnosisMap.get(followUp.getVisitDiagnosisId());

            if (diagnosis == null) continue;

            // 🔥 Backend-controlled final status update
            diagnosis.setDiagnosisFinalStatus("Resolved");
            diagnosis.setDiagnosisResolvedDate(LocalDate.now());
            diagnosis.setDiagnosisFinalVisitId(visit.getVisitId());
            diagnosis.setUpdatedBy(ctx.getActor().getId());
        }*/
        return diagnoses;
    }


}
