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
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.context.MedicalHistoryDataUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
public class MedicalHistoryDataUpsertService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryDataHelperService medicalHistoryDataHelperService;
    private final MedicalHistoryDataDetailService medicalHistoryDataDetailService;
    private final AuditHelperService auditHelperService;
    private final MedicalHistoryDataRepository medicalHistoryDataRepository;


    public List<MedicalHistoryDataDetails> upsertMedicalHistoryData(
            CurrentStaff actor,
            @Valid List<MedicalHistoryDataCreateReq> reqList) {

        // Trim Strings
        reqList.forEach(StringTrimmer::trimAllStringsToNull);

        // Prepare Context
        MedicalHistoryDataUpsertContext ctx = new MedicalHistoryDataUpsertContext();
        ctx.setActor(actor);

        boolean isUpdate = reqList.stream().anyMatch(r -> r.getMedicalHistoryDataId() != null && r.getMedicalHistoryDataId() != 0);
        ctx.setUpdate(isUpdate);

        // Permission Check
        //TODO: Add access control
        staffAccessService.checkPermission(
                actor,
                isUpdate ? Permissions.ANCPNC_MEDICAL_HISTORY_EDIT : Permissions.ANCPNC_MEDICAL_HISTORY_CREATE
        );

        // Fetch old records if updating
        Map<Integer, MedicalHistoryData> oldEntities = new HashMap<>();
        if (isUpdate) {
            for (MedicalHistoryDataCreateReq req : reqList) {
                if (req.getMedicalHistoryDataId() != null) {
                    MedicalHistoryData old = medicalHistoryDataHelperService
                            .findActiveByIdInScopeOrThrow(actor,req.getMedicalHistoryDataId());
                    oldEntities.put(req.getMedicalHistoryDataId(), old);
                }
            }
            ctx.setExistingMedicalHistoryDataList(oldEntities);
        }

        // Upsert
        ResEither<HttpError, List<MedicalHistoryData>> result =
                doUpdate(actor, reqList, ctx);

        if (result.isError()) {
            throw HttpException.fromError("Failed to save medical history", result.getError());
        }


        List<MedicalHistoryData> saved = result.getValue();

        // Build response list
        return saved.stream()
                .map(medicalHistoryDataDetailService::buildMedicalHistoryData)
                .toList();

    }



    @Transactional
    private ResEither<HttpError, List<MedicalHistoryData>> doUpdate(
            CurrentStaff actor,
            List<MedicalHistoryDataCreateReq> reqList,
            MedicalHistoryDataUpsertContext ctx) {

        Map<Integer, MedicalHistoryData> oldEntities = ctx.isUpdate()
                ? ctx.getExistingMedicalHistoryDataList().entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> e.getValue().clone()   // 🔥 CLONE HERE
                ))
                : Collections.emptyMap();


        // 2️⃣ Split requests
        List<MedicalHistoryDataCreateReq> deleteReqs = new ArrayList<>();
        List<MedicalHistoryDataCreateReq> upsertReqs = new ArrayList<>();

        for (MedicalHistoryDataCreateReq req : reqList) {
            if ((req.getMeddSelectedOption() == null || req.getMeddSelectedOption().isEmpty() || (req.getMeddSelectedOption() !=null && !req.getMeddSelectedOption().isEmpty() && req.getMeddSelectedOption().equalsIgnoreCase("No")))
                    && req.getMedicalHistoryDataId() != null) {
                deleteReqs.add(req);
            } else {
                upsertReqs.add(req);
            }
        }

        // 3️⃣ Handle DELETE + AUDIT
        if (!deleteReqs.isEmpty()) {
            List<Integer> deleteIds = deleteReqs.stream()
                    .map(MedicalHistoryDataCreateReq::getMedicalHistoryDataId)
                    .toList();

            List<MedicalHistoryData> toDelete =
                    medicalHistoryDataRepository.findAllById(deleteIds);

            for (MedicalHistoryData entity : toDelete) {
                MedicalHistoryData old = oldEntities.get(entity.getMedicalHistoryDataId());
                if (old != null) {
                    auditHelperService.auditDelete(old, actor); // 🔥 delete audit
                }
            }

            medicalHistoryDataRepository.deleteAll(toDelete);
        }


        // Build new entities
        List<MedicalHistoryData> newEntities = buildMedicalHistoryData(upsertReqs, ctx);

         // Persist all
        List<MedicalHistoryData> savedEntities = medicalHistoryDataRepository.saveAll(newEntities);




        // Audit each updated record
        if (ctx.isUpdate()) {
            for (MedicalHistoryData saved : savedEntities) {
                MedicalHistoryData old = oldEntities.get(saved.getMedicalHistoryDataId());
                if (old != null) {
                    auditHelperService.auditUpdates(saved, old, actor);
                }
            }

        }

        return ResEither.value(savedEntities);
    }


    private List<MedicalHistoryData> buildMedicalHistoryData(
            List<MedicalHistoryDataCreateReq> reqList,
            MedicalHistoryDataUpsertContext ctx) {

        CurrentActor actor = ctx.getActor();


        List<MedicalHistoryData> entities = new ArrayList<>();

        for (MedicalHistoryDataCreateReq req : reqList) {

            MedicalHistoryData entity;

            // Update
            if (ctx.isUpdate() && req.getMedicalHistoryDataId() != null) {
                entity = ctx.getExistingMedicalHistoryDataList().get(req.getMedicalHistoryDataId());
            } else {
                entity = new MedicalHistoryData();

                entity.setBranchId(req.getBranchId());
                entity.setCreatedBy(actor.getId());
                entity.setPatientId(req.getPatientId());
                entity.setVisitId(req.getVisitId());
                entity.setVisitType(req.getVisitType());
                entity.setPregnancyNo(req.getPregnancyNumber());
                entity.setFacilityId(req.getFacilityId());
                entity.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
                entity.setFacilityId(actor.getFacilityId());
                entity.setName(req.getName());
                entity.setCategory(req.getCategory());
            }
            entity.setUpdatedBy(actor.getId());;
            entity.setMeddSelectedOption(req.getMeddSelectedOption());
            entity.setMeddSince(req.getMeddSince());
            entity.setMeddNotes(req.getMeddNotes());
            entity.setMeddIsRisk(req.getMeddIsRisk());
            entity.setMeddPlanOfManagement(req.getMeddPlanOfManagement());
            entity.setMeddComments(req.getMeddComments());


            entities.add(entity);
        }

        return entities;
    }
}
