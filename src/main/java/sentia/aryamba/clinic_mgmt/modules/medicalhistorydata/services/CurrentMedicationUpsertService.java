package sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.context.PrescriptionUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.repository.PrescriptionDetailsRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
public class CurrentMedicationUpsertService {

    private final StaffAccessService staffAccessService;
    private final PrescriptionHelperService prescriptionHelperService;
    private final MedicalHistoryDataDetailService medicalHistoryDataDetailService;
    private final AuditHelperService auditHelperService;
    private final PrescriptionDetailsRepository prescriptionDetailsRepository;


    public List<PrescriptionDetailsDTO> upsertCurrentMedication(
            CurrentStaff actor,
            @Valid List<PrescriptionReq> reqList) {

        // Trim Strings
        reqList.forEach(StringTrimmer::trimAllStringsToNull);

        // Prepare Context
        PrescriptionUpsertContext ctx = new PrescriptionUpsertContext();
        ctx.setActor(actor);

        boolean isUpdate = reqList.stream().anyMatch(r -> r.getId() != null && r.getId() != 0);
        ctx.setUpdate(isUpdate);

        // Permission Check
        //TODO: Add access control
        staffAccessService.checkPermission(
                actor,
                isUpdate ? Permissions.GYNAE_VISIT_EDIT : Permissions.GYNAE_VISIT_CREATE
        );

        // Fetch old records if updating
        Map<Integer, PrescriptionDetailsEntity> oldEntities = new HashMap<>();
        if (isUpdate) {
            for (PrescriptionReq req : reqList) {
                if (req.getId() != null) {
                    PrescriptionDetailsEntity old = prescriptionHelperService
                            .findActiveByIdInScopeOrThrow(actor,req.getId());
                    oldEntities.put(req.getId(), old);
                }
            }
            ctx.setExistingPrescriptionList(oldEntities);
        }

        // Upsert
        ResEither<HttpError, List<PrescriptionDetailsEntity>> result =
                doUpdate(actor, reqList, ctx);

        if (result.isError()) {
            throw HttpException.fromError("Failed to save medical history", result.getError());
        }


        List<PrescriptionDetailsEntity> saved = result.getValue();

        // Build response list
        return saved.stream()
                .map(medicalHistoryDataDetailService::buildCurrentMedication)
                .toList();

    }



    @Transactional
    private ResEither<HttpError, List<PrescriptionDetailsEntity>> doUpdate(
            CurrentStaff actor,
            List<PrescriptionReq> reqList,
            PrescriptionUpsertContext ctx) {

        Map<Integer, PrescriptionDetailsEntity> oldEntities = ctx.isUpdate()
                ? ctx.getExistingPrescriptionList().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().clone()   // 🔥 CLONE HERE
                ))
                : Collections.emptyMap();

        // Build new entities
        List<PrescriptionDetailsEntity> newEntities = buildPrescription(reqList, ctx);

        // Persist all
        List<PrescriptionDetailsEntity> savedEntities = prescriptionDetailsRepository.saveAll(newEntities);




        // Audit each updated record
        if (ctx.isUpdate()) {
            for (PrescriptionDetailsEntity saved : savedEntities) {
                PrescriptionDetailsEntity old = oldEntities.get(saved.getPresscriptionId());
                if (old != null) {
                    auditHelperService.auditUpdates(saved, old, actor);
                }
            }

        }

        return ResEither.value(savedEntities);
    }


    private List<PrescriptionDetailsEntity> buildPrescription(
            List<PrescriptionReq> reqList,
            PrescriptionUpsertContext ctx) {

        CurrentActor actor = ctx.getActor();


        List<PrescriptionDetailsEntity> entities = new ArrayList<>();

        for (PrescriptionReq req : reqList) {

            PrescriptionDetailsEntity entity;

            // Update
            if (ctx.isUpdate() && req.getId() != null) {
                entity = ctx.getExistingPrescriptionList().get(req.getId());
            } else {
                entity = new PrescriptionDetailsEntity();

                entity.setBranchId(req.getBranchId());
                entity.setCreatedBy(actor.getId());
                entity.setPatientId(req.getPatientId());
                entity.setVisitId(req.getVisitId());
                entity.setVisitType(req.getVisitType());
                entity.setIsCurrentMedication(req.getIsCurrentMedication());
                entity.setDoctorId(req.getDoctorId());
                entity.setPresscriptionId(req.getId());
            }

            entity.setUpdatedBy(actor.getId());
            entity.setNoteId(req.getNoteId());
            entity.setMedName(req.getMedName());
            entity.setDose(req.getDose());
            entity.setFrequency(req.getFrequency());
            entity.setDuration(req.getDuration());
            entity.setInstructions(req.getInstructions());
            entity.setUrl(req.getUrl());
            entity.setMeanTime(req.getMealTime());
            entity.setRouteOfAdministration(req.getRouteOfAdministration());

            entities.add(entity);
        }

        return entities;
    }
}
