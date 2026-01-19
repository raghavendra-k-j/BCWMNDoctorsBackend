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
import java.util.ArrayList;
import java.util.List;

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
            staffAccessService.checkPermission(actor, Permissions.VISIT_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.VISIT_CREATE);
        }

        // If updating, fetch existing visit
        if (ctx.isUpdate()) {
            VisitHeaderEntity existing = visitHistoryHelperService.findActiveByIdInScopeOrThrow(
                    actor, req.getVisitHeaderReq().getVisitHeaderId()
            );
            ctx.setExistingVisitHeader(existing);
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

    @Transactional
    private ResEither<HttpError, CompleteGynaecologyVisitDetails> doUpsert(
            CurrentStaff actor,
            GynaecologyVisitUpsertReq req,
            GynaecologyVisitUpsertContext ctx) {

        List<DiagnosisFollowupEntity> diagnosisFollowUpEntityList = new ArrayList<>();

        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }


        // Clone old
        VisitHeaderEntity oldVisitEntity = ctx.isUpdate() ? ctx.getExistingVisitHeader().clone() : null;

        // Build visit
        VisitHeaderEntity visit = buildVisitHeaderEntity(req.getVisitHeaderReq(), ctx);
        visit = visitHistoryRepo.save(visit);

        // Save prescriptions
        List<MedicalHistoryData> medicalHistoryDataList = buildMedicalHistoryEntities(req.getMedicalHistoryDataList(), visit,ctx);

        // Save investigations
        List<DiagnosisEntity> diagnosisEntityList = buildDiagnosisEntities(req.getDiagnosisReqList(), visit,ctx);

        if(ctx.isUpdate()) {
             diagnosisFollowUpEntityList = buildDiagnosisFollowUpEntities(req.getDiagnosisFollowUpReqList(), visit);
        }
        ExaminationEntity examination = buildExaminationEntity(req.getExaminationReq(), ctx,visit.getVisitType());
        examination = examinationRepository.save(examination);

        GynaecologyEntity gynecology = buildGynaecologyEntity(req.getGynaecologyReq(), ctx);
        gynecology = gynaecologyRepository.save(gynecology);

        // Save prescriptions
        List<PrescriptionDetailsEntity> presList = buildPrescriptionEntities(req.getPrescriptionReqList(), visit);

        // Save investigations
        List<InvestigationHistoryEntity> invList = buildInvestigationEntities(req.getInvestigationReqList(), visit);


        // Audit
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(visit, oldVisitEntity, actor);

            for (MedicalHistoryData medicalHistoryData : medicalHistoryDataList) {
                MedicalHistoryData oldMedicalHistoryDataEntity = medicalHistoryDataRepository.findByMedicalHistoryDataId(medicalHistoryData.getMedicalHistoryDataId());
                auditHelperService.auditUpdates(medicalHistoryData, oldMedicalHistoryDataEntity, actor);
            }


            for (DiagnosisFollowupEntity diagnosisFollowupEntity : diagnosisFollowUpEntityList) {
                DiagnosisFollowupEntity oldDiagnosisFollowUpEntity = diagnosisFollowUpReposistory.findByDiagnosisFollowupId(diagnosisFollowupEntity.getDiagnosisFollowupId());
                auditHelperService.auditUpdates(diagnosisFollowupEntity, oldDiagnosisFollowUpEntity, actor);
            }


            if (diagnosisEntityList != null && diagnosisEntityList.size() > 0) {
                for (DiagnosisEntity diagnosisEntity : diagnosisEntityList) {
                    DiagnosisEntity oldDiagnosisDetailsEntity = diagnosisRepository.findByVisitDiagnosisId(diagnosisEntity.getVisitDiagnosisId());
                    auditHelperService.auditUpdates(diagnosisEntity, oldDiagnosisDetailsEntity, actor);
                }
            } /*else {
                // 🔥 User cleared all
                if (invList.isEmpty()) {
                    invRepo.clearInvestigationFields(
                            visit.getVisitId()
                    );
                }
            }*/


            for(PrescriptionDetailsEntity prescriptionDetailsEntity : presList) {
                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = prescriptionDetailsRepository.findByPresscriptionId(prescriptionDetailsEntity.getPresscriptionId());
//                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = ctx.isUpdate() ? ctx.getPrescriptionDetailsEntity().clone() : null;
                auditHelperService.auditUpdates(prescriptionDetailsEntity, oldPrescriptionDetailsEntity, actor);
            }

            if(invList!= null && invList.size()>0) {
                for (InvestigationHistoryEntity investigationDetailsEntity : invList) {
                    InvestigationHistoryEntity oldPrescriptionDetailsEntity = investigationHistoryRepository.findByInvestigationId(investigationDetailsEntity.getInvestigationId());
//                InvestigationHistoryEntity oldPrescriptionDetailsEntity = ctx.isUpdate() ? ctx.getInvestigationHistoryEntity().clone() : null;
                    auditHelperService.auditUpdates(investigationDetailsEntity, oldPrescriptionDetailsEntity, actor);
                }
            }else {
                // 🔥 User cleared all
                if (invList.isEmpty()) {
                    investigationHistoryRepository.clearInvestigationFields(
                            visit.getVisitId()
                    );
                }
            }



        }
        /// After preparing the AuditTrail , Saving the data in DB.
        /// Because fetching the old record from the DB after saving to prepare AuditTrail will result the same data as new
        medicalHistoryDataRepository.saveAll(medicalHistoryDataList);
        diagnosisRepository.saveAll(diagnosisEntityList);
        prescriptionDetailsRepository.saveAll(presList);
        investigationHistoryRepository.saveAll(invList);
        if(ctx.isUpdate())
        diagnosisFollowUpReposistory.saveAll(diagnosisFollowUpEntityList);

        CompleteGynaecologyVisitDetails completeVisitDetailsDTO = new CompleteGynaecologyVisitDetails();
        completeVisitDetailsDTO.setVisitHeaderEntity(visit);
        completeVisitDetailsDTO.setGynaecologyEntity(gynecology);
        completeVisitDetailsDTO.setMedicalHistoryDataList(medicalHistoryDataList);
        completeVisitDetailsDTO.setExaminationEntity(examination);
        completeVisitDetailsDTO.setDiagnosisEntityList(diagnosisEntityList);

        if(ctx.isUpdate())
        completeVisitDetailsDTO.setDiagnosisFollowupEntityList(diagnosisFollowUpEntityList);

        completeVisitDetailsDTO.setInvestigationHistoryEntity(invList);
        completeVisitDetailsDTO.setPrescriptionDetailsEntities(presList);

        return ResEither.value(completeVisitDetailsDTO);
    }

    private List<DiagnosisEntity> buildDiagnosisEntities(
            List<DiagnosisReq> list,
            VisitHeaderEntity visit,GynaecologyVisitUpsertContext ctx) {

        if (list == null) return List.of();

        return list.stream().map(req -> {
            DiagnosisEntity diagnosisEntity = new DiagnosisEntity();
            if(!ctx.isUpdate()) {
                diagnosisEntity.setVisitId(visit.getVisitId());
                diagnosisEntity.setVisitType(visit.getVisitType());
                diagnosisEntity.setPatientId(req.getPatientId());
                diagnosisEntity.setIcdCode(req.getIcdCode());
                diagnosisEntity.setDiagnosisInitialStatus(req.getDiagnosisInitialStatus());
                diagnosisEntity.setCreatedBy(visit.getCreatedBy());
                diagnosisEntity.setDiagnosisTreatment(req.getDiagnosisTreatment());
                diagnosisEntity.setNotes(req.getNotes());
            }
            diagnosisEntity.setDiagnosisFinalVisitId(req.getDiagnosisFinalVisitId());
            diagnosisEntity.setDiagnosisFinalStatus(req.getDiagnosisFinalStatus());
            diagnosisEntity.setDiagnosisResolvedDate(req.getDiagnosisResolvedDate());
            diagnosisEntity.setUpdatedBy(visit.getUpdatedBy());

            return diagnosisEntity;
        }).toList();
    }


    private List<MedicalHistoryData> buildMedicalHistoryEntities(
            List<MedicalHistoryDataCreateReq> list,
            VisitHeaderEntity visit, GynaecologyVisitUpsertContext ctx) {
        if (list == null) return List.of();

        return list.stream().map(req -> {
            MedicalHistoryData p = new MedicalHistoryData();

            if(!ctx.isUpdate()){
                p.setPatientId(req.getPatientId());
                p.setVisitId(req.getVisitId());
                p.setVisitType(req.getVisitType());
                Integer pregNo = getPregnacyNumber(req.getPatientId());
                p.setPregnancyNo(pregNo);
                p.setFacilityId(req.getFacilityId());
                p.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
                p.setName(req.getName());
                p.setCategory(req.getCategory());
                p.setCreatedBy(visit.getCreatedBy());
            }


            p.setMeddSelectedOption(req.getMeddSelectedOption());
            p.setMeddSince(req.getMeddSince());
            p.setMeddNotes(req.getMeddNotes());
            p.setMeddIsRisk(req.getMeddIsRisk());
            p.setMeddPlanOfManagement(req.getMeddPlanOfManagement());
            p.setMeddComments(req.getMeddComments());

            p.setUpdatedBy(visit.getUpdatedBy());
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
        entity.setAdvice(req.getAdvice());


        return entity;
    }


    private Integer getPregnacyNumber(@NotNull Long patientId) {
        Integer pregnancyNo = currentPregnancyRepo.findPatientCurrentPregId(patientId);

        return pregnancyNo;

    }

    @Transactional
    public Integer generateVisitId(CurrentActor actor, @NotNull Long patientId) {
        // TODO: Add logic to generate visit ID based on your requirements
        Integer visitNo = visitHistoryRepo.lockAndGetMaxVisitId(patientId);

        if (visitNo == null)
            return 1;
        return visitNo + 1;
    }


    private String getPatientStatus(@NotNull Long patientId, Long pregNo) {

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


    private ExaminationEntity buildExaminationEntity(ExaminationReq req, GynaecologyVisitUpsertContext ctx,String visitType) {

        ExaminationEntity entity = ctx.isUpdate()
                ? ctx.getExaminationEntity()
                : new ExaminationEntity();

        CurrentStaff actor = ctx.getActor();

        if (!ctx.isUpdate()) {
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

        CurrentStaff actor = ctx.getActor();

        if (!ctx.isUpdate()) {
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setPatientId(req.getPatientId());

        }

        entity.setPresentComplaints(req.getPresentComplaints());
        entity.setMenarche(req.getMenarche());
        entity.setMicturition(req.getMicturition());
        entity.setMicturitionComments(req.getMicturitionComments());
        entity.setMenstrualStatus(req.getMenstrualStatus());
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
            VisitHeaderEntity visit) {

        if (list == null) return List.of();

        return list.stream().map(req -> {
            DiagnosisFollowupEntity diagnosisFollowupEntity = new DiagnosisFollowupEntity();
            diagnosisFollowupEntity.setVisitId(visit.getVisitId());
            diagnosisFollowupEntity.setPatientId(req.getPatientId());
            diagnosisFollowupEntity.setDiagnosisStatus(req.getDiagnosisStatus());

            diagnosisFollowupEntity.setInitialOrigin(req.getInitialOrigin());
            diagnosisFollowupEntity.setDiagnosisStatus(req.getDiagnosisStatus());
            diagnosisFollowupEntity.setTreatment(req.getTreatment());
            diagnosisFollowupEntity.setNotes(req.getNotes());

            diagnosisFollowupEntity.setCreatedBy(visit.getCreatedBy());
            diagnosisFollowupEntity.setUpdatedBy(visit.getUpdatedBy());
            return diagnosisFollowupEntity;
        }).toList();
    }


    private List<PrescriptionDetailsEntity> buildPrescriptionEntities(
            List<PrescriptionReq> list,
            VisitHeaderEntity visit) {
        if (list == null) return List.of();

        return list.stream().map(req -> {
            PrescriptionDetailsEntity p = new PrescriptionDetailsEntity();
            p.setVisitId(visit.getVisitId());
            p.setVisitType(visit.getVisitType());
            p.setPatientId(visit.getPatientId());
            p.setDoctorId(visit.getSeenBy());
            p.setBranchId(visit.getBranchId());

            p.setMedName(req.getMedName());
            p.setDose(req.getDose());
            p.setFrequency(req.getFrequency());
            p.setDuration(req.getDuration());
            p.setInstructions(req.getInstructions());
            p.setMeanTime(req.getMealTime());
            p.setUrl(req.getUrl());

            p.setCreatedBy(visit.getCreatedBy());
            p.setUpdatedBy(visit.getUpdatedBy());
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
            VisitHeaderEntity visit
    ) {

        if (list == null) return List.of();

        return list.stream().map(req -> {
            InvestigationHistoryEntity inv = new InvestigationHistoryEntity();
            inv.setVisitId(visit.getVisitId());
            inv.setPatientId(visit.getPatientId());
            inv.setDoctorId(visit.getSeenBy());
            inv.setBranchId(visit.getBranchId());

            inv.setTest(req.getTest());
            inv.setScans(req.getScans());
            inv.setPrescribedAt(req.getPrescribedAt());
            inv.setDoctorPresUrl(req.getDoctorPresUrl());

            inv.setCreatedBy(visit.getCreatedBy());
            inv.setUpdatedBy(visit.getUpdatedBy());
            ///  To update the Existing Records, I should be saved to the Entity from the Request.
            /// If ID is not found its considered as new Record
            /*if (req.getId()!=null) {
                inv.setInvestigationId(req.getId());
            }*/
            return inv;
        }).toList();
    }

}
