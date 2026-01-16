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
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.context.MedicalHistoryDataUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.entity.MedicalHistoryData;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.repository.MedicalHistoryDataRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.util.*;

@Service
@RequiredArgsConstructor
@Validated
public class MedicalHistoryDataUpsertService {

    private final StaffAccessService staffAccessService;
    private final MedicalHistoryDataHelperService patientUploadedReportHelperService;
    private final MedicalHistoryDataDetailService patientUploadedReportDetailService;
    private final BranchRepo branchRepo;
    private final AuditHelperService auditHelperService;
    private final MedicalHistoryDataRepository patientUploadedReportRepository;


    public List<MedicalHistoryDataDetails> upsertPatientUploadedReport(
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
//        staffAccessService.checkPermission(
//                actor,
//                isUpdate ? Permissions.REPORT_EDIT : Permissions.REPORT_CREATE
//        );

        // Fetch old records if updating
        Map<Long, MedicalHistoryData> oldEntities = new HashMap<>();
        if (isUpdate) {
            for (MedicalHistoryDataCreateReq req : reqList) {
                if (req.getMedicalHistoryDataId() != null) {
                    MedicalHistoryData old = patientUploadedReportHelperService
                            .findActiveByIdInScopeOrThrow(actor,req.getMedicalHistoryDataId());
                    oldEntities.put(req.getMedicalHistoryDataId(), old);
                }
            }
            ctx.setExistingMedicalHistoryDataList(oldEntities);
        }

        // Upsert
        ResEither<HttpError, List<MedicalHistoryData>> result =
                doUpdatePatientUploadedReports(actor, reqList, ctx);

        if (result.isError()) {
            throw HttpException.fromError("Failed to save reports", result.getError());
        }

        List<MedicalHistoryData> saved = result.getValue();

        // Build response list
        return saved.stream()
                .map(patientUploadedReportDetailService::buildPatientUploadedReport)
                .toList();
    }



    @Transactional
    private ResEither<HttpError, List<MedicalHistoryData>> doUpdatePatientUploadedReports(
            CurrentStaff actor,
            List<MedicalHistoryDataCreateReq> reqList,
            MedicalHistoryDataUpsertContext ctx) {

        // Snapshot old entities for audit
        Map<Long, MedicalHistoryData> oldEntities = ctx.isUpdate()
                ? ctx.getExistingMedicalHistoryDataList()
                : Collections.emptyMap();

        // Build new entities
        List<MedicalHistoryData> newEntities = buildPatientUploadedReports(reqList, ctx);

        // Persist all
        List<MedicalHistoryData> savedEntities = patientUploadedReportRepository.saveAll(newEntities);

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


    private List<MedicalHistoryData> buildPatientUploadedReports(
            List<MedicalHistoryDataCreateReq> reqList,
            MedicalHistoryDataUpsertContext ctx) {

        CurrentActor actor = ctx.getActor();

        //TODO: Use proper branch fetching logic
//        MedicalHistoryData branchEntity = medicalhistoryDataRepository.findFirstByFacilityId(reqList.);

        BranchEntity branchEntity = branchRepo.findFirstByFacilityId(actor.getFacilityId());


        List<MedicalHistoryData> entities = new ArrayList<>();

        for (MedicalHistoryDataCreateReq req : reqList) {

            MedicalHistoryData entity;

            // Update
            if (ctx.isUpdate() && req.getMedicalHistoryDataId() != null) {
                entity = ctx.getExistingMedicalHistoryDataList().get(req.getMedicalHistoryMasterId());
            } else {
                entity = new MedicalHistoryData();
                //TODO: Branch Id logic is not clear, so not setting it now
                entity.setBranchId(branchEntity.getBranchId());
                entity.setCreatedBy(actor.getId());
                entity.setPatientId(req.getPatientId());
                entity.setVisitId(req.getVisitId());
                entity.setVisitType(req.getVisitType());
                entity.setPregnancyNo(req.getPregnancyNumber());
                entity.setFacilityId(req.getFacilityId());
                entity.setMedicalHistoryMasterId(req.getMedicalHistoryMasterId());
                entity.setFacilityId(req.getFacilityId());
                entity.setName(req.getName());
                entity.setCategory(req.getCategory());
            }
            entity.setUpdatedBy(actor.getId());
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
