package sentia.aryamba.clinic_mgmt.modules.patientvisit.services;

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
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MVisitHistory;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteApptException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteNotAllowedInThisStatusException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.KeyParticipantsNotJoinedException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.PatientNotJoinedForVisitLinkException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitAlreadyLinkedException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitNotExistsException;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptVisitPersistenceHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.context.VisitUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.InvestigationHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.VisitHistoryRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class VisitHistoryUpsertService {

    private final StaffAccessService staffAccessService;
    private final VisitHistoryHelperService visitHistoryHelperService;

    private final VisitHistoryRepository visitHistoryRepo;
    private final ApptVisitPersistenceHelper apptVisitPersistenceHelper;
    private final PrescriptionDetailsRepository presRepo;
    private final InvestigationHistoryRepository invRepo;

    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    //    private final VisitHistoryDetailHelper detailHelper;
    private final CurrentPregnancyRepo currentPregnancyRepo;

    @Transactional
    public CompleteVisitDetailsDTO upsertVisitHistory(CurrentStaff actor, VisitHistoryUpsertReq req) {

        StringTrimmer.trimAllStringsToNull(req);

        // Context
        VisitUpsertContext ctx = new VisitUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getVisitHistoryId() != null && req.getVisitHistoryId() != 0);//TODO - what else can be used

        // Permissions
        // TODO: Permissions will be enabled after decision on visit type based permissions
//        if (ctx.isUpdate()) {
//            staffAccessService.checkPermission(actor, Permissions.VISIT_EDIT);
//        } else {
//            staffAccessService.checkPermission(actor, Permissions.VISIT_CREATE);
//        }

        // If updating, fetch existing visit
        if (ctx.isUpdate()) {
            VisitHistoryEntity existing = visitHistoryHelperService.findActiveByIdInScopeOrThrow(
                    actor, req.getVisitHistoryId()
            );
            ctx.setExistingVisitHistory(existing);
        }

        // Save entities
        ResEither<HttpError, CompleteVisitDetailsDTO> result = doUpsert(actor, req, ctx);

        if (result.isError()) {
            String title = ctx.isUpdate() ? ms.get(MVisitHistory.update_patient_failed_title) : ms.get(MVisitHistory.create_patient_failed_title);
            throw HttpException.fromError(title, result.getError());
        }

        CompleteVisitDetailsDTO savedVisit = result.getValue();
        return savedVisit;
//        return detailHelper.buildVisitDetailsFromEntity(savedVisit);
    }

    @Transactional
    private ResEither<HttpError, CompleteVisitDetailsDTO> doUpsert(
            CurrentStaff actor,
            VisitHistoryUpsertReq req,
            VisitUpsertContext ctx) {

        VisitHistoryDTO visitHistoryDTO = new VisitHistoryDTO();
        List<PrescriptionDetailsDTO> prescriptionDetailsDTOS = new ArrayList<>();
        List<InvestigationHistoryDTO> investigationsDetailsDTOS = new ArrayList<>();

        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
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
        VisitHistoryEntity oldVisitEntity = ctx.isUpdate() ? ctx.getExistingVisitHistory().clone() : null;

        // Build visit
        VisitHistoryEntity visit = buildVisitEntity(req, ctx);
        visit = visitHistoryRepo.save(visit);

        if (ctx.isUpdate()) {
            handleAppointmentLinkageForUpdate(req, visit, actor);
        } else if (req.getApptId() != null) {
            try {
                apptVisitPersistenceHelper.createVisitLinkAndComplete(
                        actor.getFacilityId(),
                        req.getApptId(),
                        visit.getVisitId(),
                        VisitInternalCategory.ANC_PNC,
                        Boolean.TRUE.equals(req.getCompleteAppt()),
                        actor.getActorId(),
                        ms.get(MVisitHistory.create_visit_failed_title),
                        req.getPatientId()
                        );
            } catch (CompleteApptException e) {
                throw mapAppointmentLinkFailure(e, false);
            }
        }


        // Save prescriptions
        List<PrescriptionDetailsEntity> presList = buildPrescriptionEntities(req.getPrescriptions(), visit, ctx);

        // Save investigations
        List<InvestigationHistoryEntity> invList = buildInvestigationEntities(req.getInvestigations(), visit);

        // Audit
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(visit, oldVisitEntity, actor);

            for (PrescriptionDetailsEntity prescriptionDetailsEntity : presList) {
                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = presRepo.findByPresscriptionId(prescriptionDetailsEntity.getPresscriptionId());
//                PrescriptionDetailsEntity oldPrescriptionDetailsEntity = ctx.isUpdate() ? ctx.getPrescriptionDetailsEntity().clone() : null;
                if (oldPrescriptionDetailsEntity != null)
                    auditHelperService.auditUpdates(prescriptionDetailsEntity, oldPrescriptionDetailsEntity, actor);
            }

            if (invList != null && invList.size() > 0) {
                for (InvestigationHistoryEntity investigationDetailsEntity : invList) {
                    InvestigationHistoryEntity oldPrescriptionDetailsEntity = invRepo.findByInvestigationId(investigationDetailsEntity.getInvestigationId());
//                InvestigationHistoryEntity oldPrescriptionDetailsEntity = ctx.isUpdate() ? ctx.getInvestigationHistoryEntity().clone() : null;
                    if (oldPrescriptionDetailsEntity != null)
                        auditHelperService.auditUpdates(investigationDetailsEntity, oldPrescriptionDetailsEntity, actor);
                }
            } else {
                // 🔥 User cleared all
                if (invList.isEmpty()) {
                    invRepo.clearInvestigationFields(
                            visit.getVisitId(), visit.getVisitType(), visit.getPatientId()
                    );
                }
            }

        }
        /// After preparing the AuditTrail , Saving the data in DB.
        /// Because fetching the old record from the DB after saving to prepare AuditTrail will result the same data as new
        presRepo.saveAll(presList);
        invRepo.saveAll(invList);


        prescriptionDetailsDTOS =
                presList.stream()
                        .map(PrescriptionDetailsDTO::toDTO)
                        .collect(Collectors.toList());

        investigationsDetailsDTOS =
                invList.stream()
                        .map(InvestigationHistoryDTO::toDTO)
                        .collect(Collectors.toList());

        CompleteVisitDetailsDTO completeVisitDetailsDTO = new CompleteVisitDetailsDTO();
        completeVisitDetailsDTO.setInvestigations(investigationsDetailsDTOS);
        completeVisitDetailsDTO.setPrescriptions(prescriptionDetailsDTOS);
        completeVisitDetailsDTO.setVisitHistoryEntity(visitHistoryDTO.toDTO(visit));

        return ResEither.value(completeVisitDetailsDTO);
    }

    private List<InvestigationHistoryEntity> buildInvestigationEntities(
            List<InvestigationReq> list,
            VisitHistoryEntity visit
    ) {

        if (list == null) return List.of();

        return list.stream().map(req -> {
            InvestigationHistoryEntity inv = new InvestigationHistoryEntity();

            if (req.getId() != null && (req.getId() != null && req.getId() != 0))
                inv.setInvestigationId(req.getId());
            inv.setVisitId(visit.getVisitId());
            inv.setPatientId(visit.getPatientId());
            inv.setDoctorId(visit.getDoctorId());
            inv.setBranchId(visit.getBranchId());
            inv.setVisitType(visit.getVisitType());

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


    private List<PrescriptionDetailsEntity> buildPrescriptionEntities(
            List<PrescriptionReq> list,
            VisitHistoryEntity visit, VisitUpsertContext ctx) {
        if (list == null) return List.of();

        return list.stream().map(req -> {
            PrescriptionDetailsEntity p = new PrescriptionDetailsEntity();
            if (ctx.isUpdate() && (req.getId() != null && (req.getId() != null && req.getId() != 0)))
                p.setPresscriptionId(req.getId());

            p.setVisitId(visit.getVisitId());
            p.setPatientId(visit.getPatientId());
            p.setDoctorId(visit.getDoctorId());
            p.setBranchId(visit.getBranchId());
            p.setVisitType(visit.getVisitType());

            p.setMedName(req.getMedName());
            p.setIsCurrentMedication(req.getIsCurrentMedication());
            p.setDose(req.getDose());
            p.setFrequency(req.getFrequency());
            p.setDuration(req.getDuration());
            p.setInstructions(req.getInstructions());
            p.setMeanTime(req.getMealTime());
            p.setUrl(req.getUrl());
            p.setRouteOfAdministration(req.getRouteOfAdministration());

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


    private VisitHistoryEntity buildVisitEntity(VisitHistoryUpsertReq req, VisitUpsertContext ctx) {

        VisitHistoryEntity entity = ctx.isUpdate()
                ? ctx.getExistingVisitHistory()
                : new VisitHistoryEntity();

        CurrentStaff actor = ctx.getActor();

        if (!ctx.isUpdate()) {
            entity.setBranchId(req.getBranchId());
            entity.setCreatedBy(actor.getId());
            entity.setVisitId(req.getVisitId());
            entity.setVisitDate(LocalDate.now());
            entity.setAppointmentId(req.getApptId());
            entity.setConsultationMode(req.getConsultationMode());
            entity.setPatientId(req.getPatientId());
            entity.setDoctorId(actor.getId());
            entity.setPaymentStatus(req.getPaymentStatus());
            entity.setPaymentAmount(req.getPaymentAmount());
            Integer pregNo = getPregnacyNumber(req.getPatientId());
            entity.setVisitPatientStatus(getPatientStatus(req.getPatientId(), pregNo));
            entity.setPregnancyId(pregNo);
//            entity.setVisitId(generateVisitId(actor,req.getPatientId()));
        }

        entity.setUpdatedBy(actor.getId());
        entity.setUpdatedAt(LocalDateTime.now());


        entity.setComplaints(req.getComplaints());
        entity.setSymptoms(req.getSymptoms());
        entity.setDiagnosis(req.getDiagnosis());
        entity.setPlanOfManagement(req.getPlanOfManagement());
        entity.setDoctorPrivateNotes(req.getDoctorPrivateNotes());
        entity.setFollowupDate(req.getFollowUpDate());
        entity.setFollowupMode(req.getFollowUpMode());
        entity.setFollowupInstruction(req.getFollowUpInstructions());
        entity.setFollowupUnit(req.getFollowUpUnit());
        entity.setFollowupValue(req.getFollowUpValue());
        entity.setRisks(req.getRisks());
        entity.setVisitCategory(req.getVisitCategory());
        entity.setVisitPatientStatus(req.getPatientStatus());
        entity.setVisitDate(req.getVisitDate());
        entity.setVisitTime(req.getVisitTime());
        entity.setVisitType(req.getVisitType());
        entity.setParentVisitId(req.getParentVisitId());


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


    private String getPatientStatus(@NotNull String patientId, Integer pregNo) {

        if (pregNo > 0) {

        }
        return "";
    }


    private HttpError performUniquenessValidation(VisitHistoryUpsertReq req, VisitUpsertContext ctx) {
        // Check for uniqueness
        if (!ctx.isUpdate()) {
            boolean existsByPatientIdAndVisitId = false;

            existsByPatientIdAndVisitId = visitHistoryRepo.existsByPatientIdAndVisitId(req.getPatientId(), req.getVisitId());
            if (existsByPatientIdAndVisitId)
                return HttpError.conflict(ms.get(MVisitHistory.upsert_visitid_conflict_details));
        }

        return null;
    }

    private HttpError performApptVisitValidation(VisitHistoryUpsertReq req, VisitUpsertContext ctx) {
        // Only check for CREATE operations
        if (!ctx.isUpdate() && req.getApptId() != null) {
            // Check if visit already exists for this appointment
            boolean apptVisitExists = apptVisitPersistenceHelper.existsByApptId(req.getApptId());
            if (apptVisitExists) {
                return HttpError.conflict(ms.get(MVisitHistory.visit_upsert_common_appt_already_exists));
            }
        }
        return null;
    }

    private HttpError performUpdateAppointmentLinkageValidation(VisitHistoryUpsertReq req, VisitUpsertContext ctx) {
        // Only check for UPDATE operations
        if (ctx.isUpdate() && ctx.getExistingVisitHistory() != null) {
            Long existingApptId = resolveExistingApptId(ctx.getExistingVisitHistory());
            Long requestApptId = req.getApptId();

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

    private void handleAppointmentLinkageForUpdate(VisitHistoryUpsertReq req, VisitHistoryEntity visit, CurrentStaff actor) {
        if (visit == null) {
            return;
        }

        Long requestApptId = req.getApptId();
        Long existingApptId = resolveExistingApptId(visit);

        if (existingApptId == null && requestApptId == null) {
            return;
        }

        try {
            if (existingApptId == null) {
                // Case 1: Visit is not linked yet - create new link
                boolean apptVisitExists = apptVisitPersistenceHelper.existsByApptId(requestApptId);
                if (apptVisitExists) {
                    throw new HttpException(HttpStatus.CONFLICT, "Visit already exists for this appointment");
                }

                apptVisitPersistenceHelper.createVisitLinkAndComplete(
                        actor.getFacilityId(),
                        requestApptId,
                        visit.getVisitId(),
                        VisitInternalCategory.ANC_PNC,
                        Boolean.TRUE.equals(req.getCompleteAppt()),
                        actor.getActorId(),
                        ms.get(MVisitHistory.update_visit_failed_title),
                        req.getPatientId()
                );

                visit.setAppointmentId(requestApptId);
                return;
            }

            if (visit.getAppointmentId() == null && existingApptId != null) {
                visit.setAppointmentId(existingApptId);
            }

            Long effectiveApptId = requestApptId != null ? requestApptId : existingApptId;

            // Case 2: Visit is already linked - complete if requested
            if (Boolean.TRUE.equals(req.getCompleteAppt())) {
                apptVisitPersistenceHelper.completeExistingLinkedAppointment(
                        actor.getFacilityId(),
                        effectiveApptId,
                        visit.getVisitId(),
                        VisitInternalCategory.ANC_PNC,
                        actor.getActorId(),
                        ms.get(MVisitHistory.update_visit_failed_title),
                        req.getPatientId()
                );
                return;
            }

            apptVisitPersistenceHelper.validateExistingLinkedVisitSaveAllowed(
                    actor.getFacilityId(),
                    effectiveApptId,
                    ms.get(MVisitHistory.update_visit_failed_title)
            );
        } catch (CompleteApptException e) {
            throw mapAppointmentLinkFailure(e, true);
        }
    }

    private Long resolveExistingApptId(VisitHistoryEntity visit) {
        if (visit.getAppointmentId() != null) {
            return visit.getAppointmentId();
        }

        return apptVisitPersistenceHelper
                .findApptIdByVisit(
                        visit.getPatientId(),
                        visit.getVisitId(),
                        VisitInternalCategory.ANC_PNC
                )
                .orElse(null);
    }

    private HttpException mapAppointmentLinkFailure(CompleteApptException e, boolean isUpdate) {
        String title = isUpdate
                ? ms.get(MVisitHistory.update_visit_failed_title)
                : ms.get(MVisitHistory.create_visit_failed_title);

        HttpError error;
        if (e instanceof VisitAlreadyLinkedException) {
            error = HttpError.conflict(ms.get(MApptMgmt.complete_appt_visit_already_linked_detail));
        } else if (e instanceof VisitNotExistsException) {
            error = HttpError.badRequest(ms.get(MApptMgmt.complete_appt_visit_not_found_detail));
        } else if (e instanceof CompleteNotAllowedInThisStatusException completeNotAllowed) {
            String detail = ApptStatus.COMPLETED.equals(completeNotAllowed.getApptStatus())
                    ? ms.get(MApptMgmt.complete_appt_status_already_completed_detail)
                    : ms.get(MApptMgmt.complete_appt_status_not_confirmed_detail);
            error = HttpError.badRequest(detail);
        } else if (e instanceof KeyParticipantsNotJoinedException
                || e instanceof PatientNotJoinedForVisitLinkException) {
            error = HttpError.badRequest(e.getMessage());
        } else {
            error = HttpError.badRequest(e.getMessage());
        }

        return HttpException.fromError(title, error);
    }


}
