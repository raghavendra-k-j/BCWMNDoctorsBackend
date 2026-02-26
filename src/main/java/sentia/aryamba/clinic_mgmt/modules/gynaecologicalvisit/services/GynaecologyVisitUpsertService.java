package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MVisitHistory;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteApptException;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptVisitPersistenceHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.context.GynaecologyVisitUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.CompleteGynaecologyVisitDetails;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.GynaecologyVisitUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.InvestigationHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.visitmgmt.models.VisitInternalCategory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GynaecologyVisitUpsertService {

    private final StaffAccessService staffAccessService;
    private final GynaeVisitHelperService gynaeVisitHelperService;
    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final GynaeHelperService gynaeHelperService;


    private final VisitHeaderRepository visitHeaderRepository;
    private final ApptVisitPersistenceHelper apptVisitPersistenceHelper;
    private final ExaminationRepository examinationRepository;
    private final DiagnosisRepository diagnosisRepository;
    private final DiagnosisFollowUpReposistory diagnosisFollowUpReposistory;
    private final GynaecologyRepository gynaecologyRepository;
    private final MedicalHistoryDataRepository medicalHistoryDataRepository;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;
    private final InvestigationHistoryRepository investigationHistoryRepository;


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
            VisitHeaderEntity existing = gynaeVisitHelperService.findActiveByIdInScopeOrThrow(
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


            List<DiagnosisFollowupEntity> existingDiagnosisFollowUpList =
                    diagnosisFollowUpReposistory.findByPatientIdAndVisitId(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId());
            Map<Long, DiagnosisFollowupEntity> existingDiagnosisFollowUpMap = existingDiagnosisFollowUpList.stream()
                    .collect(Collectors.toMap(
                            DiagnosisFollowupEntity::getDiagnosisFollowupId,
                            Function.identity()));
            ctx.setExistingDiagnosisFollwoUpList(existingDiagnosisFollowUpMap);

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

        // Perform Appointment Visit Validation
        var apptVisitValidationError = performApptVisitValidation(req, ctx);
        if (apptVisitValidationError != null) {
            return ResEither.error(apptVisitValidationError);
        }

        // Perform Update Appointment Linkage Validation
        var updateApptLinkageError = performUpdateAppointmentLinkageValidation(req, ctx);
        if (updateApptLinkageError != null) {
            return ResEither.error(updateApptLinkageError);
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
            visit = gynaeHelperService.buildVisitHeaderEntity(req.getVisitHeaderReq(), ctx);
            visit = visitHeaderRepository.save(visit);
        }

        // Create ApptVisitEntity if apptId is provided (ONLY for CREATE operations)
        if (!ctx.isUpdate() && Objects.requireNonNull(req.getVisitHeaderReq()).getApptId() != null) {
            try {
                apptVisitPersistenceHelper.createVisitLinkAndComplete(
                        actor.getFacilityId(),
                        req.getVisitHeaderReq().getApptId(),
                        visit.getVisitId(),
                        VisitInternalCategory.GYNAE,
                        Boolean.TRUE.equals(req.getVisitHeaderReq().getCompleteAppt()),
                        actor.getActorId(),
                        ms.get(MVisitHistory.create_visit_failed_title)
                );
            } catch (CompleteApptException e) {
                //TODO: (RKJ) - Handle different types of CompleteApptException and return appropriate error messages
                throw new RuntimeException(e);
            }
        }

        // Handle appointment linkage for updates
        if (ctx.isUpdate()) {
            handleAppointmentLinkageForUpdate(req, visit, actor);
        }

        // Save prescriptions
        List<MedicalHistoryData> medicalHistoryDataList = gynaeHelperService.buildMedicalHistoryEntities(req.getMedicalHistoryDataList(), visit, ctx);

        // Save investigations
        List<DiagnosisEntity> diagnosisEntityList = gynaeHelperService.buildDiagnosisEntities(req.getDiagnosisReqList(), visit, ctx);

        diagnosisFollowUpEntityList = gynaeHelperService.buildDiagnosisFollowUpEntities(req.getDiagnosisFollowUpReqList(), visit, ctx);

        if (req.getExaminationReq() != null) {
            examination = gynaeHelperService.buildExaminationEntity(req.getExaminationReq(), ctx, visit.getVisitType());
            examination = examinationRepository.save(examination);
        }

        if (req.getGynaecologyReq() != null) {
            gynecology = gynaeHelperService.buildGynaecologyEntity(req.getGynaecologyReq(), ctx);
            gynecology = gynaecologyRepository.save(gynecology);
        }

        // Save prescriptions
        List<PrescriptionDetailsEntity> presList = gynaeHelperService.buildPrescriptionEntities(req.getPrescriptionReqList(), visit, ctx);

        // Save investigations
        List<InvestigationHistoryEntity> invList = gynaeHelperService.buildInvestigationEntities(req.getInvestigationReqList(), visit, ctx);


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

            List<DiagnosisEntity> updatedDiagnosisEntityList = applyDiagnosisFinalStatusFromFollowUps(
                    diagnosisFollowUpEntityList,
                    visit,
                    actor);

            if (updatedDiagnosisEntityList != null && updatedDiagnosisEntityList.size() > 0)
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

                if (old != null)
                    auditHelperService.auditUpdates(medicalHistoryData, old, actor);
            }


            for (DiagnosisFollowupEntity diagnosisFollowupEntity : diagnosisFollowUpEntityList) {
                if (ctx.getExistingDiagnosisFollwoUpList() != null) {
                    DiagnosisFollowupEntity old = ctx.getExistingDiagnosisFollwoUpList().get(diagnosisFollowupEntity.getDiagnosisFollowupId());
                    if (old != null)
                        auditHelperService.auditUpdates(diagnosisFollowupEntity, old, actor);
                }
            }


            if (diagnosisEntityList != null && diagnosisEntityList.size() > 0) {
                for (DiagnosisEntity diagnosisEntity : diagnosisEntityList) {
                    DiagnosisEntity old = ctx.getExistingDiagnosisMap().get(diagnosisEntity.getVisitDiagnosisId());
                    if (old != null)
                        auditHelperService.auditUpdates(diagnosisEntity, old, actor);
                }
            }


            for (PrescriptionDetailsEntity prescriptionDetailsEntity : presList) {
                PrescriptionDetailsEntity old = ctx.getExistingPrescriptionList().get(prescriptionDetailsEntity.getPresscriptionId());

                if (old != null)
                    auditHelperService.auditUpdates(prescriptionDetailsEntity, old, actor);
            }

            if (invList != null && invList.size() > 0) {
                for (InvestigationHistoryEntity investigationDetailsEntity : invList) {
                    InvestigationHistoryEntity old = ctx.getExistingInvestigationList().get(investigationDetailsEntity.getInvestigationId());
                    if (old != null)
                        auditHelperService.auditUpdates(investigationDetailsEntity, old, actor);
                }
            } else {
                // 🔥 User cleared all
                if (invList.isEmpty()) {
                    investigationHistoryRepository.clearInvestigationFields(
                            visit.getVisitId(), visit.getVisitType(), visit.getPatientId()
                    );
                }
            }


        }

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


    @Transactional
    public Integer generateVisitId(CurrentActor actor, @NotNull String patientId) {
        // TODO: Add logic to generate visit ID based on your requirements
        Integer visitNo = visitHeaderRepository.lockAndGetMaxVisitId(patientId);

        if (visitNo == null)
            return 1;
        return visitNo + 1;
    }


    private HttpError performUniquenessValidation(GynaecologyVisitUpsertReq req, GynaecologyVisitUpsertContext ctx) {
        // Check for uniqueness
        if (!ctx.isUpdate()) {
            boolean existsByPatientIdAndVisitId = false;

            existsByPatientIdAndVisitId = visitHeaderRepository.existsByPatientIdAndVisitId(req.getVisitHeaderReq().getPatientId(), req.getVisitHeaderReq().getVisitId());
            if (existsByPatientIdAndVisitId)
                return HttpError.conflict(ms.get(MVisitHistory.upsert_visitid_conflict_details));
        }

        return null;
    }

    private HttpError performApptVisitValidation(GynaecologyVisitUpsertReq req, GynaecologyVisitUpsertContext ctx) {
        // Only check for CREATE operations
        if (!ctx.isUpdate() && req.getVisitHeaderReq().getApptId() != null) {
            // Check if visit already exists for this appointment
            boolean apptVisitExists = apptVisitPersistenceHelper.existsByApptId(req.getVisitHeaderReq().getApptId());
            if (apptVisitExists) {
                return HttpError.conflict(ms.get(MVisitHistory.visit_upsert_common_appt_already_exists));
            }
        }
        return null;
    }

    private HttpError performUpdateAppointmentLinkageValidation(GynaecologyVisitUpsertReq req, GynaecologyVisitUpsertContext ctx) {
        // Only check for UPDATE operations
        if (ctx.isUpdate() && ctx.getExistingVisitHeader() != null) {
            Long existingApptId = ctx.getExistingVisitHeader().getAppointmentId();
            Long requestApptId = req.getVisitHeaderReq().getApptId();

            // If existing visit already has an appointmentId
            if (existingApptId != null) {
                // Only prevent if request tries to change to a different apptId
                if (requestApptId != null && !existingApptId.equals(requestApptId)) {
                    return HttpError.conflict("Cannot change appointment linkage for existing visit");
                }
            }
        }
        return null;
    }

    private void handleAppointmentLinkageForUpdate(GynaecologyVisitUpsertReq req, VisitHeaderEntity visit, CurrentStaff actor) {
        // Only for UPDATE operations
        if (visit != null && visit.getAppointmentId() == null) {
            // If visit has no existing appointmentId and request provides one
            if (req.getVisitHeaderReq().getApptId() != null) {
                // Check if appointment is already linked to another visit
                boolean apptVisitExists = apptVisitPersistenceHelper.existsByApptId(req.getVisitHeaderReq().getApptId());
                if (apptVisitExists) {
                    throw new HttpException(HttpStatus.CONFLICT, "Visit already exists for this appointment");
                }

                // Create the appointment-visit link and optionally complete appointment
                try {
                    apptVisitPersistenceHelper.createVisitLinkAndComplete(
                            actor.getFacilityId(),
                            req.getVisitHeaderReq().getApptId(),
                            visit.getVisitId(),
                            VisitInternalCategory.GYNAE,
                            req.getVisitHeaderReq().getCompleteAppt(),
                            actor.getActorId(),
                            ms.get(MVisitHistory.update_visit_failed_title)
                    );
                } catch (CompleteApptException e) {
                    //TODO: (RKJ) - Handle different types of CompleteApptException and return appropriate error messages
                    throw new RuntimeException(e);
                }

                // Update the visit's appointmentId
                visit.setAppointmentId(req.getVisitHeaderReq().getApptId());
            }
        }
    }


    private List<DiagnosisEntity> applyDiagnosisFinalStatusFromFollowUps(
            List<DiagnosisFollowupEntity> followUps,
            VisitHeaderEntity visit, CurrentActor actor) {

        if (followUps == null || followUps.isEmpty()) return null;

        Map<Long, String> finalStatusByDiagnosisId =
                followUps.stream()
                        .filter(f ->
                                "RESOLVED".equalsIgnoreCase(f.getDiagnosisStatus()) || "Resolved".equalsIgnoreCase(f.getDiagnosisStatus()) ||
                                        "Ruled-Out".equalsIgnoreCase(f.getDiagnosisStatus()) || "RULED-OUT".equalsIgnoreCase(f.getDiagnosisStatus())
                        )
                        .filter(f -> f.getVisitDiagnosisId() != null)
                        .collect(Collectors.toMap(
                                DiagnosisFollowupEntity::getVisitDiagnosisId,
                                DiagnosisFollowupEntity::getDiagnosisStatus,
                                (existing, replacement) -> existing // handle duplicates
                        ));

        if (finalStatusByDiagnosisId.isEmpty()) return null;

        List<DiagnosisEntity> diagnoses =
                diagnosisRepository.findByPatientIdAndVisitDiagnosisIdIn(visit.getPatientId(), finalStatusByDiagnosisId.keySet());

        if (diagnoses.isEmpty()) return null;

        for (DiagnosisEntity diagnosis : diagnoses) {

            // Prevent accidental revert
            if ("RESOLVED".equalsIgnoreCase(diagnosis.getDiagnosisFinalStatus()) || "Resolved".equalsIgnoreCase(diagnosis.getDiagnosisFinalStatus()) || "Ruled-Out".equalsIgnoreCase(diagnosis.getDiagnosisFinalStatus()) || "RULED-OUT".equalsIgnoreCase(diagnosis.getDiagnosisFinalStatus())) {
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

        return diagnoses;
    }

}
